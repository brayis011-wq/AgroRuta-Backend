package com.agroruta.worker.application;

import com.agroruta.shared.exception.DatoInvalidoException;
import com.agroruta.shared.exception.EstadoInvalidoException;
import com.agroruta.shared.exception.ResourceNotFoundException;
import com.agroruta.shared.util.Pagina;
import com.agroruta.worker.application.ports.in.NominaUseCase;
import com.agroruta.worker.application.ports.out.JornalRepository;
import com.agroruta.worker.application.ports.out.NominaRepository;
import com.agroruta.worker.application.ports.out.TrabajadorRepository;
import com.agroruta.worker.domain.EstadoNomina;
import com.agroruta.worker.domain.Jornal;
import com.agroruta.worker.domain.Nomina;
import com.agroruta.worker.domain.ResumenNominas;
import com.agroruta.worker.domain.Trabajador;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NominaService implements NominaUseCase {

    private final NominaRepository nominaRepository;
    private final JornalRepository jornalRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final Clock reloj;

    public NominaService(
            NominaRepository nominaRepository,
            JornalRepository jornalRepository,
            TrabajadorRepository trabajadorRepository,
            Clock reloj) {
        this.reloj = reloj;
        this.nominaRepository = nominaRepository;
        this.jornalRepository = jornalRepository;
        this.trabajadorRepository = trabajadorRepository;
    }

    @Override
    public Nomina generarNomina(Long trabajadorId, LocalDate periodoInicio, LocalDate periodoFin) {
        Trabajador trabajador = trabajadorRepository
                .buscarPorId(trabajadorId)
                .orElseThrow(() -> new ResourceNotFoundException("Trabajador no encontrado con id: " + trabajadorId));

        List<Jornal> jornalesDisponibles =
                jornalRepository.buscarDisponiblesParaNomina(trabajadorId, periodoInicio, periodoFin);

        if (jornalesDisponibles.isEmpty()) {
            throw new EstadoInvalidoException("No hay jornales disponibles para el trabajador "
                    + trabajador.getNombreCompleto()
                    + " en el período indicado.");
        }

        Nomina nomina =
                new Nomina(null, trabajador, periodoInicio, periodoFin, jornalesDisponibles, LocalDate.now(reloj));
        return nominaRepository.guardar(nomina);
    }

    @Override
    public List<Nomina> generarParaTodos(Long agricultorId, LocalDate periodoInicio, LocalDate periodoFin) {
        if (periodoInicio == null || periodoFin == null || periodoFin.isBefore(periodoInicio)) {
            throw new DatoInvalidoException("Revisa las fechas del periodo.");
        }
        List<Trabajador> equipo = agricultorId == null
                ? trabajadorRepository.listarTodos()
                : trabajadorRepository.listarTodosPorAgricultor(agricultorId);
        // Una sola consulta para todo el equipo, no una por trabajador
        Map<Long, List<Jornal>> porTrabajador = jornalRepository
                .buscarDisponiblesParaNominaDe(
                        equipo.stream().map(Trabajador::getId).toList(), periodoInicio, periodoFin)
                .stream()
                .collect(Collectors.groupingBy(j -> j.getTrabajador().getId()));
        List<Nomina> creadas = new ArrayList<>();
        for (Trabajador t : equipo) {
            List<Jornal> disponibles = porTrabajador.getOrDefault(t.getId(), List.of());
            if (disponibles.isEmpty()) continue;
            creadas.add(nominaRepository.guardar(
                    new Nomina(null, t, periodoInicio, periodoFin, disponibles, LocalDate.now(reloj))));
        }
        if (creadas.isEmpty()) {
            throw new EstadoInvalidoException("Nadie del equipo tiene jornales sin nómina en ese periodo.");
        }
        return creadas;
    }

    @Override
    public List<Nomina> aprobarVarias(Long agricultorId, List<Long> nominaIds) {
        List<Nomina> resultado = new ArrayList<>();
        for (Long id : new LinkedHashSet<>(nominaIds)) {
            Nomina n = nominaDe(agricultorId, id);
            if (n.estaPendiente()) {
                n.aprobar();
                n = nominaRepository.guardar(n);
            }
            resultado.add(n);
        }
        return resultado;
    }

    @Override
    public Nomina quitarJornal(Long nominaId, Long jornalId) {
        Nomina n = nominaRepository
                .buscarPorId(nominaId)
                .orElseThrow(() -> new ResourceNotFoundException("Nómina no encontrada con id: " + nominaId));
        n.quitarJornal(jornalId);
        return nominaRepository.guardar(n);
    }

    @Override
    public Nomina traerJornalesNuevos(Long nominaId) {
        Nomina n = nominaRepository
                .buscarPorId(nominaId)
                .orElseThrow(() -> new ResourceNotFoundException("Nómina no encontrada con id: " + nominaId));
        List<Jornal> nuevos = jornalRepository.buscarDisponiblesParaNomina(
                n.getTrabajador().getId(), n.getPeriodoInicio(), n.getPeriodoFin());
        if (nuevos.isEmpty()) {
            throw new EstadoInvalidoException("No hay jornales nuevos de "
                    + n.getTrabajador().getNombreCompleto() + " en ese periodo: la nómina ya está al día.");
        }
        n.agregarJornales(nuevos);
        return nominaRepository.guardar(n);
    }

    /** La nómina existe y es del agricultor (null: Administrador, cualquiera). */
    private Nomina nominaDe(Long agricultorId, Long id) {
        Nomina n = nominaRepository
                .buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nómina no encontrada con id: " + id));
        if (agricultorId != null
                && (n.getTrabajador() == null
                        || !agricultorId.equals(n.getTrabajador().getAgricultorId()))) {
            throw new ResourceNotFoundException("Nómina no encontrada con id: " + id);
        }
        return n;
    }

    /**
     * Solo aprueba: PENDIENTE → APROBADA.
     * La nómina pasa a PAGADA cuando se registra el pago (PagoService.registrarPago).
     */
    @Override
    public Nomina aprobarNomina(Long nominaId) {
        Nomina nomina = nominaRepository
                .buscarPorId(nominaId)
                .orElseThrow(() -> new ResourceNotFoundException("Nómina no encontrada con id: " + nominaId));
        nomina.aprobar();
        return nominaRepository.guardar(nomina);
    }

    @Override
    public void anularNomina(Long nominaId) {
        Nomina nomina = nominaRepository
                .buscarPorId(nominaId)
                .orElseThrow(() -> new ResourceNotFoundException("Nómina no encontrada con id: " + nominaId));
        nomina.anular();
        nominaRepository.guardar(nomina);
    }

    @Override
    public Nomina reactivarNomina(Long nominaId) {
        Nomina nomina = nominaRepository
                .buscarPorId(nominaId)
                .orElseThrow(() -> new ResourceNotFoundException("Nómina no encontrada con id: " + nominaId));

        if (!EstadoNomina.ANULADA.equals(nomina.getEstado())) {
            throw new EstadoInvalidoException("Solo se pueden reactivar nóminas en estado ANULADA.");
        }

        nomina.reactivar();
        return nominaRepository.guardar(nomina);
    }

    @Override
    public void eliminarNomina(Long nominaId) {
        Nomina nomina = nominaRepository
                .buscarPorId(nominaId)
                .orElseThrow(() -> new ResourceNotFoundException("Nómina no encontrada con id: " + nominaId));

        // Una nómina pendiente o anulada se puede borrar: sus jornales quedan libres para otra nómina.
        // Las aprobadas o pagadas no (hay que anularlas antes; las pagadas no se anulan).
        if (!EstadoNomina.PENDIENTE.equals(nomina.getEstado()) && !EstadoNomina.ANULADA.equals(nomina.getEstado())) {
            throw new EstadoInvalidoException(
                    "Solo se pueden eliminar nóminas pendientes o anuladas. Si está aprobada, anúlala primero.");
        }

        nominaRepository.eliminar(nominaId);
    }

    @Override
    public Nomina buscarPorId(Long id) {
        return nominaRepository
                .buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nómina no encontrada con id: " + id));
    }

    @Override
    public List<Nomina> listarPorTrabajador(Long trabajadorId) {
        return nominaRepository.buscarPorTrabajador(trabajadorId);
    }

    @Override
    public List<Nomina> listarPendientesPorTrabajador(Long trabajadorId) {
        return nominaRepository.buscarPorTrabajadorYEstado(trabajadorId, EstadoNomina.PENDIENTE);
    }

    @Override
    public List<Nomina> listarPorPeriodo(LocalDate inicio, LocalDate fin) {
        return nominaRepository.buscarPorPeriodo(inicio, fin);
    }

    @Override
    public List<Nomina> listarTodas() {
        return nominaRepository.listarTodas();
    }

    @Override
    public List<Nomina> listarTodasDe(Long agricultorId) {
        if (agricultorId == null) return List.of();
        return nominaRepository.listarPorAgricultor(agricultorId);
    }

    @Override
    public Pagina<Nomina> pagina(Long agricultorId, Long trabajadorId, EstadoNomina estado, int pagina, int tamano) {
        return nominaRepository.pagina(agricultorId, trabajadorId, estado, pagina, tamano);
    }

    @Override
    public List<ResumenNominas> resumenPorEstado(Long agricultorId, Long trabajadorId) {
        return nominaRepository.resumenPorEstado(agricultorId, trabajadorId);
    }
}

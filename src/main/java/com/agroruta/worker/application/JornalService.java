package com.agroruta.worker.application;

import com.agroruta.shared.exception.BusinessException;
import com.agroruta.shared.exception.EstadoInvalidoException;
import com.agroruta.shared.exception.ResourceNotFoundException;
import com.agroruta.shared.util.ZonaHoraria;
import com.agroruta.worker.application.ports.in.RegistrarJornalUseCase;
import com.agroruta.worker.application.ports.out.CultivoPort;
import com.agroruta.worker.application.ports.out.JornalRepository;
import com.agroruta.worker.application.ports.out.LaborRepository;
import com.agroruta.worker.application.ports.out.NominaRepository;
import com.agroruta.worker.application.ports.out.TrabajadorRepository;
import com.agroruta.worker.domain.CultivoInfo;
import com.agroruta.worker.domain.EstadoNomina;
import com.agroruta.worker.domain.Jornal;
import com.agroruta.worker.domain.Labor;
import com.agroruta.worker.domain.PlanillaSemanal;
import com.agroruta.worker.domain.Trabajador;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class JornalService implements RegistrarJornalUseCase {
    private static final ZoneId ZONA = ZonaHoraria.COLOMBIA;

    private final JornalRepository jornalRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final LaborRepository laborRepository;
    private final CultivoPort cultivoPort;
    private final Clock reloj;

    public JornalService(
            JornalRepository jornalRepository,
            TrabajadorRepository trabajadorRepository,
            LaborRepository laborRepository,
            CultivoPort cultivoPort,
            Clock reloj) {
        this.reloj = reloj;
        this.jornalRepository = jornalRepository;
        this.trabajadorRepository = trabajadorRepository;
        this.laborRepository = laborRepository;
        this.cultivoPort = cultivoPort;
    }

    public Jornal registrarJornal(
            Long trabajadorId,
            Long cultivoId,
            String nombreCultivo,
            LocalDate fecha,
            List<Long> actividadIds,
            String observaciones) {
        return registrarJornal(trabajadorId, cultivoId, nombreCultivo, fecha, actividadIds, observaciones, null);
    }

    @Override
    public Jornal registrarJornal(
            Long trabajadorId,
            Long cultivoId,
            String nombreCultivo,
            LocalDate fecha,
            List<Long> actividadIds,
            String observaciones,
            java.math.BigDecimal kilos) {
        Jornal jornal = nuevoJornal(trabajadorId, cultivoId, fecha, actividadIds, observaciones, kilos);
        Jornal guardado = jornalRepository.guardar(jornal);
        sumarANominaPendiente(guardado);
        return guardado;
    }

    // ── Nóminas pendientes al día ────────────────────────────────────────────

    /** null en pruebas antiguas: los jornales nuevos no se suman solos a la nómina pendiente */
    private NominaRepository nominaRepository;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    void setNominaRepository(NominaRepository nominaRepository) {
        this.nominaRepository = nominaRepository;
    }

    /**
     * Si el trabajador ya tiene una nómina pendiente que cubre ese día (se generó la quincena y luego se
     * anotó un día que faltaba), el jornal entra en ella y el total se recalcula.
     */
    void sumarANominaPendiente(Jornal j) {
        if (nominaRepository == null || j == null || j.getTrabajador() == null) return;
        nominaRepository.buscarPorTrabajadorYEstado(j.getTrabajador().getId(), EstadoNomina.PENDIENTE).stream()
                .filter(n -> n.cubre(j.getFecha()))
                .findFirst()
                .ifPresent(n -> {
                    n.agregarJornales(List.of(j));
                    nominaRepository.guardar(n);
                });
    }

    /**
     * Anota varios jornales de una vez (mismo cultivo y labores). Si un trabajador ya tiene jornal ese día
     * en ese mismo cultivo, no se repite. Todo o nada: si uno falla, no queda ninguno.
     */
    @Override
    public List<Jornal> registrarVarios(
            Long agricultorId, Long cultivoId, List<Long> actividadIds, List<PlanillaSemanal.Entrada> entradas) {
        List<Jornal> creados = new java.util.ArrayList<>();
        java.util.Set<String> vistos = new java.util.HashSet<>();
        for (PlanillaSemanal.Entrada e : entradas) {
            Trabajador t = trabajadorRepository
                    .buscarPorId(e.trabajadorId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Trabajador no encontrado con id: " + e.trabajadorId()));
            if (agricultorId != null && !agricultorId.equals(t.getAgricultorId())) {
                throw new BusinessException("Uno de los trabajadores no es de tu equipo.");
            }
            if (!vistos.add(e.trabajadorId() + "|" + e.fecha())) continue;
            boolean yaEsta =
                    jornalRepository.buscarPorTrabajadorYPeriodo(e.trabajadorId(), e.fecha(), e.fecha()).stream()
                            .anyMatch(j -> Objects.equals(j.getCultivoId(), cultivoId));
            if (yaEsta) continue;
            Jornal guardado = jornalRepository.guardar(
                    nuevoJornal(e.trabajadorId(), cultivoId, e.fecha(), actividadIds, null, e.kilos()));
            sumarANominaPendiente(guardado);
            creados.add(guardado);
        }
        return creados;
    }

    /**
     * Quita un jornal anotado por error. Si está en una nómina pendiente, sale de ella y el total se recalcula
     * (si era el único, la nómina pendiente se elimina). No se puede si la nómina ya se aprobó o se pagó.
     */
    @Override
    public void eliminarJornal(Long jornalId) {
        Jornal jornal = jornalRepository
                .buscarPorId(jornalId)
                .orElseThrow(() -> new ResourceNotFoundException("Jornal no encontrado con id: " + jornalId));
        EstadoNomina estado =
                jornalRepository.estadosDeNomina(List.of(jornalId)).get(jornalId);
        if (jornal.isLiquidado() || (estado != null && estado != EstadoNomina.PENDIENTE)) {
            throw new EstadoInvalidoException("Este jornal está en una nómina "
                    + (estado == null ? "pagada" : estado.name().toLowerCase(java.util.Locale.ROOT))
                    + ": para cambiarlo, primero anula esa nómina.");
        }
        if (estado == EstadoNomina.PENDIENTE && nominaRepository != null) {
            nominaRepository.buscarPorJornal(jornalId).ifPresent(n -> {
                if (n.getJornales().size() <= 1) nominaRepository.eliminar(n.getId());
                else {
                    n.quitarJornal(jornalId);
                    nominaRepository.guardar(n);
                }
            });
        }
        jornalRepository.eliminar(jornalId);
    }

    private Jornal nuevoJornal(
            Long trabajadorId,
            Long cultivoId,
            LocalDate fecha,
            List<Long> actividadIds,
            String observaciones,
            java.math.BigDecimal kilos) {
        Jornal jornal = nuevoJornalBase(trabajadorId, cultivoId, fecha, actividadIds, observaciones);
        jornal.registrarKilos(kilos);
        return jornal;
    }

    /** El jornal con el trabajador, el cultivo y las labores revisados; sin kilos ni valor especial */
    Jornal nuevoJornalBase(
            Long trabajadorId, Long cultivoId, LocalDate fecha, List<Long> actividadIds, String observaciones) {
        Trabajador trabajador = trabajadorRepository
                .buscarPorId(trabajadorId)
                .orElseThrow(() -> new ResourceNotFoundException("Trabajador no encontrado con id: " + trabajadorId));

        if (!trabajador.estaActivo()) {
            throw new EstadoInvalidoException("El trabajador " + trabajador.getNombreCompleto() + " no está activo.");
        }

        // El cultivo debe existir, seguir activo y estar en una finca del mismo agricultor.
        // El nombre se toma del cultivo real (lote · finca), no de lo que envíe el cliente.
        CultivoInfo cultivo = cultivoPort
                .buscar(cultivoId)
                .orElseThrow(() -> new ResourceNotFoundException("Cultivo no encontrado con id: " + cultivoId));
        if (!Objects.equals(cultivo.agricultorId(), trabajador.getAgricultorId())) {
            throw new BusinessException("El cultivo no pertenece a tus fincas.");
        }
        if (cultivo.finalizado()) {
            throw new BusinessException("El cultivo de " + cultivo.nombre() + " ya está finalizado.");
        }

        Jornal jornal = new Jornal(null, fecha, trabajador, cultivoId, cultivo.nombre(), observaciones);

        for (Long actividadId : actividadIds) {
            jornal.agregarActividad(actividadUsable(actividadId, trabajador.getAgricultorId()));
        }
        return jornal;
    }

    public Jornal agregarActividad(Long jornalId, Long actividadId) {
        Jornal jornal = jornalRepository
                .buscarPorId(jornalId)
                .orElseThrow(() -> new ResourceNotFoundException("Jornal no encontrado con id: " + jornalId));

        Labor actividad = actividadUsable(actividadId, jornal.getTrabajador().getAgricultorId());

        jornal.agregarActividad(actividad);
        return jornalRepository.guardar(jornal);
    }

    public Jornal removerActividad(Long jornalId, Long actividadId) {
        Jornal jornal = jornalRepository
                .buscarPorId(jornalId)
                .orElseThrow(() -> new ResourceNotFoundException("Jornal no encontrado con id: " + jornalId));

        Labor actividad = laborRepository
                .buscarPorId(actividadId)
                .orElseThrow(() -> new ResourceNotFoundException("Labor no encontrada con id: " + actividadId));

        jornal.removerActividad(actividad);
        return jornalRepository.guardar(jornal);
    }

    /** La labor existe y el agricultor la puede usar (es común o es suya). */
    private Labor actividadUsable(Long actividadId, Long agricultorId) {
        Labor actividad = laborRepository
                .buscarPorId(actividadId)
                .orElseThrow(() -> new ResourceNotFoundException("Labor no encontrada con id: " + actividadId));
        if (!actividad.visiblePara(agricultorId)) {
            throw new BusinessException("La labor " + actividad.getNombre() + " no está disponible en tus fincas.");
        }
        return actividad;
    }
}

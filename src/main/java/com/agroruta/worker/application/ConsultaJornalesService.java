package com.agroruta.worker.application;

import com.agroruta.shared.exception.DatoInvalidoException;
import com.agroruta.shared.exception.ResourceNotFoundException;
import com.agroruta.shared.util.Pagina;
import com.agroruta.worker.application.ports.in.ConsultarJornalesUseCase;
import com.agroruta.worker.application.ports.out.CultivoPort;
import com.agroruta.worker.application.ports.out.JornalRepository;
import com.agroruta.worker.application.ports.out.TrabajadorRepository;
import com.agroruta.worker.domain.CultivoInfo;
import com.agroruta.worker.domain.EstadoNomina;
import com.agroruta.worker.domain.Jornal;
import com.agroruta.worker.domain.PlanillaSemanal;
import com.agroruta.worker.domain.RendimientoTrabajador;
import com.agroruta.worker.domain.ResumenJornales;
import com.agroruta.worker.domain.ResumenJornalesInicio;
import com.agroruta.worker.domain.Trabajador;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** La planilla, las listas, los resúmenes y el rendimiento de los jornales (solo lectura). */
@Service
@Transactional(readOnly = true)
public class ConsultaJornalesService implements ConsultarJornalesUseCase {

    private final JornalRepository jornalRepository;
    private final TrabajadorRepository trabajadorRepository;
    private final CultivoPort cultivoPort;
    private final Clock reloj;

    public ConsultaJornalesService(
            JornalRepository jornalRepository,
            TrabajadorRepository trabajadorRepository,
            CultivoPort cultivoPort,
            Clock reloj) {
        this.jornalRepository = jornalRepository;
        this.trabajadorRepository = trabajadorRepository;
        this.cultivoPort = cultivoPort;
        this.reloj = reloj;
    }

    // ── Planilla semanal ─────────────────────────────────────────────────────

    /** Máximo de días que muestra la planilla (dos semanas, para las quincenas) */
    static final int MAX_DIAS_PLANILLA = 16;

    @Transactional(readOnly = true)
    @Override
    public PlanillaSemanal planilla(Long agricultorId, LocalDate inicio, LocalDate fin) {
        if (inicio == null || fin == null || fin.isBefore(inicio)) {
            throw new DatoInvalidoException("Indica el primer y el último día de la planilla.");
        }
        if (ChronoUnit.DAYS.between(inicio, fin) >= MAX_DIAS_PLANILLA) {
            throw new DatoInvalidoException("La planilla muestra como máximo " + MAX_DIAS_PLANILLA + " días.");
        }
        List<Jornal> jornales = jornalRepository.buscarDelEquipo(agricultorId, inicio, fin);
        // Los activos, más quien tuvo jornal esos días aunque ya no esté activo (para no esconder lo anotado)
        Map<Long, Trabajador> filas = new LinkedHashMap<>();
        List<Trabajador> activos = agricultorId == null
                ? trabajadorRepository.listarActivos()
                : trabajadorRepository.listarActivosPorAgricultor(agricultorId);
        activos.forEach(t -> filas.put(t.getId(), t));
        jornales.stream()
                .map(Jornal::getTrabajador)
                .filter(Objects::nonNull)
                .forEach(t -> filas.putIfAbsent(t.getId(), t));
        List<Trabajador> ordenados = filas.values().stream()
                .sorted(Comparator.comparing((Trabajador t) -> !t.estaActivo())
                        .thenComparing(Trabajador::getNombreCompleto, String.CASE_INSENSITIVE_ORDER))
                .toList();
        Map<Long, EstadoNomina> enNomina = jornalRepository.estadosDeNomina(
                jornales.stream().map(Jornal::getId).toList());
        return new PlanillaSemanal(inicio, fin, ordenados, jornales, enNomina);
    }

    // ── Rendimiento por trabajador ───────────────────────────────────────────

    @Transactional(readOnly = true)
    @Override
    public List<RendimientoTrabajador> rendimiento(Long agricultorId, LocalDate inicio, LocalDate fin) {
        LocalDate hasta = fin != null ? fin : LocalDate.now(reloj);
        LocalDate desde = inicio != null ? inicio : hasta.minusDays(89);
        if (hasta.isBefore(desde)) throw new DatoInvalidoException("La fecha final no puede ser antes de la inicial.");
        return jornalRepository.rendimiento(agricultorId, desde, hasta);
    }

    @Transactional(readOnly = true)
    public Jornal buscarPorId(Long id) {
        return jornalRepository
                .buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Jornal no encontrado con id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Jornal> listarPorTrabajador(Long trabajadorId) {
        return jornalRepository.buscarPorTrabajador(trabajadorId);
    }

    @Transactional(readOnly = true)
    public List<Jornal> listarPorTrabajadorYPeriodo(Long trabajadorId, LocalDate inicio, LocalDate fin) {
        return jornalRepository.buscarPorTrabajadorYPeriodo(trabajadorId, inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<Jornal> listarPorCultivo(Long cultivoId) {
        return jornalRepository.buscarPorCultivo(cultivoId);
    }

    @Transactional(readOnly = true)
    public List<Jornal> listarPorCultivoYPeriodo(Long cultivoId, LocalDate inicio, LocalDate fin) {
        return jornalRepository.buscarPorCultivoYPeriodo(cultivoId, inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<CultivoInfo> cultivosDisponibles(Long agricultorId) {
        return cultivoPort.activosDelAgricultor(agricultorId);
    }

    @Transactional(readOnly = true)
    @Override
    public Pagina<Jornal> paginaPorTrabajador(
            Long trabajadorId, LocalDate inicio, LocalDate fin, int pagina, int tamano) {
        return jornalRepository.paginaPorTrabajador(trabajadorId, inicio, fin, pagina, tamano);
    }

    @Transactional(readOnly = true)
    @Override
    public Pagina<Jornal> paginaDelEquipo(
            Long agricultorId, Long trabajadorId, LocalDate inicio, LocalDate fin, int pagina, int tamano) {
        return jornalRepository.paginaDelEquipo(agricultorId, trabajadorId, inicio, fin, pagina, tamano);
    }

    @Transactional(readOnly = true)
    @Override
    public ResumenJornales resumenDelEquipo(Long agricultorId, Long trabajadorId, LocalDate inicio, LocalDate fin) {
        return jornalRepository.resumenDelEquipo(agricultorId, trabajadorId, inicio, fin);
    }

    @Transactional(readOnly = true)
    @Override
    public ResumenJornales resumenPorTrabajador(Long trabajadorId, LocalDate inicio, LocalDate fin) {
        return jornalRepository.resumenPorTrabajador(trabajadorId, inicio, fin);
    }

    @Transactional(readOnly = true)
    @Override
    public ResumenJornalesInicio resumenInicio(Long agricultorId, LocalDate hoy) {
        return jornalRepository.resumenInicio(agricultorId, hoy != null ? hoy : LocalDate.now(reloj));
    }
}

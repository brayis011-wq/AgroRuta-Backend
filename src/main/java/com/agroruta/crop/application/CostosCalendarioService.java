package com.agroruta.crop.application;

import com.agroruta.crop.application.ports.in.CostosCalendarioUseCase;
import com.agroruta.crop.application.ports.in.FincaUseCase;
import com.agroruta.crop.application.ports.in.SiembraUseCase;
import com.agroruta.crop.application.ports.out.ActividadCultivoRepository;
import com.agroruta.crop.application.ports.out.CosechaRepository;
import com.agroruta.crop.application.ports.out.EtapaSiembraRepository;
import com.agroruta.crop.application.ports.out.FincaRepository;
import com.agroruta.crop.application.ports.out.FumigacionRepository;
import com.agroruta.crop.application.ports.out.LoteRepository;
import com.agroruta.crop.application.ports.out.ManoObraPort;
import com.agroruta.crop.application.ports.out.SiembraRepository;
import com.agroruta.crop.application.ports.out.VentasSiembraPort;
import com.agroruta.crop.domain.*;
import com.agroruta.crop.domain.CalendarioCultivo.DatosSiembra;
import com.agroruta.crop.domain.CalendarioCultivo.Historial;
import com.agroruta.shared.exception.BusinessException;
import com.agroruta.shared.util.ZonaHoraria;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Costos de una temporada y calendario de cultivo (por siembra o por finca). */
@Service
@Transactional(readOnly = true)
public class CostosCalendarioService implements CostosCalendarioUseCase {

    static final ZoneId ZONA = ZonaHoraria.COLOMBIA;
    /** Rango máximo que se puede pedir al calendario */
    static final long MAX_DIAS = 400;

    private final SiembraUseCase siembraUseCase;
    private final FincaUseCase fincaUseCase;
    private final FincaRepository fincaRepository;
    private final LoteRepository loteRepository;
    private final SiembraRepository siembraRepository;
    private final EtapaSiembraRepository etapaRepository;
    private final ActividadCultivoRepository actividadRepository;
    private final FumigacionRepository fumigacionRepository;
    private final CosechaRepository cosechaRepository;
    private final ManoObraPort manoObraPort;
    private final VentasSiembraPort ventasPort;
    /** Labores que se repiten */
    private final ActividadProgramadaService programadas;

    private final Clock reloj;

    public CostosCalendarioService(
            SiembraUseCase siembraUseCase,
            FincaUseCase fincaUseCase,
            FincaRepository fincaRepository,
            LoteRepository loteRepository,
            SiembraRepository siembraRepository,
            EtapaSiembraRepository etapaRepository,
            ActividadCultivoRepository actividadRepository,
            FumigacionRepository fumigacionRepository,
            CosechaRepository cosechaRepository,
            ManoObraPort manoObraPort,
            VentasSiembraPort ventasPort,
            ActividadProgramadaService programadas,
            Clock reloj) {
        this.reloj = reloj;
        this.siembraUseCase = siembraUseCase;
        this.fincaUseCase = fincaUseCase;
        this.fincaRepository = fincaRepository;
        this.loteRepository = loteRepository;
        this.siembraRepository = siembraRepository;
        this.etapaRepository = etapaRepository;
        this.actividadRepository = actividadRepository;
        this.fumigacionRepository = fumigacionRepository;
        this.cosechaRepository = cosechaRepository;
        this.manoObraPort = manoObraPort;
        this.ventasPort = ventasPort;
        this.programadas = programadas;
    }

    // ── Costos ────────────────────────────────────────────────────────

    public CostosSiembra costos(Long siembraId) {
        siembraUseCase.buscarSiembraPorId(siembraId);
        return CalculadoraCostosSiembra.calcular(
                siembraId,
                manoObraPort.jornalesDeSiembra(siembraId),
                fumigacionRepository.findBySiembraId(siembraId),
                actividadRepository.findBySiembraId(siembraId),
                cosechaRepository.findBySiembraId(siembraId),
                ventasPort.ventasDeSiembra(siembraId));
    }

    // ── Calendario ────────────────────────────────────────────────────

    public List<EventoCalendario> calendarioSiembra(Long siembraId, LocalDate desde, LocalDate hasta) {
        Siembra s = siembraUseCase.buscarSiembraPorId(siembraId);
        Lote lote = loteRepository.findById(s.getLoteId()).orElse(null);
        Long agricultorId = lote == null
                ? null
                : fincaRepository
                        .findById(lote.getFincaId())
                        .map(Finca::getAgricultorId)
                        .orElse(null);
        LocalDate[] rango = rango(desde, hasta);
        DatosSiembra datos = datos(s, lote);
        Map<String, Historial> historial = CalendarioCultivo.historialPorCultivo(historialDe(agricultorId));
        List<EventoCalendario> eventos =
                new ArrayList<>(CalendarioCultivo.eventos(datos, historial.get(s.getTipoCultivo()), hoy()));
        eventos.addAll(programadas.eventos(s, datos.loteId(), datos.loteNombre(), rango[0], rango[1], hoy()));
        return CalendarioCultivo.entre(eventos, rango[0], rango[1]);
    }

    public List<EventoCalendario> calendarioFinca(Long fincaId, LocalDate desde, LocalDate hasta) {
        Finca finca = fincaUseCase.buscarFincaPorId(fincaId);
        LocalDate[] rango = rango(desde, hasta);
        Map<String, Historial> historial = CalendarioCultivo.historialPorCultivo(historialDe(finca.getAgricultorId()));
        LocalDate hoy = hoy();
        List<SiembraEnLote> visibles = siembrasDe(loteRepository.findByFincaId(fincaId)).stream()
                .filter(x -> seCruzaCon(x.siembra(), rango))
                .toList();
        List<Long> ids = visibles.stream().map(x -> x.siembra().getId()).toList();
        // Una consulta por tabla para todas las siembras, no cuatro por siembra
        Map<Long, List<EtapaSiembra>> etapas =
                porSiembra(etapaRepository.findBySiembraIds(ids), EtapaSiembra::getSiembraId);
        Map<Long, List<ActividadCultivo>> actividades =
                porSiembra(actividadRepository.findBySiembraIds(ids), ActividadCultivo::getSiembraId);
        Map<Long, List<Fumigacion>> fumigaciones =
                porSiembra(fumigacionRepository.findBySiembraIds(ids), Fumigacion::getSiembraId);
        Map<Long, List<Cosecha>> cosechas = porSiembra(cosechaRepository.findBySiembraIds(ids), Cosecha::getSiembraId);

        List<EventoCalendario> eventos = new ArrayList<>();
        for (SiembraEnLote x : visibles) {
            Siembra s = x.siembra();
            Lote lote = x.lote();
            DatosSiembra datos = new DatosSiembra(
                    s,
                    lote.getId(),
                    lote.getNombre(),
                    etapas.getOrDefault(s.getId(), List.of()),
                    actividades.getOrDefault(s.getId(), List.of()),
                    fumigaciones.getOrDefault(s.getId(), List.of()),
                    cosechas.getOrDefault(s.getId(), List.of()));
            eventos.addAll(CalendarioCultivo.eventos(datos, historial.get(s.getTipoCultivo()), hoy));
            eventos.addAll(programadas.eventos(s, lote.getId(), lote.getNombre(), rango[0], rango[1], hoy));
        }
        return CalendarioCultivo.entre(eventos, rango[0], rango[1]);
    }

    /** La temporada empezó antes del fin del rango y seguía viva al inicio */
    private static boolean seCruzaCon(Siembra s, LocalDate[] rango) {
        boolean empezoAntesDelFin =
                s.getFechaSiembra() == null || !s.getFechaSiembra().isAfter(rango[1]);
        boolean seguiaAlInicio =
                s.estaActiva() || s.getFechaFin() == null || !s.getFechaFin().isBefore(rango[0]);
        return empezoAntesDelFin && seguiaAlInicio;
    }

    private DatosSiembra datos(Siembra s, Lote lote) {
        Long id = s.getId();
        return new DatosSiembra(
                s,
                lote == null ? s.getLoteId() : lote.getId(),
                lote == null ? null : lote.getNombre(),
                etapaRepository.findBySiembraId(id),
                actividadRepository.findBySiembraId(id),
                fumigacionRepository.findBySiembraId(id),
                cosechaRepository.findBySiembraId(id));
    }

    /** Temporadas terminadas del agricultor (todas sus fincas), con etapas y cosechas */
    private List<DatosSiembra> historialDe(Long agricultorId) {
        if (agricultorId == null) return new ArrayList<>();
        List<Long> fincas = fincaRepository.findByAgricultorId(agricultorId).stream()
                .map(Finca::getId)
                .toList();
        List<SiembraEnLote> terminadas = siembrasDe(loteRepository.findByFincaIds(fincas)).stream()
                .filter(x -> !x.siembra().estaActiva())
                .toList();
        List<Long> ids = terminadas.stream().map(x -> x.siembra().getId()).toList();
        Map<Long, List<EtapaSiembra>> etapas =
                porSiembra(etapaRepository.findBySiembraIds(ids), EtapaSiembra::getSiembraId);
        Map<Long, List<Cosecha>> cosechas = porSiembra(cosechaRepository.findBySiembraIds(ids), Cosecha::getSiembraId);
        List<DatosSiembra> lista = new ArrayList<>();
        for (SiembraEnLote x : terminadas) {
            Long id = x.siembra().getId();
            lista.add(new DatosSiembra(
                    x.siembra(),
                    x.lote().getId(),
                    x.lote().getNombre(),
                    etapas.getOrDefault(id, List.of()),
                    List.of(),
                    List.of(),
                    cosechas.getOrDefault(id, List.of())));
        }
        return lista;
    }

    private record SiembraEnLote(Siembra siembra, Lote lote) {}

    /** Las siembras de los lotes (en el orden de los lotes, la más reciente primero), en una consulta */
    private List<SiembraEnLote> siembrasDe(List<Lote> lotes) {
        Map<Long, List<Siembra>> porLote = new HashMap<>();
        for (Siembra s : siembraRepository.findHistorialByLoteIds(
                lotes.stream().map(Lote::getId).toList())) {
            porLote.computeIfAbsent(s.getLoteId(), k -> new ArrayList<>()).add(s);
        }
        List<SiembraEnLote> res = new ArrayList<>();
        for (Lote l : lotes) {
            for (Siembra s : porLote.getOrDefault(l.getId(), List.of())) res.add(new SiembraEnLote(s, l));
        }
        return res;
    }

    static <T> Map<Long, List<T>> porSiembra(List<T> registros, Function<T, Long> siembraDe) {
        Map<Long, List<T>> res = new HashMap<>();
        for (T r : registros)
            res.computeIfAbsent(siembraDe.apply(r), k -> new ArrayList<>()).add(r);
        return res;
    }

    /** Por defecto: 30 días atrás y 60 adelante */
    private LocalDate[] rango(LocalDate desde, LocalDate hasta) {
        LocalDate hoy = hoy();
        LocalDate d = desde != null ? desde : hoy.minusDays(30);
        LocalDate h = hasta != null ? hasta : hoy.plusDays(60);
        if (h.isBefore(d)) throw new BusinessException("La fecha final no puede ser anterior a la inicial.");
        if (ChronoUnit.DAYS.between(d, h) > MAX_DIAS)
            throw new BusinessException("El rango del calendario no puede superar 400 días.");
        return new LocalDate[] {d, h};
    }

    LocalDate hoy() {
        return LocalDate.now(reloj);
    }
}

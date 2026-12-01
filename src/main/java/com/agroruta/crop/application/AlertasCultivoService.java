package com.agroruta.crop.application;

import com.agroruta.crop.application.ports.in.AlertasCultivoUseCase;
import com.agroruta.crop.application.ports.out.ActividadCultivoRepository;
import com.agroruta.crop.application.ports.out.FincaRepository;
import com.agroruta.crop.application.ports.out.FumigacionRepository;
import com.agroruta.crop.application.ports.out.LoteRepository;
import com.agroruta.crop.application.ports.out.SiembraRepository;
import com.agroruta.crop.domain.ActividadCultivo;
import com.agroruta.crop.domain.AlertaCultivo;
import com.agroruta.crop.domain.AlertasCultivo;
import com.agroruta.crop.domain.CalendarioCultivo.DatosSiembra;
import com.agroruta.crop.domain.Finca;
import com.agroruta.crop.domain.Fumigacion;
import com.agroruta.crop.domain.Lote;
import com.agroruta.crop.domain.Siembra;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Alertas del día de cada siembra en curso del agricultor. Se arman con una consulta por tabla
 * (fincas, lotes, siembras, actividades y fumigaciones), no con varias por cada lote: el resumen
 * diario recorre a todos los agricultores.
 */
@Service
@Transactional(readOnly = true)
public class AlertasCultivoService implements AlertasCultivoUseCase {

    private final FincaRepository fincaRepository;
    private final LoteRepository loteRepository;
    private final SiembraRepository siembraRepository;
    private final ActividadCultivoRepository actividadRepository;
    private final FumigacionRepository fumigacionRepository;
    /** Labores que se repiten */
    private final ActividadProgramadaService programadas;

    public AlertasCultivoService(
            FincaRepository fincaRepository,
            LoteRepository loteRepository,
            SiembraRepository siembraRepository,
            ActividadCultivoRepository actividadRepository,
            FumigacionRepository fumigacionRepository,
            ActividadProgramadaService programadas) {
        this.fincaRepository = fincaRepository;
        this.loteRepository = loteRepository;
        this.siembraRepository = siembraRepository;
        this.actividadRepository = actividadRepository;
        this.fumigacionRepository = fumigacionRepository;
        this.programadas = programadas;
    }

    @Override
    public List<AlertaCultivo> alertasDelDia(Long agricultorId, LocalDate hoy) {
        List<AlertaCultivo> alertas = new ArrayList<>();
        if (agricultorId == null) return alertas;

        Map<Long, Finca> fincas = new LinkedHashMap<>();
        for (Finca f : fincaRepository.findByAgricultorId(agricultorId)) fincas.put(f.getId(), f);
        // Los lotes en el orden de sus fincas, como se leen en el resumen
        Map<Long, List<Lote>> lotesPorFinca = new LinkedHashMap<>();
        for (Lote l : loteRepository.findByFincaIds(List.copyOf(fincas.keySet()))) {
            lotesPorFinca
                    .computeIfAbsent(l.getFincaId(), k -> new ArrayList<>())
                    .add(l);
        }
        List<Lote> lotes = fincas.keySet().stream()
                .flatMap(id -> lotesPorFinca.getOrDefault(id, List.of()).stream())
                .toList();

        // La siembra en curso de cada lote: la primera activa de su historial (la más reciente)
        Map<Long, Siembra> activaPorLote = new LinkedHashMap<>();
        for (Siembra s : siembraRepository.findHistorialByLoteIds(
                lotes.stream().map(Lote::getId).toList())) {
            if (s.estaActiva()) activaPorLote.putIfAbsent(s.getLoteId(), s);
        }
        List<Long> ids = lotes.stream()
                .map(l -> activaPorLote.get(l.getId()))
                .filter(s -> s != null)
                .map(Siembra::getId)
                .toList();
        Map<Long, List<ActividadCultivo>> actividades = CostosCalendarioService.porSiembra(
                actividadRepository.findBySiembraIds(ids), ActividadCultivo::getSiembraId);
        Map<Long, List<Fumigacion>> fumigaciones = CostosCalendarioService.porSiembra(
                fumigacionRepository.findBySiembraIds(ids), Fumigacion::getSiembraId);

        for (Lote lote : lotes) {
            Siembra s = activaPorLote.get(lote.getId());
            if (s == null) continue;
            String finca = fincas.get(lote.getFincaId()).getNombre();
            DatosSiembra datos = new DatosSiembra(
                    s,
                    lote.getId(),
                    lote.getNombre(),
                    List.of(),
                    actividades.getOrDefault(s.getId(), List.of()),
                    fumigaciones.getOrDefault(s.getId(), List.of()),
                    List.of());
            alertas.addAll(AlertasCultivo.delDia(datos, finca, hoy));
            alertas.addAll(programadas.alertas(s, finca, lote.getNombre(), hoy));
        }
        return alertas;
    }
}

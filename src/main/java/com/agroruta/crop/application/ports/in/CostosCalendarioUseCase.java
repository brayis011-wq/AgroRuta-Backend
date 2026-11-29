package com.agroruta.crop.application.ports.in;

import com.agroruta.crop.domain.CostosSiembra;
import com.agroruta.crop.domain.EventoCalendario;
import java.time.LocalDate;
import java.util.List;

/** Lo que costó y dejó una siembra, y el calendario de lo que pasó y lo que viene. */
public interface CostosCalendarioUseCase {

    CostosSiembra costos(Long siembraId);

    List<EventoCalendario> calendarioSiembra(Long siembraId, LocalDate desde, LocalDate hasta);

    List<EventoCalendario> calendarioFinca(Long fincaId, LocalDate desde, LocalDate hasta);
}

package com.agroruta.crop.infrastructure.web.dto;

import com.agroruta.crop.domain.EventoCalendario;
import java.time.LocalDate;

/** Respuesta de la API con la misma forma que EventoCalendario: así un cambio en el dominio no cambia el JSON. */
public record EventoCalendarioResponse(
        LocalDate fecha,
        String tipo,
        String estado,
        String titulo,
        String detalle,
        Long siembraId,
        Long loteId,
        String loteNombre,
        String cultivo,
        Long refId) {

    public static EventoCalendarioResponse de(EventoCalendario d) {
        return new EventoCalendarioResponse(
                d.fecha(),
                d.tipo(),
                d.estado(),
                d.titulo(),
                d.detalle(),
                d.siembraId(),
                d.loteId(),
                d.loteNombre(),
                d.cultivo(),
                d.refId());
    }
}

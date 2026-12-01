package com.agroruta.user.infrastructure.web.dto;

import com.agroruta.user.domain.SesionAbierta;
import java.time.Instant;

/** Respuesta de la API con la misma forma que SesionAbierta: así un cambio en el dominio no cambia el JSON. */
public record SesionAbiertaResponse(
        Long id, String dispositivo, Instant iniciadaEn, Instant ultimoUso, boolean actual) {

    public static SesionAbiertaResponse de(SesionAbierta d) {
        return new SesionAbiertaResponse(d.id(), d.dispositivo(), d.iniciadaEn(), d.ultimoUso(), d.actual());
    }
}

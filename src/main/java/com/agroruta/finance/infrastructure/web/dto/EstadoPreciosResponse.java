package com.agroruta.finance.infrastructure.web.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Respuesta de la API con la misma forma que EstadoPrecios: así un cambio en el dominio no cambia el JSON. */
public record EstadoPreciosResponse(
        boolean hayPrecios,
        LocalDate ultimaSemana,
        LocalDateTime actualizadoEn,
        boolean actualizando,
        LocalDateTime ultimoIntento,
        String ultimoError) {

    public static EstadoPreciosResponse de(com.agroruta.finance.domain.EstadoPrecios d) {
        return new EstadoPreciosResponse(
                d.hayPrecios(),
                d.ultimaSemana(),
                d.actualizadoEn(),
                d.actualizando(),
                d.ultimoIntento(),
                d.ultimoError());
    }
}

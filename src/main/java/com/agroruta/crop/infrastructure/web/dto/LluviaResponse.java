package com.agroruta.crop.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Respuesta de la API con la misma forma que Lluvia: así un cambio en el dominio no cambia el JSON. */
public record LluviaResponse(LocalDate fecha, BigDecimal milimetros) {

    public static LluviaResponse de(com.agroruta.crop.domain.Lluvia d) {
        return new LluviaResponse(d.fecha(), d.milimetros());
    }
}

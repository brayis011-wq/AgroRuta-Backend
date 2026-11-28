package com.agroruta.crop.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Respuesta de la API con la misma forma que Lluvia.Resumen: así un cambio en el dominio no cambia el JSON. */
public record ResumenLluviaResponse(
        BigDecimal ultimos7,
        BigDecimal ultimos30,
        LocalDate ultimaLluvia,
        Long diasSinLluvia,
        List<LluviaResponse> dias) {

    public static ResumenLluviaResponse de(com.agroruta.crop.domain.Lluvia.Resumen d) {
        return new ResumenLluviaResponse(
                d.ultimos7(),
                d.ultimos30(),
                d.ultimaLluvia(),
                d.diasSinLluvia(),
                d.dias() == null
                        ? null
                        : d.dias().stream()
                                .map(x -> x == null ? null : LluviaResponse.de(x))
                                .toList());
    }

    public record LluviaResponse(LocalDate fecha, BigDecimal milimetros) {

        public static LluviaResponse de(com.agroruta.crop.domain.Lluvia d) {
            return new LluviaResponse(d.fecha(), d.milimetros());
        }
    }
}

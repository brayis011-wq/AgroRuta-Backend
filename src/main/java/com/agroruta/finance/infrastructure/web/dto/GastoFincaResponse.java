package com.agroruta.finance.infrastructure.web.dto;

import com.agroruta.finance.domain.GastoFinca;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Respuesta de la API con la misma forma que GastoFinca: así un cambio en el dominio no cambia el JSON. */
public record GastoFincaResponse(
        Long id,
        Long fincaId,
        String fincaNombre,
        LocalDate fecha,
        String categoria,
        String descripcion,
        BigDecimal monto) {

    public static GastoFincaResponse de(GastoFinca d) {
        return new GastoFincaResponse(
                d.id(),
                d.fincaId(),
                d.fincaNombre(),
                d.fecha(),
                d.categoria() == null ? null : d.categoria().name(),
                d.descripcion(),
                d.monto());
    }
}

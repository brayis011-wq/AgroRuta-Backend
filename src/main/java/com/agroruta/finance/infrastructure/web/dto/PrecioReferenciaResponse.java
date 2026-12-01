package com.agroruta.finance.infrastructure.web.dto;

import com.agroruta.finance.domain.PrecioReferencia;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Respuesta de la API con la misma forma que PrecioReferencia: así un cambio en el dominio no cambia el JSON. */
public record PrecioReferenciaResponse(
        String producto,
        LocalDate semana,
        BigDecimal precioKg,
        BigDecimal minimoKg,
        BigDecimal maximoKg,
        int mercados) {

    public static PrecioReferenciaResponse de(PrecioReferencia d) {
        return new PrecioReferenciaResponse(
                d.producto(), d.semana(), d.precioKg(), d.minimoKg(), d.maximoKg(), d.mercados());
    }
}

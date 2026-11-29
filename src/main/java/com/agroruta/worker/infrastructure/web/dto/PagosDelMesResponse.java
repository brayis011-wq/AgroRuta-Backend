package com.agroruta.worker.infrastructure.web.dto;

import java.math.BigDecimal;

/** Respuesta de la API con la misma forma que PagosDelMes: así un cambio en el dominio no cambia el JSON. */
public record PagosDelMesResponse(String mes, BigDecimal total, long cantidad) {

    public static PagosDelMesResponse de(com.agroruta.worker.domain.PagosDelMes d) {
        return new PagosDelMesResponse(d.mes(), d.total(), d.cantidad());
    }
}

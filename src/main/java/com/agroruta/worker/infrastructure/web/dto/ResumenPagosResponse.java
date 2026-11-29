package com.agroruta.worker.infrastructure.web.dto;

import java.math.BigDecimal;

/** Respuesta de la API con la misma forma que ResumenPagos: así un cambio en el dominio no cambia el JSON. */
public record ResumenPagosResponse(long cantidad, BigDecimal total, long trabajadores) {

    public static ResumenPagosResponse de(com.agroruta.worker.domain.ResumenPagos d) {
        return new ResumenPagosResponse(d.cantidad(), d.total(), d.trabajadores());
    }
}

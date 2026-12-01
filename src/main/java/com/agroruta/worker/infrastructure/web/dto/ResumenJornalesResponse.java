package com.agroruta.worker.infrastructure.web.dto;

import com.agroruta.worker.domain.ResumenJornales;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Respuesta de la API con la misma forma que ResumenJornales: así un cambio en el dominio no cambia el JSON. */
public record ResumenJornalesResponse(
        long cantidad,
        BigDecimal valorTotal,
        long pendientes,
        BigDecimal valorPendiente,
        LocalDate primeraPendiente,
        LocalDate ultimaPendiente) {

    public static ResumenJornalesResponse de(ResumenJornales d) {
        return new ResumenJornalesResponse(
                d.cantidad(),
                d.valorTotal(),
                d.pendientes(),
                d.valorPendiente(),
                d.primeraPendiente(),
                d.ultimaPendiente());
    }
}

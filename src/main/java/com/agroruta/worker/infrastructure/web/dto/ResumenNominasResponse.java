package com.agroruta.worker.infrastructure.web.dto;

import com.agroruta.worker.domain.ResumenNominas;
import java.math.BigDecimal;

/** Respuesta de la API con la misma forma que ResumenNominas: así un cambio en el dominio no cambia el JSON. */
public record ResumenNominasResponse(String estado, long cantidad, BigDecimal total) {

    public static ResumenNominasResponse de(ResumenNominas d) {
        return new ResumenNominasResponse(d.estado() == null ? null : d.estado().name(), d.cantidad(), d.total());
    }
}

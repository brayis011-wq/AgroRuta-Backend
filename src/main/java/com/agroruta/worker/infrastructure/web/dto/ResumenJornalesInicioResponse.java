package com.agroruta.worker.infrastructure.web.dto;

import com.agroruta.worker.domain.ResumenJornalesInicio;
import java.util.List;

/** Respuesta de la API con la misma forma que ResumenJornalesInicio: así un cambio en el dominio no cambia el JSON. */
public record ResumenJornalesInicioResponse(long mesActual, long mesAnterior, List<Long> trabajadoresHoy) {

    public static ResumenJornalesInicioResponse de(ResumenJornalesInicio d) {
        return new ResumenJornalesInicioResponse(d.mesActual(), d.mesAnterior(), d.trabajadoresHoy());
    }
}

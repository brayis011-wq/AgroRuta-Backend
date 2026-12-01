package com.agroruta.worker.infrastructure.web.dto;

import com.agroruta.worker.domain.RendimientoTrabajador;
import java.math.BigDecimal;

/** Respuesta de la API con la misma forma que RendimientoTrabajador: así un cambio en el dominio no cambia el JSON. */
public record RendimientoTrabajadorResponse(
        Long trabajadorId,
        String nombre,
        String cargo,
        String modalidadCargo,
        int diasPorDia,
        BigDecimal kilosPorDia,
        BigDecimal pagadoPorDia,
        int diasPorKilo,
        BigDecimal kilosPorKilo,
        BigDecimal pagadoPorKilo,
        BigDecimal kilosAlDia,
        BigDecimal costoKiloPorDia,
        BigDecimal costoKiloPorKilo) {

    public static RendimientoTrabajadorResponse de(RendimientoTrabajador d) {
        return new RendimientoTrabajadorResponse(
                d.trabajadorId(),
                d.nombre(),
                d.cargo(),
                d.modalidadCargo(),
                d.diasPorDia(),
                d.kilosPorDia(),
                d.pagadoPorDia(),
                d.diasPorKilo(),
                d.kilosPorKilo(),
                d.pagadoPorKilo(),
                d.kilosAlDia(),
                d.costoKiloPorDia(),
                d.costoKiloPorKilo());
    }
}

package com.agroruta.finance.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;

/** Respuesta de la API con la misma forma que ResumenGastos: así un cambio en el dominio no cambia el JSON. */
public record ResumenGastosResponse(
        BigDecimal total, int cantidad, List<ParteResponse> porCategoria, List<ParteResponse> porFinca) {

    public static ResumenGastosResponse de(com.agroruta.finance.domain.ResumenGastos d) {
        return new ResumenGastosResponse(
                d.total(),
                d.cantidad(),
                d.porCategoria() == null
                        ? null
                        : d.porCategoria().stream()
                                .map(x -> x == null ? null : ParteResponse.de(x))
                                .toList(),
                d.porFinca() == null
                        ? null
                        : d.porFinca().stream()
                                .map(x -> x == null ? null : ParteResponse.de(x))
                                .toList());
    }

    public record ParteResponse(String clave, String nombre, BigDecimal total, int cantidad) {

        public static ParteResponse de(com.agroruta.finance.domain.ResumenGastos.Parte d) {
            return new ParteResponse(d.clave(), d.nombre(), d.total(), d.cantidad());
        }
    }
}

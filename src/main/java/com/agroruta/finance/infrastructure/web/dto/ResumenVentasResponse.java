package com.agroruta.finance.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;

/** Respuesta de la API con la misma forma que ResumenVentas: así un cambio en el dominio no cambia el JSON. */
public record ResumenVentasResponse(
        BigDecimal porCobrar,
        BigDecimal vencido,
        int ventasPendientes,
        int ventasVencidas,
        BigDecimal vendidoMes,
        BigDecimal cobradoMes,
        List<DeudorResponse> compradores) {

    public static ResumenVentasResponse de(com.agroruta.finance.domain.ResumenVentas d) {
        return new ResumenVentasResponse(
                d.porCobrar(),
                d.vencido(),
                d.ventasPendientes(),
                d.ventasVencidas(),
                d.vendidoMes(),
                d.cobradoMes(),
                d.compradores() == null
                        ? null
                        : d.compradores().stream()
                                .map(x -> x == null ? null : DeudorResponse.de(x))
                                .toList());
    }

    public record DeudorResponse(String comprador, BigDecimal saldo, int ventas, boolean conVencidas) {

        public static DeudorResponse de(com.agroruta.finance.domain.ResumenVentas.Deudor d) {
            return new DeudorResponse(d.comprador(), d.saldo(), d.ventas(), d.conVencidas());
        }
    }
}

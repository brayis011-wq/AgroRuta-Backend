package com.agroruta.inventory.infrastructure.web.dto;

import java.time.LocalDate;

/** Respuesta de la API con la misma forma que StockInsumo: así un cambio en el dominio no cambia el JSON. */
public record StockInsumoResponse(
        Long insumoId,
        String nombre,
        String tipo,
        String unidadBase,
        double cantidad,
        Double stockMinimo,
        Double costoPromedio,
        Double valorStock,
        String estado,
        LocalDate ultimoMovimiento) {

    public static StockInsumoResponse de(com.agroruta.inventory.domain.StockInsumo d) {
        return new StockInsumoResponse(
                d.insumoId(),
                d.nombre(),
                d.tipo(),
                d.unidadBase() == null ? null : d.unidadBase().name(),
                d.cantidad(),
                d.stockMinimo(),
                d.costoPromedio(),
                d.valorStock(),
                d.estado() == null ? null : d.estado().name(),
                d.ultimoMovimiento());
    }
}

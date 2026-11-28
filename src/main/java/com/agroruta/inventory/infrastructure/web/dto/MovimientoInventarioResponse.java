package com.agroruta.inventory.infrastructure.web.dto;

import com.agroruta.inventory.domain.MovimientoInventario;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Un movimiento de la bodega (compra, uso o ajuste), con la misma forma que antes tenía en la API. */
public record MovimientoInventarioResponse(
        Long id,
        Long agricultorId,
        Long insumoId,
        String tipo,
        double cantidad,
        LocalDate fecha,
        BigDecimal costoTotal,
        String proveedor,
        Long fumigacionId,
        Long actividadId,
        String observaciones,
        LocalDateTime creadoEn) {

    public static MovimientoInventarioResponse de(MovimientoInventario m) {
        return new MovimientoInventarioResponse(
                m.getId(),
                m.getAgricultorId(),
                m.getInsumoId(),
                m.getTipo() == null ? null : m.getTipo().name(),
                m.getCantidad(),
                m.getFecha(),
                m.getCostoTotal(),
                m.getProveedor(),
                m.getFumigacionId(),
                m.getActividadId(),
                m.getObservaciones(),
                m.getCreadoEn());
    }
}

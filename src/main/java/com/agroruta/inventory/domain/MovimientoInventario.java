package com.agroruta.inventory.domain;

import com.agroruta.shared.exception.EstadoInvalidoException;
import com.agroruta.shared.util.Dinero;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Una entrada o salida de un insumo en la bodega de un agricultor.
 * La cantidad está en la unidad base del insumo (ml o g) y siempre es positiva, salvo en los
 * ajustes, donde el signo dice si se sumó o se restó.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(builderMethodName = "reconstituir")
public class MovimientoInventario {

    private Long id;
    private Long agricultorId;
    private Long insumoId;
    private TipoMovimiento tipo;
    private double cantidad;
    private LocalDate fecha;
    /** Lo que costó la compra completa (COP); null en usos y ajustes */
    private BigDecimal costoTotal;

    private String proveedor;
    /** Fumigación que gastó el producto (solo en USO) */
    private Long fumigacionId;
    /** Actividad (abonado...) que gastó el producto (solo en USO) */
    private Long actividadId;

    private String observaciones;
    private LocalDateTime creadoEn;

    public static MovimientoInventario compra(
            Long agricultorId,
            Long insumoId,
            double cantidadBase,
            BigDecimal costoTotal,
            LocalDate fecha,
            String proveedor,
            String observaciones,
            LocalDateTime creadoEn) {
        MovimientoInventario m = base(agricultorId, insumoId, TipoMovimiento.COMPRA, cantidadBase, fecha, creadoEn);
        m.costoTotal = Dinero.redondear(costoTotal);
        m.proveedor = vacioANull(proveedor);
        m.observaciones = vacioANull(observaciones);
        return m;
    }

    public static MovimientoInventario uso(
            Long agricultorId,
            Long insumoId,
            double cantidadBase,
            LocalDate fecha,
            Long fumigacionId,
            LocalDateTime creadoEn) {
        MovimientoInventario m = base(agricultorId, insumoId, TipoMovimiento.USO, cantidadBase, fecha, creadoEn);
        m.fumigacionId = fumigacionId;
        return m;
    }

    public static MovimientoInventario usoDeActividad(
            Long agricultorId,
            Long insumoId,
            double cantidadBase,
            LocalDate fecha,
            Long actividadId,
            LocalDateTime creadoEn) {
        MovimientoInventario m = base(agricultorId, insumoId, TipoMovimiento.USO, cantidadBase, fecha, creadoEn);
        m.actividadId = actividadId;
        return m;
    }

    /** @param diferencia positiva si sobraba producto, negativa si faltaba */
    public static MovimientoInventario ajuste(
            Long agricultorId,
            Long insumoId,
            double diferencia,
            LocalDate fecha,
            String observaciones,
            LocalDateTime creadoEn) {
        MovimientoInventario m = base(agricultorId, insumoId, TipoMovimiento.AJUSTE, diferencia, fecha, creadoEn);
        m.observaciones = vacioANull(observaciones);
        return m;
    }

    /** Cuánto suma (o resta) al stock */
    public double efecto() {
        return switch (tipo) {
            case COMPRA, AJUSTE -> cantidad;
            case USO -> -cantidad;
        };
    }

    private static MovimientoInventario base(
            Long agricultorId,
            Long insumoId,
            TipoMovimiento tipo,
            double cantidad,
            LocalDate fecha,
            LocalDateTime creadoEn) {
        MovimientoInventario m = new MovimientoInventario();
        m.agricultorId = agricultorId;
        m.insumoId = insumoId;
        m.tipo = tipo;
        m.cantidad = cantidad;
        m.fecha = fecha;
        m.creadoEn = creadoEn;
        return m;
    }

    private static String vacioANull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    /** Reutiliza el gasto ya anotado de una fumigación o actividad cuando esta se corrige */
    public void corregirUso(
            Long nuevoAgricultorId, Long nuevoInsumoId, double nuevaCantidadBase, LocalDate nuevaFecha) {
        if (tipo != TipoMovimiento.USO) throw new EstadoInvalidoException("Solo se corrige así el gasto de producto.");
        this.agricultorId = nuevoAgricultorId;
        this.insumoId = nuevoInsumoId;
        this.cantidad = nuevaCantidadBase;
        this.fecha = nuevaFecha;
    }
}

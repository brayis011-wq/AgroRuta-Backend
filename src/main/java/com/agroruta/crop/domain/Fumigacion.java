package com.agroruta.crop.domain;

import com.agroruta.shared.util.Dinero;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Modelo de dominio de Fumigación (refactorizado).
 * ...
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(builderMethodName = "reconstituir")
public class Fumigacion {

    private Long id;
    private LocalDate fecha;
    private String producto;
    private Long agriculturalInputId;
    private Double dosis;
    private UnidadMedida unidadMedida;
    private Double areaAplicada;
    private String observaciones;
    private Long siembraId;
    /** Días sin cosechar después de aplicar (periodo de carencia) */
    private Integer diasCarencia;
    /** Horas sin entrar al lote después de aplicar */
    private Integer reentradaHoras;
    /** Costo del producto aplicado (COP) */
    private BigDecimal costo;
    /** Producto gastado en total (se descuenta de la bodega); la dosis es una concentración */
    private Double cantidadUsada;

    private UnidadMedida unidadCantidad;

    public static Fumigacion fromCatalog(
            LocalDate fecha,
            String producto,
            Long agriculturalInputId,
            Double dosis,
            UnidadMedida unidadMedida,
            Double areaAplicada,
            String observaciones,
            Long siembraId) {

        Fumigacion f = new Fumigacion();
        f.fecha = fecha;
        f.producto = producto;
        f.agriculturalInputId = agriculturalInputId;
        f.dosis = dosis;
        f.unidadMedida = unidadMedida;
        f.areaAplicada = areaAplicada;
        f.observaciones = observaciones;
        f.siembraId = siembraId;
        return f;
    }

    public static Fumigacion fromManualEntry(
            LocalDate fecha,
            String producto,
            Double dosis,
            UnidadMedida unidadMedida,
            Double areaAplicada,
            String observaciones,
            Long siembraId) {

        return fromCatalog(fecha, producto, null, dosis, unidadMedida, areaAplicada, observaciones, siembraId);
    }

    public void fijarRestricciones(RestriccionesFumigacion r) {
        if (r == null) return;
        this.diasCarencia = r.diasCarencia();
        this.reentradaHoras = r.reentradaHoras();
        this.costo = Dinero.redondear(r.costo());
        if (r.tieneCantidadUsada()) {
            this.cantidadUsada = r.cantidadUsada();
            this.unidadCantidad = UnidadMedida.valueOf(r.unidadCantidad().trim().toUpperCase());
        } else {
            this.cantidadUsada = null;
            this.unidadCantidad = null;
        }
    }

    /** ¿Hay que descontar producto de la bodega? Solo con insumo del catálogo y cantidad usada */
    public boolean descuentaDeBodega() {
        return tieneInsumoDelCatalogo() && cantidadUsada != null && unidadCantidad != null;
    }

    public boolean tieneInsumoDelCatalogo() {
        return this.agriculturalInputId != null;
    }

    /** Lo que costó el producto, a precio promedio de la bodega */
    public void asignarCosto(BigDecimal nuevoCosto) {
        this.costo = Dinero.redondear(nuevoCosto);
    }

    /**
     * Corrige la fumigación. Lo que llega en null se conserva, menos las observaciones. Si se escribe el
     * producto a mano, deja de apuntar al catálogo (insumoId null).
     */
    public void corregir(
            LocalDate nuevaFecha,
            String nuevoProducto,
            Long insumoId,
            Double nuevaDosis,
            UnidadMedida nuevaUnidad,
            Double nuevaArea,
            String nuevasObservaciones) {
        if (nuevaFecha != null) this.fecha = nuevaFecha;
        if (nuevoProducto != null && !nuevoProducto.isBlank()) {
            this.producto = nuevoProducto.trim();
            this.agriculturalInputId = insumoId;
        }
        if (nuevaDosis != null) this.dosis = nuevaDosis;
        if (nuevaUnidad != null) this.unidadMedida = nuevaUnidad;
        if (nuevaArea != null) this.areaAplicada = nuevaArea;
        this.observaciones = nuevasObservaciones;
    }
}

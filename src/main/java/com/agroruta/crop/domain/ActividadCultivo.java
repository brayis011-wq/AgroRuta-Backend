package com.agroruta.crop.domain;

import com.agroruta.shared.util.Dinero;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(builderMethodName = "reconstituir")
public class ActividadCultivo {

    private Long id;
    private TipoActividad tipo;
    private String descripcion;
    private LocalDate fecha;
    private Long siembraId;
    /** Costo de materiales o servicios de la actividad (COP), aparte de los jornales */
    private BigDecimal costo;
    /** Insumo que se gastó (abonado...): nombre, producto de la bodega y cantidad total usada */
    private String producto;

    private Long agriculturalInputId;
    private Double cantidadUsada;
    private String unidadCantidad;

    public ActividadCultivo(Long id, TipoActividad tipo, String descripcion, LocalDate fecha, Long siembraId) {
        this.id = id;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.siembraId = siembraId;
    }

    /** Deja el insumo de la actividad como viene (null = sin insumo) */
    public void usarInsumo(UsoInsumo uso) {
        boolean hay = uso != null && ((uso.producto() != null && !uso.producto().isBlank()) || uso.insumoId() != null);
        this.producto = hay && uso.producto() != null ? uso.producto().trim() : null;
        this.agriculturalInputId = hay ? uso.insumoId() : null;
        this.cantidadUsada = hay ? uso.cantidad() : null;
        this.unidadCantidad = hay && uso.cantidad() != null ? uso.unidad() : null;
    }

    public UsoInsumo usoInsumo() {
        return producto == null && agriculturalInputId == null
                ? null
                : new UsoInsumo(agriculturalInputId, producto, cantidadUsada, unidadCantidad);
    }

    /** Lo que costaron los materiales de la actividad (o el insumo, a precio promedio de la bodega) */
    public void asignarCosto(BigDecimal nuevoCosto) {
        this.costo = Dinero.redondear(nuevoCosto);
    }

    /** Corrige qué se hizo, cuándo y la descripción (el servicio ya revisó que no quede repetida) */
    public void corregir(TipoActividad nuevoTipo, LocalDate nuevaFecha, String nuevaDescripcion) {
        this.tipo = nuevoTipo;
        this.fecha = nuevaFecha;
        this.descripcion = nuevaDescripcion == null ? null : nuevaDescripcion.trim();
    }
}

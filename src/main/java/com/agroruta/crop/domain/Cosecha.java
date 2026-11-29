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
public class Cosecha {

    private Long id;
    private LocalDate fecha;
    private Double cantidadKg;
    private CalidadCosecha calidad;
    private String observaciones;
    private Long siembraId;
    /** Precio de venta por kilo (COP); null si no se registró */
    private BigDecimal precioKg;
    /** Se registró dentro del periodo de carencia de una fumigación (la persona lo confirmó) */
    private boolean enCarencia;
    /** Quién la recogió (sus jornales); no se guarda aquí, lo llena el servicio al leerla */
    private java.util.List<RecolectorCosecha> recolectores = java.util.List.of();

    public Cosecha(
            Long id, LocalDate fecha, Double cantidadKg, CalidadCosecha calidad, String observaciones, Long siembraId) {
        this.id = id;
        this.fecha = fecha;
        this.cantidadKg = cantidadKg;
        this.calidad = calidad;
        this.observaciones = observaciones;
        this.siembraId = siembraId;
    }

    /** Precio de venta por kilo; null si todavía no se sabe */
    public void ponerPrecio(BigDecimal nuevoPrecio) {
        this.precioKg = Dinero.redondear(nuevoPrecio);
    }

    /** Se cosechó dentro del periodo de carencia de una fumigación (el agricultor lo confirmó) */
    public void marcarCarencia(boolean dentroDeCarencia) {
        this.enCarencia = dentroDeCarencia;
    }

    /** Quién la recogió (viene del módulo de trabajadores; no se guarda con la cosecha) */
    public void adjuntarRecolectores(java.util.List<RecolectorCosecha> lista) {
        this.recolectores = lista;
    }

    /** Corrige la cosecha: fecha y kilos solo si llegan; calidad y observaciones siempre */
    public void corregir(
            LocalDate nuevaFecha, Double nuevosKilos, CalidadCosecha nuevaCalidad, String nuevasObservaciones) {
        if (nuevaFecha != null) this.fecha = nuevaFecha;
        if (nuevosKilos != null) this.cantidadKg = nuevosKilos;
        this.calidad = nuevaCalidad;
        this.observaciones = nuevasObservaciones;
    }

    /** Nunca null: sin recolectores anotados es una lista vacía */
    public java.util.List<RecolectorCosecha> getRecolectores() {
        return recolectores == null ? java.util.List.of() : recolectores;
    }
}

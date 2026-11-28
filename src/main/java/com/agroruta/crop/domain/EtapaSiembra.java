package com.agroruta.crop.domain;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Registro de cuándo una siembra entró en una etapa (germinación, crecimiento...). */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder(builderMethodName = "reconstituir")
public class EtapaSiembra {

    private Long id;
    private Long siembraId;
    private EstadoCultivo etapa;
    private LocalDate fecha;

    /** Corrige el día en que empezó la etapa */
    public void cambiarFecha(LocalDate nuevaFecha) {
        this.fecha = nuevaFecha;
    }
}

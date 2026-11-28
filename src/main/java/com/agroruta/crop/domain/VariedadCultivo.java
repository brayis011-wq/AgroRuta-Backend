package com.agroruta.crop.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Variedad de un cultivo del catálogo (p. ej. Castillo para café). */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder(builderMethodName = "reconstituir")
public class VariedadCultivo {
    private Long id;
    private String nombre;
    private boolean activo = true;
    private Long tipoCultivoId;
    private String tipoCultivoNombre;
    /** Solo se puede sembrar si la variedad y su cultivo están activos */
    private boolean tipoCultivoActivo = true;

    /** Se ofrece o se deja de ofrecer en el catálogo (lo ya sembrado conserva su nombre) */
    public void cambiarEstado(boolean nuevoEstado) {
        this.activo = nuevoEstado;
    }
}

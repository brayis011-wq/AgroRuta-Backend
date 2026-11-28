package com.agroruta.crop.domain;

import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Un cultivo del catálogo (uchuva, café, aguacate...) con sus variedades. */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder(builderMethodName = "reconstituir")
public class TipoCultivo {
    private Long id;
    private String nombre;
    private boolean activo = true;
    private List<VariedadCultivo> variedades = new ArrayList<>();

    /** Se ofrece o se deja de ofrecer en el catálogo (lo ya sembrado conserva su nombre) */
    public void cambiarEstado(boolean nuevoEstado) {
        this.activo = nuevoEstado;
    }
}

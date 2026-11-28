package com.agroruta.report.domain;

import java.util.List;

/** Lo que va en el cuaderno de campo: las aplicaciones del periodo y la finca (null si son todas). */
public record CuadernoCampo(List<AplicacionCampo> aplicaciones, String nombreFinca) {

    public CuadernoCampo {
        aplicaciones = aplicaciones == null ? List.of() : List.copyOf(aplicaciones);
    }
}

package com.agroruta.report.domain;

import java.math.BigDecimal;
import java.util.List;

/** Gastos de las fincas que no son de una siembra (transporte, herramientas…), para la ganancia real. */
public record GastosGenerales(BigDecimal total, List<Parte> porCategoria) {

    public record Parte(String categoria, BigDecimal total) {}

    public static final GastosGenerales NINGUNO = new GastosGenerales(BigDecimal.ZERO, List.of());

    public GastosGenerales {
        porCategoria = porCategoria == null ? List.of() : List.copyOf(porCategoria);
    }
}

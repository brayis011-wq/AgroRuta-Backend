package com.agroruta.report.domain;

import java.math.BigDecimal;

/**
 * Lo que costó y lo que dejó una temporada, para los reportes (pesos colombianos).
 * Es el resumen de los costos de la siembra: sin el detalle por trabajador ni por mes.
 */
public record CostosTemporada(
        BigDecimal manoObra,
        int jornales,
        BigDecimal insumos,
        BigDecimal otros,
        BigDecimal costoTotal,
        BigDecimal ingresos,
        double kgTotal,
        /** Kilos de cosechas que tienen precio de venta */
        double kgConPrecio,
        /** Ingresos − costos; null si ninguna cosecha tiene precio */
        BigDecimal ganancia,
        /** Costo total ÷ kilos cosechados; null sin cosechas */
        BigDecimal costoPorKg) {}

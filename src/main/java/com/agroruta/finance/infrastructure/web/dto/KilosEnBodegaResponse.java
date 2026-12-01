package com.agroruta.finance.infrastructure.web.dto;

import com.agroruta.finance.domain.KilosEnBodega;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Respuesta de la API con la misma forma que KilosEnBodega: así un cambio en el dominio no cambia el JSON. */
public record KilosEnBodegaResponse(
        Long siembraId,
        String cultivo,
        String variedad,
        String lote,
        String finca,
        BigDecimal kgCosechados,
        BigDecimal kgVendidos,
        LocalDate ultimaCosecha,
        boolean finalizada,
        BigDecimal kgSinCosecha,
        BigDecimal kgDisponibles) {

    public static KilosEnBodegaResponse de(KilosEnBodega d) {
        return new KilosEnBodegaResponse(
                d.siembraId(),
                d.cultivo(),
                d.variedad(),
                d.lote(),
                d.finca(),
                d.kgCosechados(),
                d.kgVendidos(),
                d.ultimaCosecha(),
                d.finalizada(),
                d.kgSinCosecha(),
                d.kgDisponibles());
    }
}

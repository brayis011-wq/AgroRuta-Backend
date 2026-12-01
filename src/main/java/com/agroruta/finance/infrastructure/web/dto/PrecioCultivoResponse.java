package com.agroruta.finance.infrastructure.web.dto;

import com.agroruta.finance.domain.PrecioCultivo;
import com.agroruta.finance.domain.PrecioReferencia;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Respuesta de la API con la misma forma que PrecioCultivo: así un cambio en el dominio no cambia el JSON. */
public record PrecioCultivoResponse(
        String cultivo,
        String fuente,
        String producto,
        BigDecimal precioKg,
        BigDecimal minimoKg,
        BigDecimal maximoKg,
        LocalDate semana,
        Integer mercados,
        boolean elegido,
        List<PrecioReferenciaResponse> alternativas) {

    public static PrecioCultivoResponse de(PrecioCultivo d) {
        return new PrecioCultivoResponse(
                d.cultivo(),
                d.fuente(),
                d.producto(),
                d.precioKg(),
                d.minimoKg(),
                d.maximoKg(),
                d.semana(),
                d.mercados(),
                d.elegido(),
                d.alternativas() == null
                        ? null
                        : d.alternativas().stream()
                                .map(x -> x == null ? null : PrecioReferenciaResponse.de(x))
                                .toList());
    }

    public record PrecioReferenciaResponse(
            String producto,
            LocalDate semana,
            BigDecimal precioKg,
            BigDecimal minimoKg,
            BigDecimal maximoKg,
            int mercados) {

        public static PrecioReferenciaResponse de(PrecioReferencia d) {
            return new PrecioReferenciaResponse(
                    d.producto(), d.semana(), d.precioKg(), d.minimoKg(), d.maximoKg(), d.mercados());
        }
    }
}

package com.agroruta.notification.infrastructure.web.dto;

import com.agroruta.weather.domain.ConsejoClima;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Respuesta de la API con la misma forma que ConsejoClima: así un cambio en el dominio no cambia el JSON. */
public record ConsejoClimaResponse(
        String tipo,
        String nivel,
        Long fincaId,
        String finca,
        String lote,
        String cultivo,
        LocalDate dia,
        String motivo,
        LocalDateTime problemaDesde,
        LocalDateTime ventanaInicio,
        LocalDateTime ventanaFin,
        Double valor) {

    public static ConsejoClimaResponse de(ConsejoClima d) {
        return new ConsejoClimaResponse(
                d.tipo() == null ? null : d.tipo().name(),
                d.nivel() == null ? null : d.nivel().name(),
                d.fincaId(),
                d.finca(),
                d.lote(),
                d.cultivo(),
                d.dia(),
                d.motivo(),
                d.problemaDesde(),
                d.ventanaInicio(),
                d.ventanaFin(),
                d.valor());
    }
}

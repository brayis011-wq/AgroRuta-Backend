package com.agroruta.crop.infrastructure.web.dto;

import com.agroruta.crop.domain.DiagnosticoPlaga;
import java.time.LocalDateTime;
import java.util.List;

/** Respuesta de la API con la misma forma que DiagnosticoPlaga: así un cambio en el dominio no cambia el JSON. */
public record DiagnosticoPlagaResponse(
        Long id,
        Long siembraId,
        LocalDateTime fecha,
        String nota,
        String problema,
        String tipo,
        String confianza,
        String sintomas,
        List<String> recomendaciones,
        List<String> otrasPosibilidades,
        String advertencia) {

    public static DiagnosticoPlagaResponse de(DiagnosticoPlaga d) {
        return new DiagnosticoPlagaResponse(
                d.id(),
                d.siembraId(),
                d.fecha(),
                d.nota(),
                d.problema(),
                d.tipo() == null ? null : d.tipo().name(),
                d.confianza() == null ? null : d.confianza().name(),
                d.sintomas(),
                d.recomendaciones(),
                d.otrasPosibilidades(),
                d.advertencia());
    }
}

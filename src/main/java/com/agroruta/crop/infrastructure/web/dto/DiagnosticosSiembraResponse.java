package com.agroruta.crop.infrastructure.web.dto;

import com.agroruta.crop.domain.DiagnosticoPlaga;
import com.agroruta.crop.domain.DiagnosticosSiembra;
import java.time.LocalDateTime;
import java.util.List;

/** Respuesta de la API con la misma forma que DiagnosticosSiembra: así un cambio en el dominio no cambia el JSON. */
public record DiagnosticosSiembraResponse(
        boolean disponible, int restantesHoy, List<DiagnosticoPlagaResponse> diagnosticos) {

    public static DiagnosticosSiembraResponse de(DiagnosticosSiembra d) {
        return new DiagnosticosSiembraResponse(
                d.disponible(),
                d.restantesHoy(),
                d.diagnosticos() == null
                        ? null
                        : d.diagnosticos().stream()
                                .map(x -> x == null ? null : DiagnosticoPlagaResponse.de(x))
                                .toList());
    }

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
}

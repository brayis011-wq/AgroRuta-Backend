package com.agroruta.report.infrastructure.web.dto;

import com.agroruta.report.domain.CropDetail;
import com.agroruta.report.domain.CropReport;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Respuesta de la API con la misma forma que CropReport: así un cambio en el dominio no cambia el JSON. */
public record CropReportResponse(LocalDateTime generatedAt, List<CropDetailResponse> cropDetails) {

    public static CropReportResponse de(CropReport d) {
        return new CropReportResponse(
                d.generatedAt(),
                d.cropDetails() == null
                        ? null
                        : d.cropDetails().stream()
                                .map(x -> x == null ? null : CropDetailResponse.de(x))
                                .toList());
    }

    public record CropDetailResponse(
            Long siembraId,
            String variedad,
            String estado,
            LocalDate fechaSiembra,
            long diasDesdeSiembra,
            Double totalKgCosechado,
            int totalCosechas,
            String cultivo,
            String loteNombre,
            String fincaNombre,
            boolean eliminada,
            Long loteId,
            Double loteAreaHa,
            LocalDate fechaFin) {

        public static CropDetailResponse de(CropDetail d) {
            return new CropDetailResponse(
                    d.siembraId(),
                    d.variedad(),
                    d.estado(),
                    d.fechaSiembra(),
                    d.diasDesdeSiembra(),
                    d.totalKgCosechado(),
                    d.totalCosechas(),
                    d.cultivo(),
                    d.loteNombre(),
                    d.fincaNombre(),
                    d.eliminada(),
                    d.loteId(),
                    d.loteAreaHa(),
                    d.fechaFin());
        }
    }
}

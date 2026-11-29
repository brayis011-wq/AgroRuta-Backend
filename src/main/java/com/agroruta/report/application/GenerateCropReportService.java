package com.agroruta.report.application;

import com.agroruta.report.application.ports.in.GenerateCropReportUseCase;
import com.agroruta.report.application.ports.out.CropQueryPort;
import com.agroruta.report.domain.CropReport;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GenerateCropReportService implements GenerateCropReportUseCase {

    private final CropQueryPort cropQueryPort;
    private final Clock reloj;

    @Override
    public CropReport generate() {
        return new CropReport(LocalDateTime.now(reloj), cropQueryPort.getAllCropDetails());
    }

    @Override
    public CropReport generateFor(Long agricultorId) {
        if (agricultorId == null) {
            return new CropReport(LocalDateTime.now(reloj), List.of());
        }
        return new CropReport(LocalDateTime.now(reloj), cropQueryPort.getCropDetailsByAgricultor(agricultorId));
    }
}

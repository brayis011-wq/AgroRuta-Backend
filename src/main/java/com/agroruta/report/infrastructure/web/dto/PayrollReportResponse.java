package com.agroruta.report.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Respuesta de la API con la misma forma que PayrollReport: así un cambio en el dominio no cambia el JSON. */
public record PayrollReportResponse(
        LocalDateTime generatedAt,
        BigDecimal totalAccumulated,
        List<WorkerPayrollDetailResponse> workerDetails,
        List<MonthlyPaymentResponse> pagosPorMes,
        BigDecimal totalPendiente,
        int nominasPendientes) {

    public static PayrollReportResponse de(com.agroruta.report.domain.PayrollReport d) {
        return new PayrollReportResponse(
                d.generatedAt(),
                d.totalAccumulated(),
                d.workerDetails() == null
                        ? null
                        : d.workerDetails().stream()
                                .map(x -> x == null ? null : WorkerPayrollDetailResponse.de(x))
                                .toList(),
                d.pagosPorMes() == null
                        ? null
                        : d.pagosPorMes().stream()
                                .map(x -> x == null ? null : MonthlyPaymentResponse.de(x))
                                .toList(),
                d.totalPendiente(),
                d.nominasPendientes());
    }

    public record WorkerPayrollDetailResponse(
            Long workerId,
            String workerName,
            Integer totalPagos,
            BigDecimal totalPaid,
            LocalDate periodoInicio,
            LocalDate periodoFin,
            Integer totalJornales,
            String workerInitials) {

        public static WorkerPayrollDetailResponse de(com.agroruta.report.domain.WorkerPayrollDetail d) {
            return new WorkerPayrollDetailResponse(
                    d.workerId(),
                    d.workerName(),
                    d.totalPagos(),
                    d.totalPaid(),
                    d.periodoInicio(),
                    d.periodoFin(),
                    d.totalJornales(),
                    d.workerInitials());
        }
    }

    public record MonthlyPaymentResponse(String mes, BigDecimal total, int pagos) {

        public static MonthlyPaymentResponse de(com.agroruta.report.domain.MonthlyPayment d) {
            return new MonthlyPaymentResponse(d.mes(), d.total(), d.pagos());
        }
    }
}

package com.agroruta.worker.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(builderMethodName = "reconstituir")
public class Pago {

    private Long id;
    private Nomina nomina;
    private LocalDate fechaPago;
    private BigDecimal monto;
    private MetodoPago metodoPago;
    private String comprobante;
    private String observaciones;

    public Pago(
            Long id, Nomina nomina, LocalDate fechaPago, BigDecimal monto, MetodoPago metodoPago, String comprobante) {
        this.id = id;
        this.nomina = nomina;
        this.fechaPago = fechaPago;
        this.monto = monto;
        this.metodoPago = metodoPago;
        this.comprobante = comprobante;
    }

    public boolean montoEsCorrecto() {
        return this.monto.compareTo(this.nomina.getValorTotal()) == 0;
    }

    public void anotarObservaciones(String texto) {
        this.observaciones = texto;
    }
}

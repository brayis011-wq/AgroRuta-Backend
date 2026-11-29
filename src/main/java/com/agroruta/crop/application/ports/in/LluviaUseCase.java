package com.agroruta.crop.application.ports.in;

import com.agroruta.crop.domain.Lluvia;
import java.math.BigDecimal;
import java.time.LocalDate;

/** La lluvia que el agricultor anota en su finca, día por día. */
public interface LluviaUseCase {

    Lluvia.Resumen deFinca(Long fincaId, LocalDate desde, LocalDate hasta);

    Lluvia anotar(Long fincaId, LocalDate fecha, BigDecimal milimetros);

    void borrar(Long fincaId, LocalDate fecha);
}

package com.agroruta.report.application.ports.in;

import com.agroruta.report.domain.CuadernoCampo;
import com.agroruta.report.domain.GastosGenerales;
import com.agroruta.report.domain.Periodo;

/** Datos del campo para el cuaderno de campo y para la ganancia real. agricultorId null: todos (Administrador). */
public interface CampoUseCase {

    CuadernoCampo cuaderno(Long agricultorId, Long fincaId, Periodo periodo);

    GastosGenerales gastosGenerales(Long agricultorId, Periodo periodo);
}

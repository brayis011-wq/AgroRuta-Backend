package com.agroruta.crop.application.ports.in;

import com.agroruta.crop.domain.AlertaCultivo;
import com.agroruta.crop.domain.PresupuestoSiembra;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** El presupuesto de una temporada frente a lo que lleva gastado. */
public interface PresupuestoUseCase {

    Optional<PresupuestoSiembra.Comparacion> comparacion(Long siembraId);

    PresupuestoSiembra.Comparacion guardar(Long siembraId, BigDecimal manoObra, BigDecimal insumos, BigDecimal otros);

    void borrar(Long siembraId);

    /** Avisos de presupuesto que todavía no se le han mostrado al agricultor */
    List<AlertaCultivo> avisosNuevos(Long agricultorId, LocalDate hoy);
}

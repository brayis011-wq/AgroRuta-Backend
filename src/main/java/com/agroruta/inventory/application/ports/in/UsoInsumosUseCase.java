package com.agroruta.inventory.application.ports.in;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/** El producto que gastan las fumigaciones y actividades: sale de la bodega y vuelve si se borran. */
public interface UsoInsumosUseCase {

    /**
     * Registra (o corrige) el gasto de producto de una fumigación.
     *
     * @param unidad LITROS, ML, KG o GRAMOS
     * @return lo que costó a precio promedio de compra, si hay compras con precio
     */
    Optional<BigDecimal> registrarUso(
            Long fumigacionId, Long agricultorId, Long insumoId, double cantidad, String unidad, LocalDate fecha);

    void quitarUso(Long fumigacionId);

    Optional<BigDecimal> registrarUsoDeActividad(
            Long actividadId, Long agricultorId, Long insumoId, double cantidad, String unidad, LocalDate fecha);

    void quitarUsoDeActividad(Long actividadId);
}

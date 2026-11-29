package com.agroruta.inventory.infrastructure.adapter;

import com.agroruta.crop.application.ports.out.InventarioPort;
import com.agroruta.inventory.application.ports.in.UsoInsumosUseCase;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Le da al módulo de cultivos la bodega que pide para sus fumigaciones y actividades. */
@Component
public class InventarioPortAdapter implements InventarioPort {

    private final UsoInsumosUseCase usos;

    public InventarioPortAdapter(UsoInsumosUseCase usos) {
        this.usos = usos;
    }

    @Override
    public Optional<BigDecimal> registrarUso(
            Long fumigacionId, Long agricultorId, Long insumoId, double cantidad, String unidad, LocalDate fecha) {
        return usos.registrarUso(fumigacionId, agricultorId, insumoId, cantidad, unidad, fecha);
    }

    @Override
    public void quitarUso(Long fumigacionId) {
        usos.quitarUso(fumigacionId);
    }

    @Override
    public Optional<BigDecimal> registrarUsoDeActividad(
            Long actividadId, Long agricultorId, Long insumoId, double cantidad, String unidad, LocalDate fecha) {
        return usos.registrarUsoDeActividad(actividadId, agricultorId, insumoId, cantidad, unidad, fecha);
    }

    @Override
    public void quitarUsoDeActividad(Long actividadId) {
        usos.quitarUsoDeActividad(actividadId);
    }
}

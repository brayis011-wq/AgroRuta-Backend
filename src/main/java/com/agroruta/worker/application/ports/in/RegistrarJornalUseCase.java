package com.agroruta.worker.application.ports.in;

import com.agroruta.worker.domain.Jornal;
import com.agroruta.worker.domain.PlanillaSemanal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Anotar, corregir y quitar jornales. */
public interface RegistrarJornalUseCase {

    Jornal registrarJornal(
            Long trabajadorId,
            Long cultivoId,
            String nombreCultivo,
            LocalDate fecha,
            List<Long> actividadIds,
            String observaciones);

    /** @param kilos solo si el cargo del trabajador se paga por kilo (entonces es obligatorio) */
    Jornal registrarJornal(
            Long trabajadorId,
            Long cultivoId,
            String nombreCultivo,
            LocalDate fecha,
            List<Long> actividadIds,
            String observaciones,
            BigDecimal kilos);

    /** Varios jornales a la vez desde la planilla; no repite el mismo trabajador, día y cultivo. */
    List<Jornal> registrarVarios(
            Long agricultorId, Long cultivoId, List<Long> actividadIds, List<PlanillaSemanal.Entrada> entradas);

    /** Quita un jornal que no está en ninguna nómina. */
    void eliminarJornal(Long jornalId);

    Jornal agregarActividad(Long jornalId, Long actividadId);

    Jornal removerActividad(Long jornalId, Long actividadId);
}

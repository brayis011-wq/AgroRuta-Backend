package com.agroruta.admin.application.ports.out;

import com.agroruta.admin.domain.UsoAplicacion;
import java.time.LocalDate;
import java.util.List;

/** Consultas de uso de la aplicación (se leen de varias tablas, solo lectura). */
public interface UsoAplicacionPort {

    /** Personas distintas por semana (lunes a domingo) desde {@code desde}; las semanas sin nadie no salen */
    List<UsoAplicacion.Semana> personasPorSemana(LocalDate desde);

    /** Registros de cada módulo con fecha desde {@code desde} */
    List<UsoAplicacion.Registros> registrosPorModulo(LocalDate desde);

    /** Agricultores activos sin actividad desde {@code desde} (incluye los que nunca se anotaron) */
    List<UsoAplicacion.Inactivo> agricultoresSinActividad(LocalDate desde);
}

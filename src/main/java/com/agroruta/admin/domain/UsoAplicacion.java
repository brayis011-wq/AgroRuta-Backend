package com.agroruta.admin.domain;

import java.time.LocalDate;
import java.util.List;

/** Cómo se está usando la aplicación: personas activas por semana, registros por módulo y quién dejó de entrar. */
public record UsoAplicacion(
        List<Semana> semanas, List<Registros> registros, List<Inactivo> agricultoresInactivos, int diasInactividad) {

    /** Personas distintas que entraron en la semana que empieza el lunes {@code inicio} */
    public record Semana(LocalDate inicio, int personas) {}

    /** Registros de un módulo en los últimos 30 días (modulo: JORNALES, COSECHAS, VENTAS...) */
    public record Registros(String modulo, long cantidad) {}

    /** Agricultor activo que no ha entrado en los últimos días; ultimoUso null si nunca se anotó */
    public record Inactivo(Long id, String nombre, String email, LocalDate ultimoUso) {}
}

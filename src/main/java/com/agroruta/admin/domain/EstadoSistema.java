package com.agroruta.admin.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Cómo está el sistema ahora: copias, precios, servicios externos, IA y servidor.
 * Cada parte puede venir en null si no se pudo consultar (la pantalla lo muestra como "sin datos").
 */
public record EstadoSistema(
        Copias copias,
        Precios precios,
        Servicios servicios,
        Diagnostico diagnostico,
        Servidor servidor,
        int cuentasBloqueadas) {

    /** La copia más reciente y cuántas hay guardadas */
    public record Copias(int cantidad, String ultima, Instant ultimaEn, long ultimaBytes) {}

    /** Los precios de SIPSA: de qué semana son, cuándo se trajeron y si falló el último intento */
    public record Precios(
            boolean hayPrecios,
            LocalDate ultimaSemana,
            LocalDateTime actualizadoEn,
            boolean actualizando,
            LocalDateTime ultimoIntento,
            String ultimoError) {}

    /** Si el correo está configurado y si el clima responde */
    public record Servicios(boolean correo, boolean clima) {}

    /** El diagnóstico con IA: si está activo, los límites que rigen y cuántas fotos van hoy */
    public record Diagnostico(
            boolean disponible, int porPersona, int totalDia, int usadosHoy, boolean personalizados) {}

    /** La base de datos (última migración aplicada) y el servidor (desde cuándo corre y memoria) */
    public record Servidor(String versionBaseDatos, Instant arrancoEn, long memoriaUsadaMb, long memoriaMaximaMb) {}
}

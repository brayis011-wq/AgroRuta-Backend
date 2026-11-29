package com.agroruta.crop.domain;

/**
 * El diagnóstico con IA visto por el administrador.
 *
 * @param disponible     hay clave de la IA configurada en el servidor
 * @param limites        los límites que rigen ahora
 * @param usadosHoy      fotos analizadas hoy entre todos
 * @param personalizados los límites los cambió el administrador (si no, son los del servidor)
 */
public record EstadoDiagnostico(
        boolean disponible, LimitesDiagnostico limites, int usadosHoy, boolean personalizados) {}

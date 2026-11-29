package com.agroruta.crop.application.ports.in;

import com.agroruta.crop.domain.EstadoDiagnostico;

/** Para el administrador: ver el uso del diagnóstico con IA y cambiar sus límites sin tocar el servidor. */
public interface LimitesDiagnosticoUseCase {

    EstadoDiagnostico estadoDiagnostico();

    EstadoDiagnostico cambiarLimites(int porPersona, int totalDia);
}

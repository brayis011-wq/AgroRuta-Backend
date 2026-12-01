package com.agroruta.crop.application;

import static org.mockito.Mockito.mock;

import com.agroruta.crop.application.ports.out.AjustesDiagnosticoRepository;
import com.agroruta.crop.application.ports.out.DiagnosticoIaPort;
import com.agroruta.crop.application.ports.out.DiagnosticoPlagaRepository;
import com.agroruta.crop.application.ports.out.SiembraRepository;
import com.agroruta.shared.prueba.RelojDePrueba;

/** Arma el servicio de diagnóstico con los límites guardados (los del administrador mandan sobre los del servidor) */
public final class DiagnosticoPlagaServicePrueba {

    private DiagnosticoPlagaServicePrueba() {}

    public static DiagnosticoPlagaService con(
            DiagnosticoPlagaRepository repositorio, int porDia, int totalDia, AjustesDiagnosticoRepository ajustes) {
        DiagnosticoPlagaService s = new DiagnosticoPlagaService(
                repositorio,
                mock(DiagnosticoIaPort.class),
                mock(SiembraRepository.class),
                ajustes,
                porDia,
                totalDia,
                RelojDePrueba.colombia());
        return s;
    }
}

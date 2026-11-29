package com.agroruta.crop.domain;

import com.agroruta.shared.exception.DatoInvalidoException;

/** Cuántas fotos se pueden analizar con IA al día: por persona y entre todos (para no pasarse del cupo). */
public record LimitesDiagnostico(int porPersona, int totalDia) {

    public static final int MAXIMO = 5000;

    public LimitesDiagnostico {
        if (porPersona < 0 || totalDia < 0 || porPersona > MAXIMO || totalDia > MAXIMO) {
            throw new DatoInvalidoException("Los límites van de 0 a " + MAXIMO + " fotos al día.");
        }
        if (porPersona > totalDia) {
            throw new DatoInvalidoException("El límite por persona no puede pasar del total del día.");
        }
    }
}

package com.agroruta.worker.domain;

/** Un cultivo (siembra) visto desde el módulo de trabajadores: dónde está y si sigue activo. */
public record CultivoInfo(
        Long id,
        Long agricultorId,
        Long fincaId,
        String fincaNombre,
        Long loteId,
        String loteNombre,
        String tipoCultivo,
        String variedad,
        String estado) {

    public boolean finalizado() {
        return "FINALIZADO".equals(estado);
    }

    /** Nombre que se guarda en el jornal, p. ej. "Lote 2 · La Esperanza". */
    public String nombre() {
        return loteNombre + " · " + fincaNombre;
    }
}

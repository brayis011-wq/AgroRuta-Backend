package com.agroruta.worker.infrastructure.web.dto;

import com.agroruta.worker.domain.CultivoInfo;

/** Respuesta de la API con la misma forma que CultivoInfo: así un cambio en el dominio no cambia el JSON. */
public record CultivoInfoResponse(
        Long id,
        Long agricultorId,
        Long fincaId,
        String fincaNombre,
        Long loteId,
        String loteNombre,
        String tipoCultivo,
        String variedad,
        String estado) {

    public static CultivoInfoResponse de(CultivoInfo d) {
        return new CultivoInfoResponse(
                d.id(),
                d.agricultorId(),
                d.fincaId(),
                d.fincaNombre(),
                d.loteId(),
                d.loteNombre(),
                d.tipoCultivo(),
                d.variedad(),
                d.estado());
    }
}

package com.agroruta.admin.infrastructure.web.dto;

import com.agroruta.admin.domain.RegistroBitacora;
import java.time.LocalDateTime;

/** Respuesta de la API con la misma forma que RegistroBitacora: así un cambio en el dominio no cambia el JSON. */
public record RegistroBitacoraResponse(
        Long id, Long usuarioId, String usuarioNombre, String accion, String detalle, LocalDateTime creadoEn) {

    public static RegistroBitacoraResponse de(RegistroBitacora d) {
        return new RegistroBitacoraResponse(
                d.id(), d.usuarioId(), d.usuarioNombre(), d.accion(), d.detalle(), d.creadoEn());
    }
}

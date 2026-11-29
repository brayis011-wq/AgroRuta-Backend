package com.agroruta.admin.domain;

import java.time.LocalDateTime;

/** Una acción que quedó en la bitácora: quién la hizo, qué fue y cuándo. */
public record RegistroBitacora(
        Long id, Long usuarioId, String usuarioNombre, String accion, String detalle, LocalDateTime creadoEn) {

    public static final int MAX_DETALLE = 500;

    /** Una acción nueva, todavía sin id; el detalle largo se recorta */
    public static RegistroBitacora nueva(
            Long usuarioId, String usuarioNombre, String accion, String detalle, LocalDateTime cuando) {
        String d = detalle == null || detalle.isBlank() ? null : detalle.trim();
        if (d != null && d.length() > MAX_DETALLE) d = d.substring(0, MAX_DETALLE - 1) + "…";
        return new RegistroBitacora(null, usuarioId, usuarioNombre, accion, d, cuando);
    }
}

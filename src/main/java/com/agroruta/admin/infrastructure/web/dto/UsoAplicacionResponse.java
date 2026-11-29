package com.agroruta.admin.infrastructure.web.dto;

import java.time.LocalDate;
import java.util.List;

/** Respuesta de la API con la misma forma que UsoAplicacion: así un cambio en el dominio no cambia el JSON. */
public record UsoAplicacionResponse(
        List<SemanaResponse> semanas,
        List<RegistrosResponse> registros,
        List<InactivoResponse> agricultoresInactivos,
        int diasInactividad) {

    public static UsoAplicacionResponse de(com.agroruta.admin.domain.UsoAplicacion d) {
        return new UsoAplicacionResponse(
                d.semanas() == null
                        ? null
                        : d.semanas().stream()
                                .map(x -> x == null ? null : SemanaResponse.de(x))
                                .toList(),
                d.registros() == null
                        ? null
                        : d.registros().stream()
                                .map(x -> x == null ? null : RegistrosResponse.de(x))
                                .toList(),
                d.agricultoresInactivos() == null
                        ? null
                        : d.agricultoresInactivos().stream()
                                .map(x -> x == null ? null : InactivoResponse.de(x))
                                .toList(),
                d.diasInactividad());
    }

    public record SemanaResponse(LocalDate inicio, int personas) {

        public static SemanaResponse de(com.agroruta.admin.domain.UsoAplicacion.Semana d) {
            return new SemanaResponse(d.inicio(), d.personas());
        }
    }

    public record RegistrosResponse(String modulo, long cantidad) {

        public static RegistrosResponse de(com.agroruta.admin.domain.UsoAplicacion.Registros d) {
            return new RegistrosResponse(d.modulo(), d.cantidad());
        }
    }

    public record InactivoResponse(Long id, String nombre, String email, LocalDate ultimoUso) {

        public static InactivoResponse de(com.agroruta.admin.domain.UsoAplicacion.Inactivo d) {
            return new InactivoResponse(d.id(), d.nombre(), d.email(), d.ultimoUso());
        }
    }
}

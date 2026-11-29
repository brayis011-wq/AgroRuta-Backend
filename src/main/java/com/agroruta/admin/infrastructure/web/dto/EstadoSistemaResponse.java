package com.agroruta.admin.infrastructure.web.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Respuesta de la API con la misma forma que EstadoSistema: así un cambio en el dominio no cambia el JSON. */
public record EstadoSistemaResponse(
        CopiasResponse copias,
        PreciosResponse precios,
        ServiciosResponse servicios,
        DiagnosticoResponse diagnostico,
        ServidorResponse servidor,
        int cuentasBloqueadas) {

    public static EstadoSistemaResponse de(com.agroruta.admin.domain.EstadoSistema d) {
        return new EstadoSistemaResponse(
                d.copias() == null ? null : CopiasResponse.de(d.copias()),
                d.precios() == null ? null : PreciosResponse.de(d.precios()),
                d.servicios() == null ? null : ServiciosResponse.de(d.servicios()),
                d.diagnostico() == null ? null : DiagnosticoResponse.de(d.diagnostico()),
                d.servidor() == null ? null : ServidorResponse.de(d.servidor()),
                d.cuentasBloqueadas());
    }

    public record CopiasResponse(int cantidad, String ultima, Instant ultimaEn, long ultimaBytes) {

        public static CopiasResponse de(com.agroruta.admin.domain.EstadoSistema.Copias d) {
            return new CopiasResponse(d.cantidad(), d.ultima(), d.ultimaEn(), d.ultimaBytes());
        }
    }

    public record PreciosResponse(
            boolean hayPrecios,
            LocalDate ultimaSemana,
            LocalDateTime actualizadoEn,
            boolean actualizando,
            LocalDateTime ultimoIntento,
            String ultimoError) {

        public static PreciosResponse de(com.agroruta.admin.domain.EstadoSistema.Precios d) {
            return new PreciosResponse(
                    d.hayPrecios(),
                    d.ultimaSemana(),
                    d.actualizadoEn(),
                    d.actualizando(),
                    d.ultimoIntento(),
                    d.ultimoError());
        }
    }

    public record ServiciosResponse(boolean correo, boolean clima) {

        public static ServiciosResponse de(com.agroruta.admin.domain.EstadoSistema.Servicios d) {
            return new ServiciosResponse(d.correo(), d.clima());
        }
    }

    public record DiagnosticoResponse(
            boolean disponible, int porPersona, int totalDia, int usadosHoy, boolean personalizados) {

        public static DiagnosticoResponse de(com.agroruta.admin.domain.EstadoSistema.Diagnostico d) {
            return new DiagnosticoResponse(
                    d.disponible(), d.porPersona(), d.totalDia(), d.usadosHoy(), d.personalizados());
        }
    }

    public record ServidorResponse(
            String versionBaseDatos, Instant arrancoEn, long memoriaUsadaMb, long memoriaMaximaMb) {

        public static ServidorResponse de(com.agroruta.admin.domain.EstadoSistema.Servidor d) {
            return new ServidorResponse(d.versionBaseDatos(), d.arrancoEn(), d.memoriaUsadaMb(), d.memoriaMaximaMb());
        }
    }
}

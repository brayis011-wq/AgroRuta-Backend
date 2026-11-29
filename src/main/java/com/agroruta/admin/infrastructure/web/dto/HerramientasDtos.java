package com.agroruta.admin.infrastructure.web.dto;

import com.agroruta.crop.domain.EstadoDiagnostico;
import com.agroruta.user.domain.BloqueoLogin;
import com.agroruta.user.domain.SesionAbierta;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

/** Peticiones y respuestas de las herramientas del administrador. */
public final class HerramientasDtos {

    private HerramientasDtos() {}

    public record BloqueoResponse(String email, int fallos, Instant hasta) {
        public static BloqueoResponse de(BloqueoLogin b) {
            return new BloqueoResponse(b.email(), b.fallos(), b.hasta());
        }
    }

    public record SesionUsuarioResponse(Long id, String dispositivo, Instant iniciadaEn, Instant ultimoUso) {
        public static SesionUsuarioResponse de(SesionAbierta s) {
            return new SesionUsuarioResponse(s.id(), s.dispositivo(), s.iniciadaEn(), s.ultimoUso());
        }
    }

    /** Usuario al que se le mandó un enlace (para el aviso y la bitácora) */
    public record EnlaceEnviadoResponse(Long id, String nombre, String email) {}

    public record SesionesCerradasResponse(int cerradas) {}

    /** rol: Agricultor, Trabajador o Administrador; vacío = a todos */
    public record AnuncioRequest(
            @NotBlank @Size(max = 120) String titulo,
            @NotBlank @Size(max = 400) String mensaje,
            String rol) {}

    public record AnuncioResponse(int enviados, String rol) {}

    public record LimitesDiagnosticoRequest(
            @Min(0) @Max(5000) int porPersona,
            @Min(0) @Max(5000) int totalDia) {}

    public record DiagnosticoResponse(
            boolean disponible, int porPersona, int totalDia, int usadosHoy, boolean personalizados) {
        public static DiagnosticoResponse de(EstadoDiagnostico d) {
            return new DiagnosticoResponse(
                    d.disponible(),
                    d.limites().porPersona(),
                    d.limites().totalDia(),
                    d.usadosHoy(),
                    d.personalizados());
        }
    }
}

package com.agroruta.admin.infrastructure.web;

import com.agroruta.admin.application.ports.in.AnunciosUseCase;
import com.agroruta.admin.application.ports.in.BitacoraUseCase;
import com.agroruta.admin.application.ports.in.CuentasAdminUseCase;
import com.agroruta.admin.application.ports.in.MonitoreoUseCase;
import com.agroruta.admin.infrastructure.web.dto.EstadoSistemaResponse;
import com.agroruta.admin.infrastructure.web.dto.HerramientasDtos.AnuncioRequest;
import com.agroruta.admin.infrastructure.web.dto.HerramientasDtos.AnuncioResponse;
import com.agroruta.admin.infrastructure.web.dto.HerramientasDtos.BloqueoResponse;
import com.agroruta.admin.infrastructure.web.dto.HerramientasDtos.DiagnosticoResponse;
import com.agroruta.admin.infrastructure.web.dto.HerramientasDtos.EnlaceEnviadoResponse;
import com.agroruta.admin.infrastructure.web.dto.HerramientasDtos.LimitesDiagnosticoRequest;
import com.agroruta.admin.infrastructure.web.dto.HerramientasDtos.SesionUsuarioResponse;
import com.agroruta.admin.infrastructure.web.dto.HerramientasDtos.SesionesCerradasResponse;
import com.agroruta.admin.infrastructure.web.dto.RegistroBitacoraResponse;
import com.agroruta.admin.infrastructure.web.dto.UsoAplicacionResponse;
import com.agroruta.crop.application.ports.in.LimitesDiagnosticoUseCase;
import com.agroruta.shared.bitacora.EnBitacora;
import com.agroruta.shared.security.CurrentUser;
import com.agroruta.shared.util.EnumParser;
import com.agroruta.shared.util.Pagina;
import com.agroruta.user.domain.Rol;
import com.agroruta.user.domain.Usuario;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Herramientas que solo tiene el administrador: bitácora, cuentas, estado, uso, anuncios y límites de la IA. */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('Administrador')")
public class HerramientasAdminController {

    private final BitacoraUseCase bitacora;
    private final CuentasAdminUseCase cuentas;
    private final MonitoreoUseCase monitoreo;
    private final AnunciosUseCase anuncios;
    private final LimitesDiagnosticoUseCase diagnostico;

    public HerramientasAdminController(
            BitacoraUseCase bitacora,
            CuentasAdminUseCase cuentas,
            MonitoreoUseCase monitoreo,
            AnunciosUseCase anuncios,
            LimitesDiagnosticoUseCase diagnostico) {
        this.bitacora = bitacora;
        this.cuentas = cuentas;
        this.monitoreo = monitoreo;
        this.anuncios = anuncios;
        this.diagnostico = diagnostico;
    }

    // ── Bitácora ──

    @GetMapping("/log")
    public ResponseEntity<Pagina<RegistroBitacoraResponse>> bitacora(
            @RequestParam(required = false) String accion,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(bitacora.pagina(accion, Pagina.numero(page), Pagina.tamano(size))
                .map(RegistroBitacoraResponse::de));
    }

    @GetMapping("/log/actions")
    public ResponseEntity<List<String>> acciones() {
        return ResponseEntity.ok(bitacora.acciones());
    }

    // ── Cuentas ──

    @GetMapping("/locked")
    public ResponseEntity<List<BloqueoResponse>> bloqueadas() {
        return ResponseEntity.ok(
                cuentas.cuentasBloqueadas().stream().map(BloqueoResponse::de).toList());
    }

    @DeleteMapping("/locked")
    @EnBitacora(accion = "CUENTA_DESBLOQUEADA", detalle = "'Desbloqueó el inicio de sesión de ' + #email")
    public ResponseEntity<Void> desbloquear(@RequestParam String email) {
        cuentas.desbloquear(email);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users/{id}/sessions")
    public ResponseEntity<List<SesionUsuarioResponse>> sesiones(@PathVariable Long id) {
        return ResponseEntity.ok(
                cuentas.sesionesDe(id).stream().map(SesionUsuarioResponse::de).toList());
    }

    @DeleteMapping("/users/{id}/sessions")
    @EnBitacora(
            accion = "SESIONES_CERRADAS",
            detalle = "'Cerró ' + #resultado.cerradas() + ' sesiones de la cuenta #' + #id")
    public ResponseEntity<SesionesCerradasResponse> cerrarSesiones(@PathVariable Long id, Authentication auth) {
        return ResponseEntity.ok(new SesionesCerradasResponse(cuentas.cerrarSesiones(CurrentUser.id(auth), id)));
    }

    @PostMapping("/users/{id}/password-reset")
    @EnBitacora(
            accion = "ENLACE_CONTRASENA",
            detalle =
                    "'Mandó el enlace de contraseña nueva a ' + #resultado.nombre() + ' (' + #resultado.email() + ')'")
    public ResponseEntity<EnlaceEnviadoResponse> enviarRestablecimiento(@PathVariable Long id) {
        return ResponseEntity.ok(enviado(cuentas.enviarRestablecimiento(id)));
    }

    @PostMapping("/users/{id}/verification")
    @EnBitacora(
            accion = "ENLACE_VERIFICACION",
            detalle =
                    "'Reenvió el enlace para confirmar el correo a ' + #resultado.nombre() + ' (' + #resultado.email() + ')'")
    public ResponseEntity<EnlaceEnviadoResponse> reenviarVerificacion(@PathVariable Long id) {
        return ResponseEntity.ok(enviado(cuentas.reenviarVerificacion(id)));
    }

    // ── Estado y uso ──

    @GetMapping("/system")
    public ResponseEntity<EstadoSistemaResponse> estado() {
        return ResponseEntity.ok(EstadoSistemaResponse.de(monitoreo.estado()));
    }

    @GetMapping("/usage")
    public ResponseEntity<UsoAplicacionResponse> uso() {
        return ResponseEntity.ok(UsoAplicacionResponse.de(monitoreo.uso()));
    }

    // ── Anuncios ──

    @PostMapping("/announcements")
    @EnBitacora(
            accion = "ANUNCIO",
            detalle = "'Anuncio \"' + #request.titulo() + '\" a ' + #resultado.enviados() + ' personas'"
                    + " + (#resultado.rol() == null ? '' : ' (' + #resultado.rol() + ')')")
    public ResponseEntity<AnuncioResponse> anunciar(@Valid @RequestBody AnuncioRequest request) {
        Rol rol = request.rol() == null || request.rol().isBlank()
                ? null
                : EnumParser.parse(Rol.class, request.rol(), "rol");
        int enviados = anuncios.anunciar(request.titulo(), request.mensaje(), rol);
        return ResponseEntity.ok(new AnuncioResponse(enviados, rol == null ? null : rol.name()));
    }

    // ── Diagnóstico con IA ──

    @GetMapping("/diagnosis-limits")
    public ResponseEntity<DiagnosticoResponse> limites() {
        return ResponseEntity.ok(DiagnosticoResponse.de(diagnostico.estadoDiagnostico()));
    }

    @PutMapping("/diagnosis-limits")
    @EnBitacora(
            accion = "LIMITES_IA",
            detalle = "'Límites del diagnóstico con IA: ' + #request.porPersona() + ' por persona y '"
                    + " + #request.totalDia() + ' en total al día'")
    public ResponseEntity<DiagnosticoResponse> cambiarLimites(@Valid @RequestBody LimitesDiagnosticoRequest request) {
        return ResponseEntity.ok(
                DiagnosticoResponse.de(diagnostico.cambiarLimites(request.porPersona(), request.totalDia())));
    }

    private static EnlaceEnviadoResponse enviado(Usuario u) {
        return new EnlaceEnviadoResponse(u.getId(), u.getNombre(), u.getEmail());
    }
}

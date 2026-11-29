package com.agroruta.notification.application;

import com.agroruta.notification.application.ports.in.RecuperarContrasenaUseCase;
import com.agroruta.notification.application.ports.out.CuentasPort;
import com.agroruta.notification.application.ports.out.RestablecimientoRepository;
import com.agroruta.notification.domain.RestablecimientoContrasena;
import com.agroruta.shared.evento.ContrasenaCambiada;
import com.agroruta.shared.exception.BusinessException;
import com.agroruta.shared.exception.ErrorCode;
import com.agroruta.shared.exception.FalloInternoException;
import com.agroruta.shared.util.ZonaHoraria;
import com.agroruta.user.domain.Usuario;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;
import java.util.HexFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecuperarContrasenaService implements RecuperarContrasenaUseCase {

    private static final Logger log = LoggerFactory.getLogger(RecuperarContrasenaService.class);

    static final Duration VIGENCIA = Duration.ofMinutes(30);
    /** Máximo de enlaces por cuenta en una hora */
    static final int MAX_POR_HORA = 3;

    static final ZoneId ZONA = ZonaHoraria.COLOMBIA;

    private final CuentasPort cuentas;
    private final RestablecimientoRepository restablecimientos;
    private final PasswordEncoder passwordEncoder;
    private final MensajesCorreo mensajes;
    private final EnvioCorreo envio;
    private final ApplicationEventPublisher eventos;
    private final Clock reloj;
    private final SecureRandom azar = new SecureRandom();

    public RecuperarContrasenaService(
            CuentasPort cuentas,
            RestablecimientoRepository restablecimientos,
            PasswordEncoder passwordEncoder,
            MensajesCorreo mensajes,
            EnvioCorreo envio,
            ApplicationEventPublisher eventos,
            Clock reloj) {
        this.cuentas = cuentas;
        this.restablecimientos = restablecimientos;
        this.passwordEncoder = passwordEncoder;
        this.mensajes = mensajes;
        this.envio = envio;
        this.eventos = eventos;
        this.reloj = reloj;
    }

    @Override
    @Transactional
    public void solicitar(String email) {
        Usuario usuario = cuentas.porEmail(email).filter(Usuario::isActivo).orElse(null);
        if (usuario == null) {
            log.info("Recuperación pedida para un correo sin cuenta activa");
            return;
        }
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (restablecimientos.contarDesde(usuario.getId(), ahora.minusHours(1)) >= MAX_POR_HORA) {
            log.warn(
                    "Recuperación: límite de {} enlaces por hora alcanzado para el usuario {}",
                    MAX_POR_HORA,
                    usuario.getId());
            return;
        }
        restablecimientos.anularPendientes(usuario.getId(), ahora);
        String token = nuevoToken();
        restablecimientos.guardar(
                new RestablecimientoContrasena(null, usuario.getId(), hash(token), ahora, ahora.plus(VIGENCIA), null));
        envio.enSegundoPlano(
                mensajes.recuperarContrasena(usuario.getNombre(), usuario.getEmail(), token, VIGENCIA.toMinutes()));
    }

    @Override
    @Transactional
    public void restablecer(String token, String nuevaPassword) {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        RestablecimientoContrasena r = token == null || token.isBlank()
                ? null
                : restablecimientos.buscarPorTokenHash(hash(token.trim())).orElse(null);
        if (r == null || !r.sirve(ahora)) {
            throw new BusinessException(
                    ErrorCode.INVALID_OPERATION, "El enlace no es válido o ya venció. Pide uno nuevo.");
        }
        Usuario usuario = cuentas.porId(r.getUsuarioId())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.INVALID_OPERATION, "El enlace no es válido o ya venció. Pide uno nuevo."));

        usuario.cambiarContrasena(passwordEncoder.encode(nuevaPassword));
        usuario.confirmarCorreo(); // abrir el enlace del correo también demuestra que es suyo
        cuentas.guardar(usuario);
        r.usar(ahora);
        restablecimientos.guardar(r);
        restablecimientos.anularPendientes(usuario.getId(), ahora);
        cuentas.limpiarIntentosDeLogin(usuario.getEmail());
        eventos.publishEvent(new ContrasenaCambiada(usuario.getId()));
    }

    private String nuevoToken() {
        byte[] b = new byte[32];
        azar.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    static String hash(String token) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(d);
        } catch (NoSuchAlgorithmException e) {
            throw new FalloInternoException(e);
        }
    }
}

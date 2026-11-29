package com.agroruta.admin.application;

import com.agroruta.admin.application.ports.in.CuentasAdminUseCase;
import com.agroruta.admin.application.ports.out.CuentasAdminPort;
import com.agroruta.notification.application.ports.in.RecuperarContrasenaUseCase;
import com.agroruta.notification.application.ports.in.VerificacionCorreoUseCase;
import com.agroruta.shared.exception.BusinessException;
import com.agroruta.shared.exception.ErrorCode;
import com.agroruta.shared.exception.ResourceNotFoundException;
import com.agroruta.user.application.ports.in.IntentosLoginUseCase;
import com.agroruta.user.application.ports.in.SesionesAbiertasUseCase;
import com.agroruta.user.domain.BloqueoLogin;
import com.agroruta.user.domain.SesionAbierta;
import com.agroruta.user.domain.Usuario;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class CuentasAdminService implements CuentasAdminUseCase {

    private final CuentasAdminPort cuentas;
    private final IntentosLoginUseCase intentos;
    private final SesionesAbiertasUseCase sesiones;
    private final RecuperarContrasenaUseCase recuperar;
    private final VerificacionCorreoUseCase verificacion;

    public CuentasAdminService(
            CuentasAdminPort cuentas,
            IntentosLoginUseCase intentos,
            SesionesAbiertasUseCase sesiones,
            RecuperarContrasenaUseCase recuperar,
            VerificacionCorreoUseCase verificacion) {
        this.cuentas = cuentas;
        this.intentos = intentos;
        this.sesiones = sesiones;
        this.recuperar = recuperar;
        this.verificacion = verificacion;
    }

    @Override
    public List<BloqueoLogin> cuentasBloqueadas() {
        return intentos.bloqueados();
    }

    @Override
    public void desbloquear(String email) {
        if (email == null || email.isBlank())
            throw new BusinessException(ErrorCode.INVALID_OPERATION, "Falta el correo.");
        intentos.limpiar(email);
    }

    @Override
    public List<SesionAbierta> sesionesDe(Long usuarioId) {
        cuenta(usuarioId);
        return sesiones.deUsuario(usuarioId);
    }

    @Override
    public int cerrarSesiones(Long administradorId, Long usuarioId) {
        if (Objects.equals(administradorId, usuarioId)) {
            throw new BusinessException(
                    ErrorCode.INVALID_OPERATION, "Tus propias sesiones se cierran en Configuración › Seguridad.");
        }
        cuenta(usuarioId);
        return sesiones.cerrarTodas(usuarioId);
    }

    @Override
    public Usuario enviarRestablecimiento(Long usuarioId) {
        Usuario u = cuenta(usuarioId);
        if (!u.isActivo()) {
            throw new BusinessException(
                    ErrorCode.INVALID_OPERATION, "La cuenta está desactivada: actívala antes de mandarle el enlace.");
        }
        recuperar.solicitar(u.getEmail());
        return u;
    }

    @Override
    public Usuario reenviarVerificacion(Long usuarioId) {
        Usuario u = cuenta(usuarioId);
        if (u.isEmailVerificado()) {
            throw new BusinessException(ErrorCode.INVALID_OPERATION, "Esta cuenta ya confirmó su correo.");
        }
        verificacion.reenviar(u.getEmail());
        return u;
    }

    private Usuario cuenta(Long usuarioId) {
        return cuentas.porId(usuarioId).orElseThrow(() -> new ResourceNotFoundException("Usuario", usuarioId));
    }
}

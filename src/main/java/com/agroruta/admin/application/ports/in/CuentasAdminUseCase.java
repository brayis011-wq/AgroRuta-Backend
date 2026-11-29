package com.agroruta.admin.application.ports.in;

import com.agroruta.user.domain.BloqueoLogin;
import com.agroruta.user.domain.SesionAbierta;
import com.agroruta.user.domain.Usuario;
import java.util.List;

/** Ayudas del administrador con las cuentas: bloqueos, sesiones y enlaces por correo. */
public interface CuentasAdminUseCase {

    /** Correos bloqueados ahora por demasiados intentos fallidos */
    List<BloqueoLogin> cuentasBloqueadas();

    void desbloquear(String email);

    List<SesionAbierta> sesionesDe(Long usuarioId);

    /** Cierra todas las sesiones del usuario (no las propias: esas se cierran en Configuración) */
    int cerrarSesiones(Long administradorId, Long usuarioId);

    /** Le manda al usuario el enlace para elegir una contraseña nueva */
    Usuario enviarRestablecimiento(Long usuarioId);

    /** Le vuelve a mandar el enlace para confirmar su correo (solo si aún no lo confirmó) */
    Usuario reenviarVerificacion(Long usuarioId);
}

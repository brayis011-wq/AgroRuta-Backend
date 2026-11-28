package com.agroruta.notification.infrastructure.adapter;

import com.agroruta.notification.application.ports.in.VerificacionCorreoUseCase;
import com.agroruta.user.application.ports.out.VerificacionCorreoPort;
import com.agroruta.user.domain.Usuario;
import org.springframework.stereotype.Component;

/** Le da al módulo de usuarios la verificación de correo que pide, con el caso de uso de los correos. */
@Component
public class VerificacionCorreoAdapter implements VerificacionCorreoPort {

    private final VerificacionCorreoUseCase verificacion;

    public VerificacionCorreoAdapter(VerificacionCorreoUseCase verificacion) {
        this.verificacion = verificacion;
    }

    @Override
    public boolean activa() {
        return verificacion.activa();
    }

    @Override
    public void enviarEnlace(Usuario usuario) {
        verificacion.enviarEnlace(usuario);
    }

    @Override
    public Usuario confirmar(String token) {
        return verificacion.confirmar(token);
    }

    @Override
    public void reenviar(String email) {
        verificacion.reenviar(email);
    }
}

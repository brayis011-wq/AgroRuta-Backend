package com.agroruta.notification.application.ports.out;

import com.agroruta.user.domain.Usuario;
import java.util.Optional;

/** Los cambios de cuenta que hacen los correos: nueva contraseña y correo confirmado. */
public interface CuentasPort {

    Optional<Usuario> porEmail(String email);

    Optional<Usuario> porId(Long id);

    Usuario guardar(Usuario usuario);

    /** Tras cambiar la contraseña, los intentos fallidos de inicio de sesión vuelven a cero */
    void limpiarIntentosDeLogin(String email);
}

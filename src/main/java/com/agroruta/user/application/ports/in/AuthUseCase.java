package com.agroruta.user.application.ports.in;

import com.agroruta.user.domain.Usuario;
import java.util.Optional;

/** Registro, inicio de sesión y verificación del correo. */
public interface AuthUseCase {

    SesionIniciada registrar(DatosRegistro request);

    SesionIniciada login(DatosLogin request);

    SesionIniciada login(DatosLogin request, String dispositivo);

    /** Token para no pedir el segundo factor en este dispositivo, si la persona lo pidió */
    Optional<String> recordarDispositivo(Long usuarioId);

    SesionIniciada verificarCorreo(String token);

    void reenviarVerificacion(String email);

    SesionIniciada respuestaDeSesion(Usuario usuario);
}

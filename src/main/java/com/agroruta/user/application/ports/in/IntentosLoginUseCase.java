package com.agroruta.user.application.ports.in;

import com.agroruta.user.domain.BloqueoLogin;
import java.util.List;

/** Intentos fallidos de inicio de sesión por correo: al pasar el límite, la cuenta se bloquea un rato. */
public interface IntentosLoginUseCase {

    /** Lanza 429 si el correo está bloqueado por demasiados intentos. */
    void exigirNoBloqueado(String email);

    /** Suma un fallo; al llegar al máximo, bloquea el correo. Devuelve true si este fallo lo bloqueó. */
    boolean registrarFallo(String email);

    /** Inicio de sesión correcto o contraseña nueva: se olvidan los fallos. */
    void limpiar(String email);

    /** Los correos bloqueados ahora mismo */
    List<BloqueoLogin> bloqueados();
}

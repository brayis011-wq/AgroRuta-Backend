package com.agroruta.portal.application.ports.out;

import com.agroruta.user.domain.Usuario;
import com.agroruta.worker.domain.Trabajador;
import java.util.List;
import java.util.Optional;

/** La ficha de trabajador que corresponde a cada cuenta del portal, y la cuenta misma. */
public interface FichasPortalPort {

    Optional<Trabajador> fichaDeCuenta(Long usuarioId);

    /** Fichas con esa cédula (ya sin puntos ni espacios) en cualquier finca */
    List<Trabajador> fichasConCedula(String cedulaNormalizada);

    Trabajador guardarFicha(Trabajador trabajador);

    Optional<Usuario> cuenta(Long usuarioId);
}

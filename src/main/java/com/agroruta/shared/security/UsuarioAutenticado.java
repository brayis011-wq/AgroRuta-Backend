package com.agroruta.shared.security;

/**
 * Lo que el resto de la aplicación necesita saber de quien inició sesión. Lo implementa el principal que
 * arma el módulo de usuarios; así lo común (shared) no depende de ese módulo.
 */
public interface UsuarioAutenticado {

    Long getId();

    String getNombre();
}

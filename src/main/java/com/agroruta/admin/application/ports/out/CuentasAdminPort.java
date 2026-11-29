package com.agroruta.admin.application.ports.out;

import com.agroruta.user.domain.Rol;
import com.agroruta.user.domain.Usuario;
import java.util.List;
import java.util.Optional;

/** Las cuentas que maneja el Administrador: verlas, activarlas o desactivarlas y cambiarles el rol. */
public interface CuentasAdminPort {

    List<Usuario> todas();

    Optional<Usuario> porId(Long id);

    Usuario guardar(Usuario usuario);

    long activasConRol(Rol rol);

    /** La cuenta está vinculada a la ficha de un trabajador de alguna finca */
    boolean tieneFichaDeTrabajador(Long usuarioId);
}

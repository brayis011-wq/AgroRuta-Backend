package com.agroruta.admin.application.ports.in;

import com.agroruta.user.domain.Rol;

/** Un aviso del administrador en la bandeja de todos (o de un solo rol), p. ej. un mantenimiento. */
public interface AnunciosUseCase {

    /**
     * @param paraRol null = todas las cuentas activas
     * @return a cuántas personas les llegó
     */
    int anunciar(String titulo, String mensaje, Rol paraRol);
}

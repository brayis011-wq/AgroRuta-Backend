package com.agroruta.portal.application.ports.in;

/** Unir una cuenta de trabajador con su ficha en una finca, por la cédula. */
public interface VinculoTrabajadorUseCase {

    /** Lanza error si la cédula ya tiene una cuenta vinculada o una solicitud en curso */
    void validarCedulaDisponible(String cedula);

    /** Deja la solicitud pendiente para que el empleador la apruebe */
    void solicitarAcceso(Long usuarioId, String nombre, String email, String cedula);
}

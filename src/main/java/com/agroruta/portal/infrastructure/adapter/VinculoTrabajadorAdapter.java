package com.agroruta.portal.infrastructure.adapter;

import com.agroruta.portal.application.ports.in.VinculoTrabajadorUseCase;
import com.agroruta.user.application.ports.out.VinculoTrabajadorPort;
import org.springframework.stereotype.Component;

/** Le da al registro de cuentas (módulo de usuarios) el vínculo con la ficha de trabajador. */
@Component
public class VinculoTrabajadorAdapter implements VinculoTrabajadorPort {

    private final VinculoTrabajadorUseCase vinculo;

    public VinculoTrabajadorAdapter(VinculoTrabajadorUseCase vinculo) {
        this.vinculo = vinculo;
    }

    @Override
    public void validarCedulaDisponible(String cedula) {
        vinculo.validarCedulaDisponible(cedula);
    }

    @Override
    public void solicitarAcceso(Long usuarioId, String nombre, String email, String cedula) {
        vinculo.solicitarAcceso(usuarioId, nombre, email, cedula);
    }
}

package com.agroruta.portal.infrastructure.adapter;

import com.agroruta.portal.application.ports.out.FichasPortalPort;
import com.agroruta.user.application.ports.out.UsuarioRepository;
import com.agroruta.user.domain.Usuario;
import com.agroruta.worker.application.ports.out.TrabajadorRepository;
import com.agroruta.worker.domain.Trabajador;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class FichasPortalAdapter implements FichasPortalPort {

    private final TrabajadorRepository trabajadores;
    private final UsuarioRepository usuarios;

    public FichasPortalAdapter(TrabajadorRepository trabajadores, UsuarioRepository usuarios) {
        this.trabajadores = trabajadores;
        this.usuarios = usuarios;
    }

    @Override
    public Optional<Trabajador> fichaDeCuenta(Long usuarioId) {
        return trabajadores.buscarPorUsuarioId(usuarioId);
    }

    @Override
    public List<Trabajador> fichasConCedula(String cedulaNormalizada) {
        return trabajadores.buscarPorCedulaNormalizada(cedulaNormalizada);
    }

    @Override
    public Trabajador guardarFicha(Trabajador trabajador) {
        return trabajadores.guardar(trabajador);
    }

    @Override
    public Optional<Usuario> cuenta(Long usuarioId) {
        return usuarios.findById(usuarioId);
    }
}

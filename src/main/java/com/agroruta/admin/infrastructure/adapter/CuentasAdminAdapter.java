package com.agroruta.admin.infrastructure.adapter;

import com.agroruta.admin.application.ports.out.CuentasAdminPort;
import com.agroruta.user.application.ports.out.UsuarioRepository;
import com.agroruta.user.domain.Rol;
import com.agroruta.user.domain.Usuario;
import com.agroruta.worker.application.ports.out.TrabajadorRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class CuentasAdminAdapter implements CuentasAdminPort {

    private final UsuarioRepository usuarios;
    private final TrabajadorRepository trabajadores;

    public CuentasAdminAdapter(UsuarioRepository usuarios, TrabajadorRepository trabajadores) {
        this.usuarios = usuarios;
        this.trabajadores = trabajadores;
    }

    @Override
    public List<Usuario> todas() {
        return usuarios.findAll();
    }

    @Override
    public Optional<Usuario> porId(Long id) {
        return usuarios.findById(id);
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        return usuarios.save(usuario);
    }

    @Override
    public long activasConRol(Rol rol) {
        return usuarios.countActivosPorRol(rol);
    }

    @Override
    public boolean tieneFichaDeTrabajador(Long usuarioId) {
        return trabajadores.buscarPorUsuarioId(usuarioId).isPresent();
    }
}

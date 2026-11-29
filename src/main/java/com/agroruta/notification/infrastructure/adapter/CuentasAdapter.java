package com.agroruta.notification.infrastructure.adapter;

import com.agroruta.notification.application.ports.out.CuentasPort;
import com.agroruta.user.application.ports.in.IntentosLoginUseCase;
import com.agroruta.user.application.ports.out.UsuarioRepository;
import com.agroruta.user.domain.Usuario;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class CuentasAdapter implements CuentasPort {

    private final UsuarioRepository usuarios;
    private final IntentosLoginUseCase intentos;

    public CuentasAdapter(UsuarioRepository usuarios, IntentosLoginUseCase intentos) {
        this.usuarios = usuarios;
        this.intentos = intentos;
    }

    @Override
    public Optional<Usuario> porEmail(String email) {
        return usuarios.findByEmail(email);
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
    public void limpiarIntentosDeLogin(String email) {
        intentos.limpiar(email);
    }
}

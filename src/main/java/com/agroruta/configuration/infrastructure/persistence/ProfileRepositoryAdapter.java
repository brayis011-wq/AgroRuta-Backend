package com.agroruta.configuration.infrastructure.persistence;

import com.agroruta.configuration.application.ports.out.ProfileRepository;
import com.agroruta.configuration.domain.Perfil;
import com.agroruta.shared.exception.ResourceNotFoundException;
import com.agroruta.user.application.ports.out.UsuarioRepository;
import com.agroruta.user.domain.Usuario;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/**
 * El perfil es la cuenta vista desde Configuración. Los datos de la cuenta se leen y guardan por el
 * puerto del módulo de usuarios; la foto vive en su propia tabla, que es de este módulo.
 */
@Repository
public class ProfileRepositoryAdapter implements ProfileRepository {

    private final UsuarioRepository usuarios;
    private final JpaFotoPerfilRepository jpaFotoPerfilRepository;

    public ProfileRepositoryAdapter(UsuarioRepository usuarios, JpaFotoPerfilRepository jpaFotoPerfilRepository) {
        this.usuarios = usuarios;
        this.jpaFotoPerfilRepository = jpaFotoPerfilRepository;
    }

    @Override
    public Optional<Perfil> buscarPorEmail(String email) {
        return usuarios.findByEmail(email).map(this::toDomain);
    }

    @Override
    public Optional<Perfil> buscarPorId(Long id) {
        return usuarios.findById(id).map(this::toDomain);
    }

    @Override
    public Perfil guardar(Perfil perfil) {
        Usuario usuario = cuenta(perfil.getId());
        usuario.actualizarPerfil(perfil.getNombre(), perfil.getTelefono());
        Usuario guardado = usuarios.save(usuario);
        guardarFoto(guardado.getId(), perfil.getFotoPerfil());
        return toDomain(guardado, perfil.getFotoPerfil());
    }

    @Override
    public void cambiarPassword(Long id, String nuevaPasswordEncriptada) {
        Usuario usuario = cuenta(id);
        usuario.cambiarContrasena(nuevaPasswordEncriptada);
        usuarios.save(usuario);
    }

    @Override
    public String obtenerPasswordHash(Long id) {
        return cuenta(id).getPassword();
    }

    private Usuario cuenta(Long id) {
        return usuarios.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));
    }

    /** La foto vive en su propia tabla: sin foto (null o vacía) no queda fila */
    private void guardarFoto(Long usuarioId, String foto) {
        if (foto == null || foto.isBlank()) {
            if (jpaFotoPerfilRepository.existsById(usuarioId)) jpaFotoPerfilRepository.deleteById(usuarioId);
            return;
        }
        jpaFotoPerfilRepository.save(new FotoPerfilEntity(usuarioId, foto));
    }

    private Perfil toDomain(Usuario usuario) {
        String foto = jpaFotoPerfilRepository
                .findById(usuario.getId())
                .map(FotoPerfilEntity::getFoto)
                .orElse(null);
        return toDomain(usuario, foto);
    }

    private Perfil toDomain(Usuario usuario, String foto) {
        return new Perfil(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getEmail(),
                usuario.getTelefono(),
                foto,
                usuario.getRol());
    }
}

package com.agroruta.user.infrastructure.persistence;

import com.agroruta.user.application.ports.out.UsuarioRepository;
import com.agroruta.user.domain.Rol;
import com.agroruta.user.domain.Usuario;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

// ¡ESTA ANOTACIÓN ES LA CLAVE!
// Le dice a Spring "Aquí está la implementación del repositorio que el UserService estaba pidiendo".
@Repository
public class UsuarioRepositoryImpl implements UsuarioRepository {

    private final JpaUsuarioRepository jpaRepository;

    public UsuarioRepositoryImpl(JpaUsuarioRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Usuario save(Usuario usuario) {
        // 1. Convertimos el objeto de Dominio a objeto de Base de Datos (Entidad)
        UsuarioEntity entity = toEntity(usuario);
        // 2. Guardamos en la base de datos
        UsuarioEntity savedEntity = jpaRepository.save(entity);
        // 3. Devolvemos el objeto convertido de vuelta a Dominio
        return toDomain(savedEntity);
    }

    @Override
    public Optional<Usuario> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Usuario> findByEmail(String email) {
        if (email == null) return Optional.empty();
        String limpio = email.trim();
        // Primero exacto; si no, sin distinguir mayúsculas (la base de producción sí las distingue)
        return jpaRepository
                .findByEmail(limpio)
                .or(() -> jpaRepository.findFirstByEmailIgnoreCaseOrderByIdAsc(limpio))
                .map(this::toDomain);
    }

    @Override
    public List<Usuario> findAllActivos() {
        return jpaRepository.findByActivoTrue().stream().map(this::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<Usuario> findAll() {
        return jpaRepository.findAllByOrderByIdAsc().stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public long countActivosPorRol(Rol rol) {
        return jpaRepository.countByRolAndActivoTrue(rol);
    }

    // --- MÉTODOS AUXILIARES PARA MAPEAR (Convertir) ---
    // Pasan los datos de la clase del Dominio a la clase de la Base de Datos y viceversa

    private UsuarioEntity toEntity(Usuario domain) {
        UsuarioEntity entity = new UsuarioEntity(
                domain.getId(),
                domain.getNombre(),
                domain.getEmail(),
                domain.getPassword(),
                domain.getRol(),
                domain.isActivo(),
                domain.getFechaCreacion(),
                domain.getTelefono());
        entity.setEmailVerificado(domain.isEmailVerificado());
        return entity;
    }

    private Usuario toDomain(UsuarioEntity entity) {
        return Usuario.reconstituir()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .email(entity.getEmail())
                .password(entity.getPassword())
                .rol(entity.getRol())
                .telefono(entity.getTelefono())
                .activo(entity.isActivo())
                .fechaCreacion(entity.getFechaCreacion())
                .emailVerificado(entity.isEmailVerificado())
                .build();
    }
}

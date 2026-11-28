package com.agroruta.user.infrastructure.security;

import com.agroruta.shared.security.UsuarioAutenticado;
import com.agroruta.user.domain.Usuario;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

// Este es el "Traductor": Convierte tu clase Usuario (Dominio)
// a algo que Spring Security (Infraestructura) entienda.
public class CustomUserDetails implements UserDetails, UsuarioAutenticado {

    private final Usuario usuario;

    public CustomUserDetails(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Mapeamos el Rol de tu dominio al formato de Spring "ROLE_NOMBRE"
        return List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));
    }

    @Override
    public String getPassword() {
        return usuario.getPassword();
    }

    @Override
    public String getUsername() {
        return usuario.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public Long getId() {
        return usuario.getId();
    }

    /** Nombre para mostrar (p. ej. en el encabezado de los reportes) */
    @Override
    public String getNombre() {
        return usuario.getNombre();
    }

    @Override
    public boolean isEnabled() {
        // Usamos el atributo 'activo' que creamos en tu dominio para el borrado lógico
        return usuario.isActivo();
    }
}

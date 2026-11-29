package com.agroruta.user.domain;

import static org.junit.jupiter.api.Assertions.*;

import com.agroruta.shared.exception.DatoInvalidoException;
import org.junit.jupiter.api.Test;

class UsuarioTest {

    @Test
    void deberiaCrearUsuarioConValoresCorrectos() {
        Usuario usuario = new Usuario(1L, "Juan", "juan@mail.com", "pass123", Rol.Agricultor);

        assertEquals(1L, usuario.getId());
        assertEquals("Juan", usuario.getNombre());
        assertEquals("juan@mail.com", usuario.getEmail());
        assertEquals("pass123", usuario.getPassword());
        assertEquals(Rol.Agricultor, usuario.getRol());
    }

    @Test
    void deberiaEstarActivoAlCrearse() {
        Usuario usuario = new Usuario(1L, "Juan", "juan@mail.com", "pass123", Rol.Agricultor);

        assertTrue(usuario.isActivo());
    }

    @Test
    void deberiaGuardarLaFechaDeCreacionQueRecibe() {
        java.time.LocalDateTime creado = java.time.LocalDateTime.of(2026, 11, 28, 8, 0);
        Usuario usuario = new Usuario(1L, "Juan", "juan@mail.com", "pass123", Rol.Agricultor, creado);

        assertEquals(creado, usuario.getFechaCreacion());
    }

    @Test
    void deberiaDesactivarUsuario() {
        Usuario usuario = new Usuario(1L, "Juan", "juan@mail.com", "pass123", Rol.Agricultor);

        usuario.desactivar();

        assertFalse(usuario.isActivo());
    }

    @Test
    void deberiaActivarUsuarioDesactivado() {
        Usuario usuario = new Usuario(1L, "Juan", "juan@mail.com", "pass123", Rol.Agricultor);
        usuario.desactivar();

        usuario.activar();

        assertTrue(usuario.isActivo());
    }

    @Test
    void deberiaPermitirCambiarNombre() {
        Usuario usuario = new Usuario(1L, "Juan", "juan@mail.com", "pass123", Rol.Agricultor);

        usuario.actualizarPerfil("Pedro", null);

        assertEquals("Pedro", usuario.getNombre());
    }

    @Test
    void deberiaCrearUsuarioVacioConNoArgsConstructor() {
        Usuario usuario = new Usuario();

        assertNull(usuario.getId());
        assertNull(usuario.getNombre());
        assertFalse(usuario.isActivo());
    }

    @org.junit.jupiter.api.Test
    @org.junit.jupiter.api.DisplayName("cambiarRol asigna el nuevo rol y rechaza null")
    void cambiarRol() {
        Usuario u = new Usuario(1L, "Ana", "ana@agroruta.com", "hash", Rol.Trabajador);

        u.cambiarRol(Rol.Agricultor);

        org.junit.jupiter.api.Assertions.assertEquals(Rol.Agricultor, u.getRol());
        org.junit.jupiter.api.Assertions.assertThrows(DatoInvalidoException.class, () -> u.cambiarRol(null));
    }
}

package com.agroruta.user.domain;

import com.agroruta.shared.exception.DatoInvalidoException;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Una cuenta de AgroRuta. El estado cambia con métodos que dicen qué pasó (desactivar, cambiar el rol,
 * confirmar el correo...); la base de datos la arma con {@link #reconstituir()}.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(builderMethodName = "reconstituir")
public class Usuario {

    private Long id;
    private String nombre;
    private String email;
    private String password;
    private Rol rol;
    private String telefono;
    private boolean activo;
    private LocalDateTime fechaCreacion;
    /** Confirmó que el correo es suyo (con el enlace que le llegó). Las cuentas anteriores a la verificación cuentan como confirmadas. */
    @Builder.Default
    private boolean emailVerificado = true;

    public Usuario(Long id, String nombre, String email, String password, Rol rol) {
        this(id, nombre, email, password, rol, null);
    }

    public Usuario(Long id, String nombre, String email, String password, Rol rol, LocalDateTime creadoEn) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.password = password;
        this.rol = rol;
        this.activo = true;
        this.fechaCreacion = creadoEn;
    }

    public void desactivar() {
        this.activo = false;
    }

    public void activar() {
        this.activo = true;
    }

    public void cambiarRol(Rol nuevoRol) {
        if (nuevoRol == null) {
            throw new DatoInvalidoException("El rol es obligatorio.");
        }
        this.rol = nuevoRol;
    }

    /** Nombre y teléfono que la persona edita en su perfil */
    public void actualizarPerfil(String nuevoNombre, String nuevoTelefono) {
        if (nuevoNombre == null || nuevoNombre.isBlank()) {
            throw new DatoInvalidoException("El nombre es obligatorio.");
        }
        this.nombre = nuevoNombre.trim();
        this.telefono = nuevoTelefono;
    }

    /** @param hash la contraseña ya cifrada (nunca el texto que escribió la persona) */
    public void cambiarContrasena(String hash) {
        if (hash == null || hash.isBlank()) {
            throw new DatoInvalidoException("La contraseña es obligatoria.");
        }
        this.password = hash;
    }

    /** La cuenta nueva queda sin confirmar hasta que abra el enlace que le llega al correo */
    public void pedirConfirmacionDeCorreo() {
        this.emailVerificado = false;
    }

    /** Abrió un enlace que solo le llega a su correo: el correo es suyo */
    public void confirmarCorreo() {
        this.emailVerificado = true;
    }
}

package com.agroruta.user.domain;

import com.agroruta.shared.exception.DatoInvalidoException;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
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
}

package com.agroruta.worker.domain;

import com.agroruta.shared.exception.EstadoInvalidoException;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(builderMethodName = "reconstituir")
public class Trabajador {

    private Long id;
    private String nombre;
    private String apellido;
    private String cedula;
    private String telefono;
    private String direccion;
    private LocalDate fechaIngreso;
    private EstadoTrabajador estado;
    private TipoContrato tipoContrato;
    private Cargo cargo;

    /** Id del usuario (agricultor) dueño de este trabajador. */
    private Long agricultorId;

    // ── Acceso al portal del trabajador ──────────────────────────────────────
    /** Cuenta de usuario (rol Trabajador) que pidió ver los datos de este trabajador. */
    private Long usuarioId;

    private EstadoAccesoPortal accesoEstado;
    /** Nombre y correo de la cuenta, para que el agricultor reconozca la solicitud. */
    private String accesoNombre;

    private String accesoEmail;

    public Trabajador(
            Long id,
            String nombre,
            String apellido,
            String cedula,
            String telefono,
            String direccion,
            LocalDate fechaIngreso,
            TipoContrato tipoContrato,
            Cargo cargo) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.cedula = cedula;
        this.telefono = telefono;
        this.direccion = direccion;
        this.fechaIngreso = fechaIngreso;
        this.tipoContrato = tipoContrato;
        this.cargo = cargo;
        this.estado = EstadoTrabajador.ACTIVO;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    /**
     * Iniciales del avatar: primera letra del nombre y primera del apellido ("Juan Carlos Pérez" → "JP").
     * Con el nombre completo ya unido no se sabe dónde empieza el apellido, por eso se calcula aquí.
     */
    public String getIniciales() {
        return iniciales(nombre, apellido);
    }

    public static String iniciales(String nombre, String apellido) {
        String r = (primera(nombre) + primera(apellido)).toUpperCase(java.util.Locale.ROOT);
        return r.isEmpty() ? "?" : r;
    }

    private static String primera(String t) {
        String s = t == null ? "" : t.strip();
        return s.isEmpty() ? "" : new String(Character.toChars(s.codePointAt(0)));
    }

    public boolean estaActivo() {
        return EstadoTrabajador.ACTIVO.equals(this.estado);
    }

    public void desactivar() {
        this.estado = EstadoTrabajador.INACTIVO;
    }

    public void suspender() {
        this.estado = EstadoTrabajador.SUSPENDIDO;
    }

    public void reactivar() {
        this.estado = EstadoTrabajador.ACTIVO;
    }

    public void cambiarCargo(Cargo nuevoCargo) {
        this.cargo = nuevoCargo;
    }

    // ── Acceso al portal ─────────────────────────────────────────────────────

    /** Una cuenta pide acceso a los datos de este trabajador. Queda pendiente de aprobación. */
    public void solicitarAcceso(Long usuarioId, String nombre, String email) {
        boolean ocupado = this.usuarioId != null
                && !this.usuarioId.equals(usuarioId)
                && (accesoEstado == EstadoAccesoPortal.PENDIENTE || accesoEstado == EstadoAccesoPortal.APROBADO);
        if (ocupado) {
            throw new EstadoInvalidoException("Esta cédula ya tiene una cuenta vinculada o una solicitud en curso.");
        }
        if (this.usuarioId != null && this.usuarioId.equals(usuarioId) && accesoEstado == EstadoAccesoPortal.APROBADO) {
            return; // ya estaba aprobado para esta misma cuenta
        }
        this.usuarioId = usuarioId;
        this.accesoNombre = nombre;
        this.accesoEmail = email;
        this.accesoEstado = EstadoAccesoPortal.PENDIENTE;
    }

    public void aprobarAcceso() {
        if (accesoEstado != EstadoAccesoPortal.PENDIENTE) {
            throw new EstadoInvalidoException("Este trabajador no tiene una solicitud de acceso pendiente.");
        }
        this.accesoEstado = EstadoAccesoPortal.APROBADO;
    }

    /** Rechaza una solicitud pendiente o retira un acceso ya aprobado. */
    public void rechazarAcceso() {
        if (accesoEstado != EstadoAccesoPortal.PENDIENTE && accesoEstado != EstadoAccesoPortal.APROBADO) {
            throw new EstadoInvalidoException("Este trabajador no tiene acceso ni solicitudes pendientes.");
        }
        this.accesoEstado = EstadoAccesoPortal.RECHAZADO;
    }

    /** Quita el vínculo con la cuenta (la persona pidió acceso a otro trabajador). */
    public void liberarAcceso() {
        this.usuarioId = null;
        this.accesoEstado = null;
        this.accesoNombre = null;
        this.accesoEmail = null;
    }

    public boolean tieneAccesoAprobado() {
        return accesoEstado == EstadoAccesoPortal.APROBADO;
    }

    /** El agricultor dueño (sale de la sesión, nunca de lo que envía el cliente). No se pasa a otro dueño. */
    public void asignarAgricultor(Long dueno) {
        if (this.agricultorId != null && !this.agricultorId.equals(dueno)) {
            throw new com.agroruta.shared.exception.EstadoInvalidoException("Ya pertenece a otro agricultor.");
        }
        this.agricultorId = dueno;
    }

    /** Datos que el agricultor corrige en la ficha (la cédula y el cargo cambian por otro lado) */
    public void actualizarDatos(
            String nuevoNombre,
            String nuevoApellido,
            String nuevoTelefono,
            String nuevaDireccion,
            TipoContrato nuevoContrato) {
        this.nombre = nuevoNombre;
        this.apellido = nuevoApellido;
        this.telefono = nuevoTelefono;
        this.direccion = nuevaDireccion;
        this.tipoContrato = nuevoContrato;
    }
}

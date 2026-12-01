package com.agroruta.worker.domain;

import com.agroruta.shared.exception.DatoInvalidoException;
import com.agroruta.shared.exception.EstadoInvalidoException;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(builderMethodName = "reconstituir")
public class Labor {

    private Long id;
    private String nombre;
    private String descripcion;
    private boolean activa;
    /** Dueño de la labor. null = labor común (la crea el Administrador y la ven todos). */
    private Long agricultorId;

    public Labor(Long id, String nombre, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.activa = true;
    }

    /** Labor común del sistema: solo el Administrador la modifica. */
    public boolean esComun() {
        return agricultorId == null;
    }

    /** La puede usar en sus jornales: es común o es suya. */
    public boolean visiblePara(Long agricultorId) {
        return esComun() || Objects.equals(this.agricultorId, agricultorId);
    }

    public void desactivar() {
        this.activa = false;
    }

    public void activar() {
        this.activa = true;
    }

    /** El agricultor dueño (sale de la sesión, nunca de lo que envía el cliente). No se pasa a otro dueño. */
    public void asignarAgricultor(Long dueno) {
        if (this.agricultorId != null && !this.agricultorId.equals(dueno)) {
            throw new EstadoInvalidoException("Ya pertenece a otro agricultor.");
        }
        this.agricultorId = dueno;
    }

    /** Nuevo nombre (ya limpio y revisado que no se repita) y descripción */
    public void renombrar(String nuevoNombre, String nuevaDescripcion) {
        if (nuevoNombre == null || nuevoNombre.isBlank()) {
            throw new DatoInvalidoException("El nombre de la labor es obligatorio.");
        }
        this.nombre = nuevoNombre;
        this.descripcion = nuevaDescripcion;
    }
}

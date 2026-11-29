package com.agroruta.user.application.ports.out;

import java.time.LocalDate;

/** Días en que cada persona usó la aplicación (para el uso por semana del administrador). */
public interface ActividadRepository {

    /** Anota que el usuario entró ese día; si ya estaba anotado, no hace nada */
    void anotar(Long usuarioId, LocalDate dia);
}

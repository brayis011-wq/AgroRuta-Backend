package com.agroruta.admin.application.ports.in;

import com.agroruta.admin.domain.EstadoSistema;
import com.agroruta.admin.domain.UsoAplicacion;

/** Lo que el administrador revisa del sistema: su estado y cómo se usa. */
public interface MonitoreoUseCase {

    EstadoSistema estado();

    UsoAplicacion uso();
}

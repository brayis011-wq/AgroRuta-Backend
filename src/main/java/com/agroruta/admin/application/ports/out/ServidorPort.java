package com.agroruta.admin.application.ports.out;

import com.agroruta.admin.domain.EstadoSistema;

/** Lo que solo sabe la infraestructura: la base de datos, la configuración y la máquina. */
public interface ServidorPort {

    EstadoSistema.Servidor servidor();

    /** Hay credenciales de Gmail y remitente configurados */
    boolean correoConfigurado();
}

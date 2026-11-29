package com.agroruta.admin.application.ports.out;

import com.agroruta.admin.domain.RegistroBitacora;
import com.agroruta.shared.util.Pagina;
import java.util.List;

public interface BitacoraRepository {

    void guardar(RegistroBitacora registro);

    /** Las más recientes primero; accion null = todas */
    Pagina<RegistroBitacora> pagina(String accion, int pagina, int tamano);

    /** Los códigos de acción que ya aparecen, para el filtro */
    List<String> acciones();
}

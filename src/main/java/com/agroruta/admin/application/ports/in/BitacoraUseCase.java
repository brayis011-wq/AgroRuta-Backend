package com.agroruta.admin.application.ports.in;

import com.agroruta.admin.domain.RegistroBitacora;
import com.agroruta.shared.util.Pagina;
import java.util.List;

/** La bitácora del administrador: lo que se hizo en el sistema, quién y cuándo. */
public interface BitacoraUseCase {

    void registrar(Long usuarioId, String usuarioNombre, String accion, String detalle);

    Pagina<RegistroBitacora> pagina(String accion, int pagina, int tamano);

    List<String> acciones();
}

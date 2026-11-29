package com.agroruta.admin.application;

import com.agroruta.admin.application.ports.in.BitacoraUseCase;
import com.agroruta.admin.application.ports.out.BitacoraRepository;
import com.agroruta.admin.domain.RegistroBitacora;
import com.agroruta.shared.util.Pagina;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BitacoraService implements BitacoraUseCase {

    private final BitacoraRepository repositorio;
    private final Clock reloj;

    public BitacoraService(BitacoraRepository repositorio, Clock reloj) {
        this.repositorio = repositorio;
        this.reloj = reloj;
    }

    /** En su propia transacción: lo que se registró ya terminó y no debe deshacerse si esto falla */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(Long usuarioId, String usuarioNombre, String accion, String detalle) {
        repositorio.guardar(
                RegistroBitacora.nueva(usuarioId, usuarioNombre, accion, detalle, LocalDateTime.now(reloj)));
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<RegistroBitacora> pagina(String accion, int pagina, int tamano) {
        return repositorio.pagina(accion == null || accion.isBlank() ? null : accion, pagina, tamano);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> acciones() {
        return repositorio.acciones();
    }
}

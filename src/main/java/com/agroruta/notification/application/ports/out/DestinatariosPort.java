package com.agroruta.notification.application.ports.out;

import com.agroruta.crop.domain.Finca;
import com.agroruta.user.domain.Usuario;
import com.agroruta.worker.domain.Pago;
import com.agroruta.worker.domain.Trabajador;
import java.util.List;
import java.util.Optional;

/**
 * Lo que los avisos necesitan saber de otros módulos para decidir a quién escribir y qué decirle.
 * Solo lectura; lo implementa un adaptador que consulta a usuarios, trabajadores y cultivos.
 */
public interface DestinatariosPort {

    Optional<Usuario> usuario(Long id);

    Optional<Usuario> usuarioPorEmail(String email);

    List<Usuario> usuariosActivos();

    Optional<Trabajador> trabajador(Long id);

    Optional<Pago> pago(Long id);

    List<Finca> fincasDe(Long agricultorId);
}

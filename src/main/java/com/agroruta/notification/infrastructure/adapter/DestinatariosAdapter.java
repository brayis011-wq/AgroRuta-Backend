package com.agroruta.notification.infrastructure.adapter;

import com.agroruta.crop.application.ports.out.FincaRepository;
import com.agroruta.crop.domain.Finca;
import com.agroruta.notification.application.ports.out.DestinatariosPort;
import com.agroruta.user.application.ports.out.UsuarioRepository;
import com.agroruta.user.domain.Usuario;
import com.agroruta.worker.application.ports.out.PagoRepository;
import com.agroruta.worker.application.ports.out.TrabajadorRepository;
import com.agroruta.worker.domain.Pago;
import com.agroruta.worker.domain.Trabajador;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class DestinatariosAdapter implements DestinatariosPort {

    private final UsuarioRepository usuarios;
    private final TrabajadorRepository trabajadores;
    private final PagoRepository pagos;
    private final FincaRepository fincas;

    public DestinatariosAdapter(
            UsuarioRepository usuarios,
            TrabajadorRepository trabajadores,
            PagoRepository pagos,
            FincaRepository fincas) {
        this.usuarios = usuarios;
        this.trabajadores = trabajadores;
        this.pagos = pagos;
        this.fincas = fincas;
    }

    @Override
    public Optional<Usuario> usuario(Long id) {
        return usuarios.findById(id);
    }

    @Override
    public Optional<Usuario> usuarioPorEmail(String email) {
        return usuarios.findByEmail(email);
    }

    @Override
    public List<Usuario> usuariosActivos() {
        return usuarios.findAllActivos();
    }

    @Override
    public Optional<Trabajador> trabajador(Long id) {
        return trabajadores.buscarPorId(id);
    }

    @Override
    public Optional<Pago> pago(Long id) {
        return pagos.buscarPorId(id);
    }

    @Override
    public List<Finca> fincasDe(Long agricultorId) {
        return fincas.findByAgricultorId(agricultorId);
    }
}

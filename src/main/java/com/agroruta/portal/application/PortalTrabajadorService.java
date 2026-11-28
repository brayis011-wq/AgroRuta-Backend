package com.agroruta.portal.application;

import com.agroruta.portal.application.ports.in.PortalTrabajadorUseCase;
import com.agroruta.portal.domain.EstadoPortal;
import com.agroruta.shared.evento.AccesoPortalSolicitado;
import com.agroruta.shared.exception.BusinessException;
import com.agroruta.shared.exception.DatoInvalidoException;
import com.agroruta.shared.exception.ErrorCode;
import com.agroruta.shared.exception.ResourceNotFoundException;
import com.agroruta.user.application.ports.out.UsuarioRepository;
import com.agroruta.user.application.ports.out.VinculoTrabajadorPort;
import com.agroruta.user.domain.Usuario;
import com.agroruta.worker.application.ports.in.ConsultarJornalesUseCase;
import com.agroruta.worker.application.ports.in.NominaUseCase;
import com.agroruta.worker.application.ports.in.PagoUseCase;
import com.agroruta.worker.application.ports.out.TrabajadorRepository;
import com.agroruta.worker.domain.EstadoAccesoPortal;
import com.agroruta.worker.domain.EstadoNomina;
import com.agroruta.worker.domain.EstadoTrabajador;
import com.agroruta.worker.domain.Jornal;
import com.agroruta.worker.domain.Nomina;
import com.agroruta.worker.domain.Pago;
import com.agroruta.worker.domain.Trabajador;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PortalTrabajadorService implements PortalTrabajadorUseCase, VinculoTrabajadorPort {

    private final TrabajadorRepository trabajadorRepository;
    private final UsuarioRepository usuarioRepository;
    private final ConsultarJornalesUseCase consultaJornales;
    private final NominaUseCase nominaUseCase;
    private final PagoUseCase pagoUseCase;
    private final ApplicationEventPublisher eventos;

    public PortalTrabajadorService(
            TrabajadorRepository trabajadorRepository,
            UsuarioRepository usuarioRepository,
            ConsultarJornalesUseCase consultaJornales,
            NominaUseCase nominaUseCase,
            PagoUseCase pagoUseCase,
            ApplicationEventPublisher eventos) {
        this.trabajadorRepository = trabajadorRepository;
        this.usuarioRepository = usuarioRepository;
        this.consultaJornales = consultaJornales;
        this.nominaUseCase = nominaUseCase;
        this.pagoUseCase = pagoUseCase;
        this.eventos = eventos;
    }

    // ── Vínculo (lo usa también el registro) ─────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public void validarCedulaDisponible(String cedula) {
        if (buscarPorCedula(cedula).stream().anyMatch(t -> estaOcupado(t, null))) {
            throw new BusinessException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "Esta cédula ya tiene una cuenta vinculada o una solicitud en curso.");
        }
    }

    @Override
    public void solicitarAcceso(Long usuarioId, String nombre, String email, String cedula) {
        List<Trabajador> conEsaCedula = buscarPorCedula(cedula);
        if (conEsaCedula.stream().anyMatch(t -> estaOcupado(t, usuarioId))) {
            throw new BusinessException(
                    ErrorCode.RESOURCE_ALREADY_EXISTS,
                    "Esta cédula ya tiene una cuenta vinculada o una solicitud en curso.");
        }
        Trabajador destino = elegir(conEsaCedula, usuarioId);

        // Si esta cuenta tenía otra solicitud (rechazada o pendiente), se libera
        trabajadorRepository
                .buscarPorUsuarioId(usuarioId)
                .filter(anterior -> !anterior.getId().equals(destino.getId()))
                .ifPresent(anterior -> {
                    if (anterior.tieneAccesoAprobado()) {
                        throw new BusinessException(
                                ErrorCode.INVALID_OPERATION, "Tu cuenta ya está vinculada a un trabajador.");
                    }
                    anterior.liberarAcceso();
                    trabajadorRepository.guardar(anterior);
                });

        boolean yaPendiente =
                usuarioId.equals(destino.getUsuarioId()) && destino.getAccesoEstado() == EstadoAccesoPortal.PENDIENTE;
        destino.solicitarAcceso(usuarioId, nombre, email);
        trabajadorRepository.guardar(destino);
        if (!yaPendiente && destino.getAccesoEstado() == EstadoAccesoPortal.PENDIENTE) {
            eventos.publishEvent(new AccesoPortalSolicitado(destino.getId()));
        }
    }

    // ── Portal ───────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public EstadoPortal estado(Long usuarioId) {
        Optional<Trabajador> vinculado = trabajadorRepository.buscarPorUsuarioId(usuarioId);
        if (vinculado.isEmpty() || vinculado.get().getAccesoEstado() == null) {
            return new EstadoPortal(EstadoPortal.SIN_SOLICITUD, null, null);
        }
        Trabajador t = vinculado.get();
        if (!t.tieneAccesoAprobado()) {
            return new EstadoPortal(t.getAccesoEstado().name(), null, null);
        }
        String empleador = t.getAgricultorId() == null
                ? null
                : usuarioRepository
                        .findById(t.getAgricultorId())
                        .map(Usuario::getNombre)
                        .orElse(null);
        return new EstadoPortal(EstadoAccesoPortal.APROBADO.name(), t, empleador);
    }

    @Override
    public EstadoPortal solicitar(Long usuarioId, String cedula) {
        Usuario usuario = usuarioRepository
                .findById(usuarioId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + usuarioId));
        solicitarAcceso(usuarioId, usuario.getNombre(), usuario.getEmail(), cedula);
        return estado(usuarioId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Jornal> misJornales(Long usuarioId) {
        return consultaJornales
                .listarPorTrabajador(trabajadorAprobado(usuarioId).getId())
                .stream()
                .sorted(Comparator.comparing(Jornal::getFecha, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Nomina> misNominas(Long usuarioId) {
        return nominaUseCase.listarPorTrabajador(trabajadorAprobado(usuarioId).getId()).stream()
                .filter(n -> n.getEstado() != EstadoNomina.ANULADA)
                .sorted(Comparator.comparing(Nomina::getPeriodoInicio, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pago> misPagos(Long usuarioId) {
        return pagoUseCase.historialPorTrabajador(trabajadorAprobado(usuarioId).getId()).stream()
                .sorted(Comparator.comparing(Pago::getFechaPago, Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    // ── Auxiliares ──────────────────────────────────────────────────────────

    /** Quita puntos, espacios y guiones: "1.052.334-120" → "1052334120". */
    static String normalizar(String cedula) {
        return cedula == null ? "" : cedula.replaceAll("[.\\s-]", "").toUpperCase();
    }

    /** Los registros con esa cédula: uno por cada agricultor que tenga a la persona. Nunca vacío. */
    private List<Trabajador> buscarPorCedula(String cedula) {
        String normalizada = normalizar(cedula);
        if (normalizada.isEmpty()) {
            throw new DatoInvalidoException("La cédula es obligatoria.");
        }
        List<Trabajador> encontrados = trabajadorRepository.buscarPorCedulaNormalizada(normalizada);
        if (encontrados.isEmpty()) {
            throw new BusinessException(
                    ErrorCode.INVALID_OPERATION,
                    "Ningún agricultor ha registrado esta cédula. Pídele a tu empleador que te registre primero.");
        }
        return encontrados;
    }

    /**
     * A cuál registro va la solicitud cuando la cédula está con varios agricultores. El portal vincula
     * la cuenta con un solo empleador: el que ya tenía la solicitud de esta cuenta; si no, uno donde
     * la persona siga activa; y entre iguales, el registro más antiguo.
     */
    private static Trabajador elegir(List<Trabajador> conEsaCedula, Long usuarioId) {
        return conEsaCedula.stream()
                .min(Comparator.comparing((Trabajador t) -> !usuarioId.equals(t.getUsuarioId()))
                        .thenComparing(t -> t.getEstado() != EstadoTrabajador.ACTIVO)
                        .thenComparing(Trabajador::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .orElseThrow();
    }

    /** Ya hay otra cuenta usando a este trabajador (pendiente o aprobada). */
    private static boolean estaOcupado(Trabajador t, Long usuarioId) {
        boolean enUso = t.getUsuarioId() != null
                && (t.getAccesoEstado() == EstadoAccesoPortal.PENDIENTE
                        || t.getAccesoEstado() == EstadoAccesoPortal.APROBADO);
        return enUso && !t.getUsuarioId().equals(usuarioId);
    }

    private Trabajador trabajadorAprobado(Long usuarioId) {
        return trabajadorRepository
                .buscarPorUsuarioId(usuarioId)
                .filter(Trabajador::tieneAccesoAprobado)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ACCESS_DENIED, "Tu acceso todavía no ha sido aprobado por tu empleador."));
    }
}

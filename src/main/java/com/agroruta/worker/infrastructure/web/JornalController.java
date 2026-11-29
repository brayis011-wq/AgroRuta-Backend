package com.agroruta.worker.infrastructure.web;

import com.agroruta.shared.security.CurrentUser;
import com.agroruta.shared.util.Pagina;
import com.agroruta.worker.application.ports.in.ConsultarJornalesUseCase;
import com.agroruta.worker.application.ports.in.RegistrarJornalUseCase;
import com.agroruta.worker.domain.Jornal;
import com.agroruta.worker.domain.PlanillaSemanal;
import com.agroruta.worker.infrastructure.web.dto.CultivoInfoResponse;
import com.agroruta.worker.infrastructure.web.dto.JornalRequest;
import com.agroruta.worker.infrastructure.web.dto.JornalResponse;
import com.agroruta.worker.infrastructure.web.dto.PlanillaRequest;
import com.agroruta.worker.infrastructure.web.dto.PlanillaResponse;
import com.agroruta.worker.infrastructure.web.dto.RendimientoTrabajadorResponse;
import com.agroruta.worker.infrastructure.web.dto.ResumenJornalesInicioResponse;
import com.agroruta.worker.infrastructure.web.dto.ResumenJornalesResponse;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workdays")
public class JornalController {

    private final RegistrarJornalUseCase registro;
    private final ConsultarJornalesUseCase consulta;

    public JornalController(RegistrarJornalUseCase registro, ConsultarJornalesUseCase consulta) {
        this.registro = registro;
        this.consulta = consulta;
    }

    @PostMapping
    @PreAuthorize("@ownership.trabajadorPropio(#req.trabajadorId, authentication)")
    public ResponseEntity<JornalResponse> registrar(@Valid @RequestBody JornalRequest req) {
        JornalResponse response = JornalResponse.from(registro.registrarJornal(
                req.trabajadorId,
                req.cultivoId,
                req.nombreCultivo,
                req.fecha,
                req.actividadIds,
                req.observaciones,
                req.kilos));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Planilla: los jornales del equipo entre dos fechas (?inicio=2026-11-16&fin=2026-11-22), para la
     * cuadrícula trabajadores × días. El agricultor ve lo suyo; el Administrador, lo de todos.
     */
    @GetMapping("/sheet")
    @PreAuthorize("hasAnyRole('Agricultor','Administrador')")
    public ResponseEntity<PlanillaResponse> planilla(
            @RequestParam LocalDate inicio, @RequestParam LocalDate fin, Authentication authentication) {
        Long dueno = CurrentUser.esAdmin(authentication) ? null : CurrentUser.id(authentication);
        return ResponseEntity.ok(PlanillaResponse.from(consulta.planilla(dueno, inicio, fin)));
    }

    /** Varios jornales a la vez desde la planilla (un toque en una casilla o en la cabeza de un día). */
    @PostMapping("/batch")
    @PreAuthorize("hasRole('Agricultor')")
    public ResponseEntity<List<JornalResponse>> registrarVarios(
            @Valid @RequestBody PlanillaRequest req, Authentication authentication) {
        var entradas = req.entradas.stream()
                .map(e -> new PlanillaSemanal.Entrada(e.trabajadorId, e.fecha, e.kilos))
                .toList();
        List<JornalResponse> creados =
                registro
                        .registrarVarios(CurrentUser.id(authentication), req.cultivoId, req.actividadIds, entradas)
                        .stream()
                        .map(JornalResponse::from)
                        .toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(creados);
    }

    /**
     * Jornales de todo el equipo por páginas, más recientes primero. trabajadorId, inicio y fin son opcionales:
     * sin trabajador se ven los de todos. El agricultor ve solo lo suyo; el Administrador, todo.
     */
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('Agricultor','Administrador')")
    public ResponseEntity<Pagina<JornalResponse>> paginaDelEquipo(
            @RequestParam(required = false) Long trabajadorId,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fin,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            Authentication authentication) {
        Long dueno = CurrentUser.esAdmin(authentication) ? null : CurrentUser.id(authentication);
        return ResponseEntity.ok(
                consulta.paginaDelEquipo(dueno, trabajadorId, inicio, fin, Pagina.numero(page), Pagina.tamano(size))
                        .map(JornalResponse::from));
    }

    /** Cuánto recoge cada trabajador y cuánto sale el kilo pagando por día o por kilo */
    @GetMapping("/yield")
    public ResponseEntity<List<RendimientoTrabajadorResponse>> rendimiento(
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fin,
            Authentication authentication) {
        Long dueno = CurrentUser.esAdmin(authentication) ? null : CurrentUser.id(authentication);
        return ResponseEntity.ok(consulta.rendimiento(dueno, inicio, fin).stream()
                .map(RendimientoTrabajadorResponse::de)
                .toList());
    }

    /** Totales con los mismos filtros que /page */
    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('Agricultor','Administrador')")
    public ResponseEntity<ResumenJornalesResponse> resumenDelEquipo(
            @RequestParam(required = false) Long trabajadorId,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fin,
            Authentication authentication) {
        Long dueno = CurrentUser.esAdmin(authentication) ? null : CurrentUser.id(authentication);
        return ResponseEntity.ok(
                ResumenJornalesResponse.de(consulta.resumenDelEquipo(dueno, trabajadorId, inicio, fin)));
    }

    /** Quita un jornal anotado por error (si no está en ninguna nómina). */
    @DeleteMapping("/{id}")
    @PreAuthorize("@ownership.jornalPropio(#id, authentication)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        registro.eliminarJornal(id);
        return ResponseEntity.noContent().build();
    }

    // Cultivos activos de las fincas del usuario, para el selector del formulario de jornal
    @GetMapping("/available-plantings")
    @PreAuthorize("hasAnyRole('Agricultor','Administrador')")
    public ResponseEntity<List<CultivoInfoResponse>> cultivosDisponibles(Authentication authentication) {
        return ResponseEntity.ok(consulta.cultivosDisponibles(CurrentUser.id(authentication)).stream()
                .map(CultivoInfoResponse::de)
                .toList());
    }

    /**
     * Conteos para el Inicio en una sola consulta: jornales de este mes y del anterior, y qué trabajadores
     * ya tienen jornal hoy. El agricultor ve lo suyo; el Administrador, lo de todos.
     */
    @GetMapping("/home-summary")
    @PreAuthorize("hasAnyRole('Agricultor','Administrador')")
    public ResponseEntity<ResumenJornalesInicioResponse> resumenInicio(
            @RequestParam(required = false) LocalDate hoy, Authentication authentication) {
        Long dueno = CurrentUser.esAdmin(authentication) ? null : CurrentUser.id(authentication);
        return ResponseEntity.ok(ResumenJornalesInicioResponse.de(consulta.resumenInicio(dueno, hoy)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.jornalPropio(#id, authentication)")
    public ResponseEntity<JornalResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(JornalResponse.from(consulta.buscarPorId(id)));
    }

    @GetMapping("/worker/{trabajadorId}")
    @PreAuthorize("@ownership.trabajadorPropio(#trabajadorId, authentication)")
    public ResponseEntity<List<JornalResponse>> porTrabajador(
            @PathVariable Long trabajadorId,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fin) {
        List<JornalResponse> jornales = (inicio != null && fin != null)
                ? consulta.listarPorTrabajadorYPeriodo(trabajadorId, inicio, fin).stream()
                        .map(JornalResponse::from)
                        .toList()
                : consulta.listarPorTrabajador(trabajadorId).stream()
                        .map(JornalResponse::from)
                        .toList();
        return ResponseEntity.ok(jornales);
    }

    // cultivoId es un número libre (no pertenece a un solo usuario): se devuelven
    // solo los jornales de los trabajadores del usuario autenticado.
    @GetMapping("/planting/{cultivoId}")
    public ResponseEntity<List<JornalResponse>> porCultivo(
            @PathVariable Long cultivoId,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fin,
            Authentication authentication) {
        List<Jornal> jornales = (inicio != null && fin != null)
                ? consulta.listarPorCultivoYPeriodo(cultivoId, inicio, fin)
                : consulta.listarPorCultivo(cultivoId);
        List<JornalResponse> respuesta = soloLosDelUsuario(jornales, authentication).stream()
                .map(JornalResponse::from)
                .toList();
        return ResponseEntity.ok(respuesta);
    }

    @PatchMapping("/{id}/activities/{actividadId}")
    @PreAuthorize("@ownership.jornalPropio(#id, authentication)")
    public ResponseEntity<JornalResponse> agregarActividad(@PathVariable Long id, @PathVariable Long actividadId) {
        return ResponseEntity.ok(JornalResponse.from(registro.agregarActividad(id, actividadId)));
    }

    @DeleteMapping("/{id}/activities/{actividadId}")
    @PreAuthorize("@ownership.jornalPropio(#id, authentication)")
    public ResponseEntity<JornalResponse> removerActividad(@PathVariable Long id, @PathVariable Long actividadId) {
        return ResponseEntity.ok(JornalResponse.from(registro.removerActividad(id, actividadId)));
    }

    /** Administrador ve todo; el resto solo los jornales de sus trabajadores. */
    private List<Jornal> soloLosDelUsuario(List<Jornal> jornales, Authentication auth) {
        if (CurrentUser.esAdmin(auth)) return jornales;
        Long userId = CurrentUser.id(auth);
        if (userId == null) return List.of();
        return jornales.stream()
                .filter(j -> j.getTrabajador() != null
                        && userId.equals(j.getTrabajador().getAgricultorId()))
                .toList();
    }

    /** Jornales del trabajador por páginas, más recientes primero. inicio y fin son opcionales. */
    @GetMapping("/worker/{trabajadorId}/page")
    @PreAuthorize("@ownership.trabajadorPropio(#trabajadorId, authentication)")
    public ResponseEntity<Pagina<JornalResponse>> paginaPorTrabajador(
            @PathVariable Long trabajadorId,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fin,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return ResponseEntity.ok(
                consulta.paginaPorTrabajador(trabajadorId, inicio, fin, Pagina.numero(page), Pagina.tamano(size))
                        .map(JornalResponse::from));
    }

    /** Totales de los jornales del trabajador en el mismo rango (los muestra la lista paginada). */
    @GetMapping("/worker/{trabajadorId}/summary")
    @PreAuthorize("@ownership.trabajadorPropio(#trabajadorId, authentication)")
    public ResponseEntity<ResumenJornalesResponse> resumenPorTrabajador(
            @PathVariable Long trabajadorId,
            @RequestParam(required = false) LocalDate inicio,
            @RequestParam(required = false) LocalDate fin) {
        return ResponseEntity.ok(ResumenJornalesResponse.de(consulta.resumenPorTrabajador(trabajadorId, inicio, fin)));
    }
}

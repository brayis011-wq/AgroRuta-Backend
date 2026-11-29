package com.agroruta.agriculturalinput.infrastructure.web;

import com.agroruta.agriculturalinput.application.ports.in.*;
import com.agroruta.agriculturalinput.infrastructure.web.dto.AgriculturalInputRequest;
import com.agroruta.agriculturalinput.infrastructure.web.dto.AgriculturalInputResponse;
import com.agroruta.agriculturalinput.infrastructure.web.dto.AgriculturalInputWebMapper;
import com.agroruta.shared.bitacora.EnBitacora;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST (driving adapter).
 * Completamente delgado: valida entrada, delega al caso de uso, mapea salida.
 * No contiene lógica de negocio. Cada endpoint inyecta solo el caso de uso que usa.
 *
 *
 */
@RestController
@RequestMapping("/api/agricultural-inputs")
public class AgriculturalInputController {

    // Cada campo es un caso de uso independiente (respeta ISP)
    private final GetAllAgriculturalInputsUseCase getAllUseCase;
    private final SearchAgriculturalInputsUseCase searchUseCase;
    private final GetAgriculturalInputByIdUseCase getByIdUseCase;
    private final CreateAgriculturalInputUseCase createUseCase;
    private final UpdateAgriculturalInputUseCase updateUseCase;
    private final DeleteAgriculturalInputUseCase deleteUseCase;
    private final ManageAgriculturalInputStatusUseCase statusUseCase;

    public AgriculturalInputController(
            GetAllAgriculturalInputsUseCase getAllUseCase,
            SearchAgriculturalInputsUseCase searchUseCase,
            GetAgriculturalInputByIdUseCase getByIdUseCase,
            CreateAgriculturalInputUseCase createUseCase,
            UpdateAgriculturalInputUseCase updateUseCase,
            DeleteAgriculturalInputUseCase deleteUseCase,
            ManageAgriculturalInputStatusUseCase statusUseCase) {
        this.getAllUseCase = getAllUseCase;
        this.searchUseCase = searchUseCase;
        this.getByIdUseCase = getByIdUseCase;
        this.createUseCase = createUseCase;
        this.updateUseCase = updateUseCase;
        this.deleteUseCase = deleteUseCase;
        this.statusUseCase = statusUseCase;
    }

    // ── GET /api/v1/agricultural-inputs ──────────────────────────────────────
    /**
     * Lista todos los insumos activos del catálogo.
     * Usado por el formulario de fumigación para poblar el buscador.
     * Si se pasa ?q=mancozeb filtra por nombre o tipo.
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AgriculturalInputResponse>> getAll(@RequestParam(required = false) String q) {

        List<AgriculturalInputResponse> result = q != null && !q.isBlank()
                ? searchUseCase.search(q).stream()
                        .map(AgriculturalInputWebMapper::toResponse)
                        .toList()
                : getAllUseCase.getAll().stream()
                        .map(AgriculturalInputWebMapper::toResponse)
                        .toList();

        return ResponseEntity.ok(result);
    }

    // ── GET /api/agricultural-inputs/all (solo Administrador) ──────────────
    /** Catálogo completo, también los inactivos, para poder volver a activarlos. */
    @GetMapping("/all")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<List<AgriculturalInputResponse>> getAllIncludingInactive() {
        return ResponseEntity.ok(statusUseCase.getAllIncludingInactive().stream()
                .map(AgriculturalInputWebMapper::toResponse)
                .toList());
    }

    // ── PATCH /api/agricultural-inputs/{id}/status?activo= (solo Administrador)
    @EnBitacora(
            accion = "INSUMO_ESTADO",
            detalle = "(#activo ? 'Activó' : 'Desactivó') + ' el insumo ' + #resultado.nombre")
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<AgriculturalInputResponse> changeStatus(@PathVariable Long id, @RequestParam boolean activo) {
        return ResponseEntity.ok(AgriculturalInputWebMapper.toResponse(statusUseCase.changeStatus(id, activo)));
    }

    // ── GET /api/v1/agricultural-inputs/{id} ─────────────────────────────────
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AgriculturalInputResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(AgriculturalInputWebMapper.toResponse(getByIdUseCase.getById(id)));
    }

    // ── POST /api/v1/agricultural-inputs ─────────────────────────────────────
    @EnBitacora(accion = "INSUMO_CREADO", detalle = "'Agregó el insumo ' + #resultado.nombre")
    @PostMapping
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<AgriculturalInputResponse> create(@Valid @RequestBody AgriculturalInputRequest request) {

        var created = createUseCase.create(AgriculturalInputWebMapper.toCreateCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(AgriculturalInputWebMapper.toResponse(created));
    }

    // ── PUT /api/v1/agricultural-inputs/{id} ─────────────────────────────────
    @EnBitacora(accion = "INSUMO_EDITADO", detalle = "'Editó el insumo ' + #resultado.nombre")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<AgriculturalInputResponse> update(
            @PathVariable Long id, @Valid @RequestBody AgriculturalInputRequest request) {

        var updated = updateUseCase.update(id, AgriculturalInputWebMapper.toUpdateCommand(request));
        return ResponseEntity.ok(AgriculturalInputWebMapper.toResponse(updated));
    }

    // ── DELETE /api/v1/agricultural-inputs/{id} ───────────────────────────────
    @EnBitacora(accion = "INSUMO_BORRADO", detalle = "'Quitó del catálogo el insumo #' + #id")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Administrador')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }
}

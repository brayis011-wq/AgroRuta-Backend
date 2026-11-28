package com.agroruta.inventory.infrastructure.web;

import com.agroruta.inventory.application.ports.in.InventarioUseCase;
import com.agroruta.inventory.application.ports.in.StockBajoUseCase;
import com.agroruta.inventory.infrastructure.web.dto.AjusteRequest;
import com.agroruta.inventory.infrastructure.web.dto.CompraRequest;
import com.agroruta.inventory.infrastructure.web.dto.MinimoRequest;
import com.agroruta.inventory.infrastructure.web.dto.MovimientoInventarioResponse;
import com.agroruta.inventory.infrastructure.web.dto.StockInsumoResponse;
import com.agroruta.shared.security.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Bodega de insumos del usuario autenticado. Todo se filtra por su id: no hay forma de ver o
 * tocar la bodega de otro agricultor.
 */
@RestController
@RequestMapping("/api/inventory")
public class InventarioController {

    private final InventarioUseCase inventario;
    private final StockBajoUseCase stockBajo;

    public InventarioController(InventarioUseCase inventario, StockBajoUseCase stockBajo) {
        this.inventario = inventario;
        this.stockBajo = stockBajo;
    }

    @GetMapping
    public ResponseEntity<List<StockInsumoResponse>> stock(Authentication auth) {
        return ResponseEntity.ok(inventario.stock(CurrentUser.id(auth)).stream()
                .map(StockInsumoResponse::de)
                .toList());
    }

    /** Insumos bajos, agotados o en negativo (para el inicio) */
    @GetMapping("/alerts")
    public ResponseEntity<List<StockInsumoResponse>> avisos(Authentication auth) {
        return ResponseEntity.ok(stockBajo.avisos(CurrentUser.id(auth)).stream()
                .map(StockInsumoResponse::de)
                .toList());
    }

    @GetMapping("/{insumoId}/movements")
    public ResponseEntity<List<MovimientoInventarioResponse>> movimientos(
            @PathVariable Long insumoId, Authentication auth) {
        return ResponseEntity.ok(inventario.movimientos(CurrentUser.id(auth), insumoId).stream()
                .map(MovimientoInventarioResponse::de)
                .toList());
    }

    @PostMapping("/purchases")
    public ResponseEntity<MovimientoInventarioResponse> compra(
            @Valid @RequestBody CompraRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MovimientoInventarioResponse.de(inventario.registrarCompra(
                        CurrentUser.id(auth),
                        req.insumoId(),
                        req.cantidad(),
                        req.unidad(),
                        req.costoTotal(),
                        req.fecha(),
                        req.proveedor(),
                        req.observaciones())));
    }

    @PostMapping("/adjustments")
    public ResponseEntity<MovimientoInventarioResponse> ajuste(
            @Valid @RequestBody AjusteRequest req, Authentication auth) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(MovimientoInventarioResponse.de(inventario.ajustarA(
                        CurrentUser.id(auth), req.insumoId(), req.cantidadReal(), req.unidad(), req.observaciones())));
    }

    @PutMapping("/{insumoId}/minimum")
    public ResponseEntity<StockInsumoResponse> minimo(
            @PathVariable Long insumoId, @Valid @RequestBody MinimoRequest req, Authentication auth) {
        return ResponseEntity.ok(StockInsumoResponse.de(
                inventario.definirMinimo(CurrentUser.id(auth), insumoId, req.minimo(), req.unidad())));
    }

    @DeleteMapping("/movements/{id}")
    @PreAuthorize("@ownership.movimientoPropio(#id, authentication)")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, Authentication auth) {
        inventario.eliminarMovimiento(CurrentUser.id(auth), id);
        return ResponseEntity.noContent().build();
    }

    /** Lo que costaría una cantidad a precio promedio de compra (para la fumigación) */
    @GetMapping("/estimated-cost")
    public ResponseEntity<InventarioUseCase.CostoEstimado> costoEstimado(
            @RequestParam Long insumoId,
            @RequestParam double cantidad,
            @RequestParam String unidad,
            Authentication auth) {
        return ResponseEntity.ok(inventario.costoEstimado(CurrentUser.id(auth), insumoId, cantidad, unidad));
    }
}

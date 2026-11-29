package com.agroruta.crop.infrastructure.web;

import com.agroruta.crop.application.ports.in.ResumenSiembraUseCase;
import com.agroruta.crop.infrastructure.web.dto.ResumenSiembraResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/plantings")
public class ResumenSiembraController {

    private final ResumenSiembraUseCase service;

    public ResumenSiembraController(ResumenSiembraUseCase service) {
        this.service = service;
    }

    /** Rendimiento, cosechas por semana, carencia y reentrada vigentes y temporadas anteriores */
    @GetMapping("/{id}/summary")
    @PreAuthorize("@ownership.siembraPropia(#id, authentication)")
    public ResponseEntity<ResumenSiembraResponse> resumen(@PathVariable Long id) {
        return ResponseEntity.ok(ResumenSiembraResponse.de(service.resumen(id)));
    }
}

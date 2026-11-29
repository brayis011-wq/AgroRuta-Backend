package com.agroruta.crop.application.ports.in;

import com.agroruta.crop.domain.ResumenSiembra;

/** Kilos cosechados de una siembra, por calidad y por semana. */
public interface ResumenSiembraUseCase {

    ResumenSiembra resumen(Long siembraId);
}

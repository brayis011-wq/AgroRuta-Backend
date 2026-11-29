package com.agroruta.worker.application.ports.out;

import com.agroruta.worker.domain.CultivoInfo;
import java.util.List;
import java.util.Optional;

/**
 * Lo que el módulo de trabajadores necesita saber de los cultivos (siembras).
 * Lo implementa el módulo crop; worker no conoce fincas, lotes ni siembras.
 */
public interface CultivoPort {

    /** El cultivo (siembra) con ese id, si existe. */
    Optional<CultivoInfo> buscar(Long cultivoId);

    /** Cultivos que siguen activos (no finalizados) en las fincas del agricultor. */
    List<CultivoInfo> activosDelAgricultor(Long agricultorId);
}

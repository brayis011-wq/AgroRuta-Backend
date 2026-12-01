package com.agroruta.crop.application.ports.out;

import com.agroruta.crop.domain.ActividadCultivo;
import com.agroruta.crop.domain.TipoActividad;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ActividadCultivoRepository {
    ActividadCultivo save(ActividadCultivo actividad);

    Optional<ActividadCultivo> findById(Long id);

    List<ActividadCultivo> findBySiembraId(Long siembraId);

    /** Actividades de varias siembras en una sola consulta */
    List<ActividadCultivo> findBySiembraIds(Collection<Long> siembraIds);

    void deleteById(Long id);

    void deleteBySiembraId(Long siembraId);

    boolean existsByTipoAndFechaAndSiembraId(TipoActividad tipo, LocalDate fecha, Long siembraId);
}

package com.agroruta.crop.infrastructure.persistence;

import com.agroruta.crop.domain.TipoActividad;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface JpaActividadCultivoRepository extends JpaRepository<ActividadCultivoEntity, Long> {
    List<ActividadCultivoEntity> findBySiembraId(Long siembraId);

    List<ActividadCultivoEntity> findBySiembraIdIn(Collection<Long> ids);

    boolean existsByTipoAndFechaAndSiembraId(TipoActividad tipo, LocalDate fecha, Long siembraId);

    @Transactional
    void deleteBySiembraId(Long siembraId);
}

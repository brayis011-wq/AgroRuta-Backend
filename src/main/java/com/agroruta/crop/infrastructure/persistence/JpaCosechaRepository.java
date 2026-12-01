package com.agroruta.crop.infrastructure.persistence;

import com.agroruta.crop.domain.CalidadCosecha;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface JpaCosechaRepository extends JpaRepository<CosechaEntity, Long> {

    List<CosechaEntity> findBySiembraId(Long siembraId);

    List<CosechaEntity> findBySiembraIdIn(Collection<Long> ids);

    @Query("SELECT SUM(c.cantidadKg) FROM CosechaEntity c WHERE c.siembraId = :siembraId")
    Double sumCantidadKgBySiembraId(@Param("siembraId") Long siembraId);

    boolean existsByFechaAndSiembraIdAndCalidad(LocalDate fecha, Long siembraId, CalidadCosecha calidad);

    // nuevo — cuenta cosechas por siembra
    @Query("SELECT COUNT(c) FROM CosechaEntity c WHERE c.siembraId = :siembraId")
    int countBySiembraId(@Param("siembraId") Long siembraId);

    @Transactional
    void deleteBySiembraId(Long siembraId);
}

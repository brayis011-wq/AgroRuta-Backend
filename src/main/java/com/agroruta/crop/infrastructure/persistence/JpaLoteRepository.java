package com.agroruta.crop.infrastructure.persistence;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Las consultas con "EliminadoEnIsNull" no ven los lotes eliminados (borrado lógico). */
public interface JpaLoteRepository extends JpaRepository<LoteEntity, Long> {
    List<LoteEntity> findByFincaIdAndEliminadoEnIsNull(Long fincaId);

    List<LoteEntity> findByFincaIdInAndEliminadoEnIsNull(Collection<Long> ids);

    boolean existsByNombreAndFincaIdAndEliminadoEnIsNull(String nombre, Long fincaId);
}

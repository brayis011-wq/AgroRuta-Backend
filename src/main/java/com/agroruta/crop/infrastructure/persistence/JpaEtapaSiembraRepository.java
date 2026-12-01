package com.agroruta.crop.infrastructure.persistence;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

public interface JpaEtapaSiembraRepository extends JpaRepository<EtapaSiembraEntity, Long> {
    List<EtapaSiembraEntity> findBySiembraIdOrderByFechaAscIdAsc(Long siembraId);

    List<EtapaSiembraEntity> findBySiembraIdInOrderByFechaAscIdAsc(Collection<Long> ids);

    Optional<EtapaSiembraEntity> findFirstBySiembraIdOrderByIdDesc(Long siembraId);

    @Modifying
    @Transactional
    void deleteBySiembraId(Long siembraId);
}

package com.agroruta.worker.infrastructure.persistence;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaPagoRepository extends JpaRepository<PagoEntity, Long> {

    Optional<PagoEntity> findByNominaId(Long nominaId);

    @Query("SELECT p FROM PagoEntity p WHERE p.nomina.trabajador.id = :trabajadorId")
    List<PagoEntity> findByTrabajadorId(@Param("trabajadorId") Long trabajadorId);

    @Query("SELECT p FROM PagoEntity p WHERE p.nomina.trabajador.agricultorId = :agricultorId")
    List<PagoEntity> findByAgricultorId(@Param("agricultorId") Long agricultorId);

    /**
     * Total y número de pagos de cada mes desde una fecha: [año, mes, total, pagos].
     * agricultorId null = todos (Administrador). Los meses sin pagos no salen.
     */
    @Query("""
        SELECT YEAR(p.fechaPago), MONTH(p.fechaPago), SUM(p.monto), COUNT(p) FROM PagoEntity p
        WHERE p.fechaPago >= :desde
          AND (:agricultorId IS NULL OR p.nomina.trabajador.agricultorId = :agricultorId)
        GROUP BY YEAR(p.fechaPago), MONTH(p.fechaPago)
        """)
    List<Object[]> totalesPorMes(@Param("agricultorId") Long agricultorId, @Param("desde") LocalDate desde);

    @Query(
            value =
                    "SELECT p FROM PagoEntity p WHERE (:agricultorId IS NULL OR p.nomina.trabajador.agricultorId = :agricultorId) AND (:nominaId IS NULL OR p.nomina.id = :nominaId) AND (:trabajadorId IS NULL OR p.nomina.trabajador.id = :trabajadorId)",
            countQuery =
                    "SELECT COUNT(p) FROM PagoEntity p WHERE (:agricultorId IS NULL OR p.nomina.trabajador.agricultorId = :agricultorId) AND (:nominaId IS NULL OR p.nomina.id = :nominaId) AND (:trabajadorId IS NULL OR p.nomina.trabajador.id = :trabajadorId)")
    Page<PagoEntity> pagina(
            @Param("agricultorId") Long agricultorId,
            @Param("nominaId") Long nominaId,
            @Param("trabajadorId") Long trabajadorId,
            Pageable pageable);

    @Query("""
        SELECT COUNT(p), SUM(p.monto), COUNT(DISTINCT p.nomina.trabajador.id) FROM PagoEntity p
        WHERE (:agricultorId IS NULL OR p.nomina.trabajador.agricultorId = :agricultorId)
          AND (:nominaId IS NULL OR p.nomina.id = :nominaId)
          AND (:trabajadorId IS NULL OR p.nomina.trabajador.id = :trabajadorId)
        """)
    List<Object[]> resumen(
            @Param("agricultorId") Long agricultorId,
            @Param("nominaId") Long nominaId,
            @Param("trabajadorId") Long trabajadorId);
}

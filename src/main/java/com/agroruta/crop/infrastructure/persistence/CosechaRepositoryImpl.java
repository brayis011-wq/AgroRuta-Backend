package com.agroruta.crop.infrastructure.persistence;

import com.agroruta.crop.application.ports.out.CosechaRepository;
import com.agroruta.crop.domain.CalidadCosecha;
import com.agroruta.crop.domain.Cosecha;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class CosechaRepositoryImpl implements CosechaRepository {

    private final JpaCosechaRepository jpaRepository;

    public CosechaRepositoryImpl(JpaCosechaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Cosecha save(Cosecha cosecha) {
        CosechaEntity entity = toEntity(cosecha);
        CosechaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Cosecha> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Cosecha> findBySiembraId(Long siembraId) {
        return jpaRepository.findBySiembraId(siembraId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Cosecha> findBySiembraIds(Collection<Long> siembraIds) {
        if (siembraIds.isEmpty()) return List.of();
        return jpaRepository.findBySiembraIdIn(siembraIds).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsByFechaAndSiembraIdAndCalidad(LocalDate fecha, Long siembraId, CalidadCosecha calidad) {
        return jpaRepository.existsByFechaAndSiembraIdAndCalidad(fecha, siembraId, calidad);
    }

    @Override
    public Double totalKgBySiembraId(Long siembraId) {
        return jpaRepository.sumCantidadKgBySiembraId(siembraId);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void deleteBySiembraId(Long siembraId) {
        jpaRepository.deleteBySiembraId(siembraId);
    }

    private CosechaEntity toEntity(Cosecha cosecha) {
        CosechaEntity entity = new CosechaEntity();
        entity.setId(cosecha.getId());
        entity.setFecha(cosecha.getFecha());
        entity.setCantidadKg(cosecha.getCantidadKg());
        entity.setCalidad(cosecha.getCalidad());
        entity.setObservaciones(cosecha.getObservaciones());
        entity.setPrecioKg(cosecha.getPrecioKg());
        entity.setEnCarencia(cosecha.isEnCarencia());
        entity.setSiembraId(cosecha.getSiembraId());
        return entity;
    }

    private Cosecha toDomain(CosechaEntity entity) {
        return Cosecha.reconstituir()
                .recolectores(List.of())
                .id(entity.getId())
                .fecha(entity.getFecha())
                .cantidadKg(entity.getCantidadKg())
                .calidad(entity.getCalidad())
                .observaciones(entity.getObservaciones())
                .precioKg(entity.getPrecioKg())
                .enCarencia(entity.isEnCarencia())
                .siembraId(entity.getSiembraId())
                .build();
    }
}

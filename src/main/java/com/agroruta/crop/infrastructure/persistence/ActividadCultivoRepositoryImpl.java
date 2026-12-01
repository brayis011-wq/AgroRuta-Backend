package com.agroruta.crop.infrastructure.persistence;

import com.agroruta.crop.application.ports.out.ActividadCultivoRepository;
import com.agroruta.crop.domain.ActividadCultivo;
import com.agroruta.crop.domain.TipoActividad;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class ActividadCultivoRepositoryImpl implements ActividadCultivoRepository {

    private final JpaActividadCultivoRepository jpaRepository;

    public ActividadCultivoRepositoryImpl(JpaActividadCultivoRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ActividadCultivo save(ActividadCultivo actividad) {
        ActividadCultivoEntity entity = toEntity(actividad);
        ActividadCultivoEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public boolean existsByTipoAndFechaAndSiembraId(TipoActividad tipo, LocalDate fecha, Long siembraId) {
        return jpaRepository.existsByTipoAndFechaAndSiembraId(tipo, fecha, siembraId);
    }

    @Override
    public Optional<ActividadCultivo> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<ActividadCultivo> findBySiembraId(Long siembraId) {
        return jpaRepository.findBySiembraId(siembraId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ActividadCultivo> findBySiembraIds(Collection<Long> siembraIds) {
        if (siembraIds.isEmpty()) return List.of();
        return jpaRepository.findBySiembraIdIn(siembraIds).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public void deleteBySiembraId(Long siembraId) {
        jpaRepository.deleteBySiembraId(siembraId);
    }

    private ActividadCultivoEntity toEntity(ActividadCultivo actividad) {
        ActividadCultivoEntity entity = new ActividadCultivoEntity();
        entity.setId(actividad.getId());
        entity.setTipo(actividad.getTipo());
        entity.setDescripcion(actividad.getDescripcion());
        entity.setCosto(actividad.getCosto());
        entity.setProducto(actividad.getProducto());
        entity.setAgriculturalInputId(actividad.getAgriculturalInputId());
        entity.setCantidadUsada(actividad.getCantidadUsada());
        entity.setUnidadCantidad(actividad.getUnidadCantidad());
        entity.setFecha(actividad.getFecha());
        entity.setSiembraId(actividad.getSiembraId());
        return entity;
    }

    private ActividadCultivo toDomain(ActividadCultivoEntity entity) {
        return ActividadCultivo.reconstituir()
                .id(entity.getId())
                .tipo(entity.getTipo())
                .descripcion(entity.getDescripcion())
                .costo(entity.getCosto())
                .producto(entity.getProducto())
                .agriculturalInputId(entity.getAgriculturalInputId())
                .cantidadUsada(entity.getCantidadUsada())
                .unidadCantidad(entity.getUnidadCantidad())
                .fecha(entity.getFecha())
                .siembraId(entity.getSiembraId())
                .build();
    }
}

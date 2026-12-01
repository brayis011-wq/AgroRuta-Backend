package com.agroruta.crop.infrastructure.persistence;

import com.agroruta.crop.application.ports.out.FumigacionRepository;
import com.agroruta.crop.domain.Fumigacion;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class FumigacionRepositoryImpl implements FumigacionRepository {

    private final JpaFumigacionRepository jpaRepository;

    public FumigacionRepositoryImpl(JpaFumigacionRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Fumigacion save(Fumigacion fumigacion) {
        FumigacionEntity entity = toEntity(fumigacion);
        FumigacionEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Fumigacion> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Fumigacion> findBySiembraId(Long siembraId) {
        return jpaRepository.findBySiembraId(siembraId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Fumigacion> findBySiembraIds(Collection<Long> siembraIds) {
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

    private FumigacionEntity toEntity(Fumigacion fumigacion) {
        FumigacionEntity entity = new FumigacionEntity();
        entity.setId(fumigacion.getId());
        entity.setFecha(fumigacion.getFecha());
        entity.setProducto(fumigacion.getProducto());
        entity.setDosis(fumigacion.getDosis());
        entity.setUnidadMedida(fumigacion.getUnidadMedida());
        entity.setAreaAplicada(fumigacion.getAreaAplicada());
        entity.setObservaciones(fumigacion.getObservaciones());
        entity.setSiembraId(fumigacion.getSiembraId());
        entity.setAgriculturalInputId(fumigacion.getAgriculturalInputId());
        entity.setDiasCarencia(fumigacion.getDiasCarencia());
        entity.setReentradaHoras(fumigacion.getReentradaHoras());
        entity.setCosto(fumigacion.getCosto());
        entity.setCantidadUsada(fumigacion.getCantidadUsada());
        entity.setUnidadCantidad(fumigacion.getUnidadCantidad());
        return entity;
    }

    private Fumigacion toDomain(FumigacionEntity entity) {
        return Fumigacion.reconstituir()
                .id(entity.getId())
                .fecha(entity.getFecha())
                .producto(entity.getProducto())
                .dosis(entity.getDosis())
                .unidadMedida(entity.getUnidadMedida())
                .areaAplicada(entity.getAreaAplicada())
                .observaciones(entity.getObservaciones())
                .siembraId(entity.getSiembraId())
                .agriculturalInputId(entity.getAgriculturalInputId())
                .diasCarencia(entity.getDiasCarencia())
                .reentradaHoras(entity.getReentradaHoras())
                .costo(entity.getCosto())
                .cantidadUsada(entity.getCantidadUsada())
                .unidadCantidad(entity.getUnidadCantidad())
                .build();
    }
}

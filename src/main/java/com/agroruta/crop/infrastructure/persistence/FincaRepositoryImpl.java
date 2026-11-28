package com.agroruta.crop.infrastructure.persistence;

import com.agroruta.crop.application.ports.out.FincaRepository;
import com.agroruta.crop.domain.Finca;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class FincaRepositoryImpl implements FincaRepository {

    private final JpaFincaRepository jpaRepository;

    public FincaRepositoryImpl(JpaFincaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Finca save(Finca finca) {
        FincaEntity entity = toEntity(finca);
        FincaEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Finca> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Finca> findByAgricultorId(Long agricultorId) {
        return jpaRepository.findByAgricultorIdAndEliminadoEnIsNull(agricultorId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsByNombreAndAgricultorId(String nombre, Long agricultorId) {
        return jpaRepository.existsByNombreAndAgricultorIdAndEliminadoEnIsNull(nombre, agricultorId);
    }

    private FincaEntity toEntity(Finca finca) {
        FincaEntity entity = new FincaEntity();
        entity.setId(finca.getId());
        entity.setNombre(finca.getNombre());
        entity.setUbicacion(finca.getUbicacion());
        entity.setHectareas(finca.getHectareas());
        entity.setAgricultorId(finca.getAgricultorId());
        entity.setFechaRegistro(finca.getFechaRegistro());
        entity.setCentroideLat(finca.getCentroideLat());
        entity.setCentroideLng(finca.getCentroideLng());
        entity.setEliminadoEn(finca.getEliminadoEn());
        return entity;
    }

    private Finca toDomain(FincaEntity entity) {
        return Finca.reconstituir()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .ubicacion(entity.getUbicacion())
                .hectareas(entity.getHectareas())
                .agricultorId(entity.getAgricultorId())
                .fechaRegistro(entity.getFechaRegistro())
                .centroideLat(entity.getCentroideLat())
                .centroideLng(entity.getCentroideLng())
                .eliminadoEn(entity.getEliminadoEn())
                .build();
    }
}

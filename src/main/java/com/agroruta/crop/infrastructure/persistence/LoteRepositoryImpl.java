package com.agroruta.crop.infrastructure.persistence;

import com.agroruta.crop.application.ports.out.LoteRepository;
import com.agroruta.crop.domain.EstadoCultivo;
import com.agroruta.crop.domain.Lote;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class LoteRepositoryImpl implements LoteRepository {

    private final JpaLoteRepository jpaRepository;
    private final JpaSiembraRepository jpaSiembraRepository;

    public LoteRepositoryImpl(JpaLoteRepository jpaRepository, JpaSiembraRepository jpaSiembraRepository) {
        this.jpaRepository = jpaRepository;
        this.jpaSiembraRepository = jpaSiembraRepository;
    }

    @Override
    public Lote save(Lote lote) {
        LoteEntity entity = toEntity(lote);
        LoteEntity saved = jpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Lote> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Lote> findByFincaId(Long fincaId) {
        return jpaRepository.findByFincaIdAndEliminadoEnIsNull(fincaId).stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Lote> findByFincaIds(Collection<Long> fincaIds) {
        if (fincaIds.isEmpty()) return List.of();
        return jpaRepository.findByFincaIdInAndEliminadoEnIsNull(fincaIds).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsSiembraActivaEnLote(Long loteId) {
        return jpaSiembraRepository.existsByLoteIdAndEstadoCultivoNotAndEliminadoEnIsNull(
                loteId, EstadoCultivo.FINALIZADO);
    }

    @Override
    public boolean existsByNombreAndFincaId(String nombre, Long fincaId) {
        return jpaRepository.existsByNombreAndFincaIdAndEliminadoEnIsNull(nombre, fincaId);
    }

    private LoteEntity toEntity(Lote lote) {
        LoteEntity entity = new LoteEntity();
        entity.setId(lote.getId());
        entity.setNombre(lote.getNombre());
        entity.setArea(lote.getArea());
        entity.setEstado(lote.getEstado());
        entity.setFincaId(lote.getFincaId());
        entity.setCoordenadas(lote.getCoordenadas());
        entity.setCentroideLat(lote.getCentroideLat());
        entity.setCentroideLng(lote.getCentroideLng());
        entity.setEliminadoEn(lote.getEliminadoEn());
        return entity;
    }

    private Lote toDomain(LoteEntity entity) {
        return Lote.reconstituir()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .area(entity.getArea())
                .estado(entity.getEstado())
                .fincaId(entity.getFincaId())
                .coordenadas(entity.getCoordenadas())
                .centroideLat(entity.getCentroideLat())
                .centroideLng(entity.getCentroideLng())
                .eliminadoEn(entity.getEliminadoEn())
                .build();
    }
}

package com.agroruta.agriculturalinput.infrastructure.persistence;

import com.agroruta.agriculturalinput.domain.AgriculturalInput;

/**
 * Mapper de persistencia.
 * Convierte entre el modelo de dominio y la entidad JPA.
 * Mantiene ambas capas completamente desacopladas.
 */
public class AgriculturalInputPersistenceMapper {

    private AgriculturalInputPersistenceMapper() {}

    public static AgriculturalInput toDomain(AgriculturalInputEntity entity) {
        return AgriculturalInput.reconstituir()
                .id(entity.getId())
                .nombre(entity.getNombre())
                .tipo(entity.getTipo())
                .unidadSugerida(entity.getUnidadSugerida())
                .dosisSugerida(entity.getDosisSugerida())
                .reentradaHoras(entity.getReentradaHoras())
                .diasCarencia(entity.getDiasCarencia())
                .activo(entity.isActivo())
                .creadoEn(entity.getCreadoEn())
                .build();
    }

    public static AgriculturalInputEntity toEntity(AgriculturalInput domain) {
        AgriculturalInputEntity entity = new AgriculturalInputEntity();
        entity.setId(domain.getId());
        entity.setNombre(domain.getNombre());
        entity.setTipo(domain.getTipo());
        entity.setUnidadSugerida(domain.getUnidadSugerida());
        entity.setDosisSugerida(domain.getDosisSugerida());
        entity.setReentradaHoras(domain.getReentradaHoras());
        entity.setDiasCarencia(domain.getDiasCarencia());
        entity.setActivo(domain.isActivo());
        entity.setCreadoEn(domain.getCreadoEn());
        return entity;
    }
}

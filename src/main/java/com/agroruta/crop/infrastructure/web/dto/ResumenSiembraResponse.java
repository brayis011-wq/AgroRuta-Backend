package com.agroruta.crop.infrastructure.web.dto;

import java.time.LocalDate;
import java.util.List;

/** Respuesta de la API con la misma forma que ResumenSiembra: así un cambio en el dominio no cambia el JSON. */
public record ResumenSiembraResponse(
        Long siembraId,
        double totalKg,
        int cosechas,
        double kgPrimera,
        double kgSegunda,
        double kgTercera,
        Double kgPorPlanta,
        Double kgPorHectarea,
        Double areaHa,
        List<SemanaCosechaResponse> semanas,
        RestriccionResponse carencia,
        RestriccionResponse reentrada,
        List<TemporadaComparadaResponse> otrasTemporadas) {

    public static ResumenSiembraResponse de(com.agroruta.crop.domain.ResumenSiembra d) {
        return new ResumenSiembraResponse(
                d.siembraId(),
                d.totalKg(),
                d.cosechas(),
                d.kgPrimera(),
                d.kgSegunda(),
                d.kgTercera(),
                d.kgPorPlanta(),
                d.kgPorHectarea(),
                d.areaHa(),
                d.semanas() == null
                        ? null
                        : d.semanas().stream()
                                .map(x -> x == null ? null : SemanaCosechaResponse.de(x))
                                .toList(),
                d.carencia() == null ? null : RestriccionResponse.de(d.carencia()),
                d.reentrada() == null ? null : RestriccionResponse.de(d.reentrada()),
                d.otrasTemporadas() == null
                        ? null
                        : d.otrasTemporadas().stream()
                                .map(x -> x == null ? null : TemporadaComparadaResponse.de(x))
                                .toList());
    }

    public record SemanaCosechaResponse(LocalDate semana, double primera, double segunda, double tercera) {

        public static SemanaCosechaResponse de(com.agroruta.crop.domain.ResumenSiembra.SemanaCosecha d) {
            return new SemanaCosechaResponse(d.semana(), d.primera(), d.segunda(), d.tercera());
        }
    }

    public record RestriccionResponse(
            String producto, LocalDate aplicada, LocalDate libreDesde, long diasRestantes, int valor) {

        public static RestriccionResponse de(com.agroruta.crop.domain.ResumenSiembra.Restriccion d) {
            return new RestriccionResponse(d.producto(), d.aplicada(), d.libreDesde(), d.diasRestantes(), d.valor());
        }
    }

    public record TemporadaComparadaResponse(
            Long siembraId,
            String cultivo,
            LocalDate fechaSiembra,
            LocalDate fechaFin,
            boolean enCurso,
            double totalKg,
            Double kgPorPlanta,
            boolean mismoCultivo) {

        public static TemporadaComparadaResponse de(com.agroruta.crop.domain.ResumenSiembra.TemporadaComparada d) {
            return new TemporadaComparadaResponse(
                    d.siembraId(),
                    d.cultivo(),
                    d.fechaSiembra(),
                    d.fechaFin(),
                    d.enCurso(),
                    d.totalKg(),
                    d.kgPorPlanta(),
                    d.mismoCultivo());
        }
    }
}

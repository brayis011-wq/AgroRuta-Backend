package com.agroruta.crop.infrastructure.web.dto;

import java.math.BigDecimal;
import java.util.List;

/** Respuesta de la API con la misma forma que CostosSiembra: así un cambio en el dominio no cambia el JSON. */
public record CostosSiembraResponse(
        Long siembraId,
        BigDecimal manoObra,
        int jornales,
        BigDecimal insumos,
        BigDecimal otros,
        BigDecimal costoTotal,
        BigDecimal ingresos,
        double kgTotal,
        double kgConPrecio,
        BigDecimal precioPromedioKg,
        BigDecimal ganancia,
        BigDecimal costoPorKg,
        List<CostoTrabajadorResponse> trabajadores,
        List<CostoMesResponse> meses,
        int fumigacionesSinCosto,
        int cosechasSinPrecio,
        String fuenteIngresos,
        double kgVendidos) {

    public static CostosSiembraResponse de(com.agroruta.crop.domain.CostosSiembra d) {
        return new CostosSiembraResponse(
                d.siembraId(),
                d.manoObra(),
                d.jornales(),
                d.insumos(),
                d.otros(),
                d.costoTotal(),
                d.ingresos(),
                d.kgTotal(),
                d.kgConPrecio(),
                d.precioPromedioKg(),
                d.ganancia(),
                d.costoPorKg(),
                d.trabajadores() == null
                        ? null
                        : d.trabajadores().stream()
                                .map(x -> x == null ? null : CostoTrabajadorResponse.de(x))
                                .toList(),
                d.meses() == null
                        ? null
                        : d.meses().stream()
                                .map(x -> x == null ? null : CostoMesResponse.de(x))
                                .toList(),
                d.fumigacionesSinCosto(),
                d.cosechasSinPrecio(),
                d.fuenteIngresos(),
                d.kgVendidos());
    }

    public record CostoTrabajadorResponse(Long trabajadorId, String nombre, int jornales, BigDecimal valor) {

        public static CostoTrabajadorResponse de(com.agroruta.crop.domain.CostosSiembra.CostoTrabajador d) {
            return new CostoTrabajadorResponse(d.trabajadorId(), d.nombre(), d.jornales(), d.valor());
        }
    }

    public record CostoMesResponse(
            String mes, BigDecimal manoObra, BigDecimal insumos, BigDecimal otros, BigDecimal ingresos) {

        public static CostoMesResponse de(com.agroruta.crop.domain.CostosSiembra.CostoMes d) {
            return new CostoMesResponse(d.mes(), d.manoObra(), d.insumos(), d.otros(), d.ingresos());
        }
    }
}

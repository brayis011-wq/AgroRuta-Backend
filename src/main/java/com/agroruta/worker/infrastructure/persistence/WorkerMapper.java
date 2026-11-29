package com.agroruta.worker.infrastructure.persistence;

import com.agroruta.worker.domain.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Convierte entre objetos de dominio y entidades JPA.
 * Sin dependencias de Spring — es puro Java.
 */
public class WorkerMapper {

    // ── Cargo ─────────────────────────────────────────────────────────────────

    public static Cargo toDomain(CargoEntity e) {
        if (e == null) return null;
        return Cargo.reconstituir()
                .id(e.getId())
                .nombre(e.getNombre())
                .descripcion(e.getDescripcion())
                .valorJornal(e.getValorJornal())
                .activo(e.isActivo())
                .modalidadPago(e.getModalidadPago() != null ? e.getModalidadPago() : ModalidadPago.JORNAL)
                .valorKilo(e.getValorKilo())
                .agricultorId(e.getAgricultorId())
                .build();
    }

    public static CargoEntity toEntity(Cargo d) {
        if (d == null) return null;
        CargoEntity e = new CargoEntity();
        e.setId(d.getId());
        e.setNombre(d.getNombre());
        e.setDescripcion(d.getDescripcion());
        e.setValorJornal(d.getValorJornal());
        e.setActivo(d.isActivo());
        e.setAgricultorId(d.getAgricultorId());
        e.setModalidadPago(d.getModalidadPago() == null ? ModalidadPago.JORNAL : d.getModalidadPago());
        e.setValorKilo(d.getValorKilo());
        return e;
    }

    // ── Labor ─────────────────────────────────────────────────────────────

    public static Labor toDomain(LaborEntity e) {
        if (e == null) return null;
        return Labor.reconstituir()
                .id(e.getId())
                .nombre(e.getNombre())
                .descripcion(e.getDescripcion())
                .activa(e.isActiva())
                .agricultorId(e.getAgricultorId())
                .build();
    }

    public static LaborEntity toEntity(Labor d) {
        if (d == null) return null;
        LaborEntity e = new LaborEntity();
        e.setId(d.getId());
        e.setNombre(d.getNombre());
        e.setDescripcion(d.getDescripcion());
        e.setActiva(d.isActiva());
        e.setAgricultorId(d.getAgricultorId());
        return e;
    }

    // ── Trabajador ────────────────────────────────────────────────────────────

    public static Trabajador toDomain(TrabajadorEntity e) {
        if (e == null) return null;
        return Trabajador.reconstituir()
                .id(e.getId())
                .nombre(e.getNombre())
                .apellido(e.getApellido())
                .cedula(e.getCedula())
                .telefono(e.getTelefono())
                .direccion(e.getDireccion())
                .fechaIngreso(e.getFechaIngreso())
                .estado(e.getEstado())
                .tipoContrato(e.getTipoContrato())
                .cargo(toDomain(e.getCargo()))
                .agricultorId(e.getAgricultorId())
                .usuarioId(e.getUsuarioId())
                .accesoEstado(e.getAccesoEstado())
                .accesoNombre(e.getAccesoNombre())
                .accesoEmail(e.getAccesoEmail())
                .build();
    }

    public static TrabajadorEntity toEntity(Trabajador d) {
        if (d == null) return null;
        TrabajadorEntity e = new TrabajadorEntity();
        e.setId(d.getId());
        e.setNombre(d.getNombre());
        e.setApellido(d.getApellido());
        e.setCedula(d.getCedula());
        e.setTelefono(d.getTelefono());
        e.setDireccion(d.getDireccion());
        e.setFechaIngreso(d.getFechaIngreso());
        e.setEstado(d.getEstado());
        e.setTipoContrato(d.getTipoContrato());
        e.setCargo(toEntity(d.getCargo()));
        e.setAgricultorId(d.getAgricultorId());
        e.setUsuarioId(d.getUsuarioId());
        e.setAccesoEstado(d.getAccesoEstado());
        e.setAccesoNombre(d.getAccesoNombre());
        e.setAccesoEmail(d.getAccesoEmail());
        return e;
    }

    // ── Jornal ────────────────────────────────────────────────────────────────

    public static Jornal toDomain(JornalEntity e) {
        if (e == null) return null;
        return Jornal.reconstituir()
                .id(e.getId())
                .fecha(e.getFecha())
                .trabajador(toDomain(e.getTrabajador()))
                .cultivoId(e.getCultivoId())
                .nombreCultivo(e.getNombreCultivo())
                .actividades(
                        e.getActividades().stream().map(WorkerMapper::toDomain).collect(Collectors.toList()))
                .observaciones(e.getObservaciones())
                .valorJornal(e.getValorJornal())
                .liquidado(e.isLiquidado())
                .kilos(e.getKilos())
                .valorKilo(e.getValorKilo())
                .cosechaId(e.getCosechaId())
                .kilosRecogidos(e.getKilosRecogidos())
                .build();
    }

    public static JornalEntity toEntity(Jornal d) {
        if (d == null) return null;
        JornalEntity e = new JornalEntity();
        e.setId(d.getId());
        e.setFecha(d.getFecha());
        e.setTrabajador(toEntity(d.getTrabajador()));
        e.setCultivoId(d.getCultivoId());
        e.setNombreCultivo(d.getNombreCultivo());
        e.setObservaciones(d.getObservaciones());
        e.setValorJornal(d.getValorJornal());
        e.setLiquidado(d.isLiquidado());
        e.setKilos(d.getKilos());
        e.setValorKilo(d.getValorKilo());
        e.setCosechaId(d.getCosechaId());
        e.setKilosRecogidos(d.getKilosRecogidos());
        List<LaborEntity> actividades =
                d.getActividades().stream().map(WorkerMapper::toEntity).collect(Collectors.toList());
        e.setActividades(actividades);
        return e;
    }

    // ── Nomina ────────────────────────────────────────────────────────────────

    public static Nomina toDomain(NominaEntity e) {
        if (e == null) return null;
        Nomina n = Nomina.reconstituir()
                .id(e.getId())
                .trabajador(toDomain(e.getTrabajador()))
                .periodoInicio(e.getPeriodoInicio())
                .periodoFin(e.getPeriodoFin())
                .jornales(e.getJornales().stream().map(WorkerMapper::toDomain).collect(Collectors.toList()))
                .estado(e.getEstado())
                .fechaGeneracion(e.getFechaGeneracion())
                .observaciones(e.getObservaciones())
                .build();
        n.calcular(); // totales a partir de sus jornales, como siempre
        return n;
    }

    public static NominaEntity toEntity(Nomina d) {
        if (d == null) return null;
        NominaEntity e = new NominaEntity();
        e.setId(d.getId());
        e.setTrabajador(toEntity(d.getTrabajador()));
        e.setPeriodoInicio(d.getPeriodoInicio());
        e.setPeriodoFin(d.getPeriodoFin());
        e.setTotalJornales(d.getTotalJornales());
        e.setValorTotal(d.getValorTotal());
        e.setEstado(d.getEstado());
        e.setFechaGeneracion(d.getFechaGeneracion());
        e.setObservaciones(d.getObservaciones());
        List<JornalEntity> jornales =
                d.getJornales().stream().map(WorkerMapper::toEntity).collect(Collectors.toList());
        e.setJornales(jornales);
        return e;
    }

    // ── Pago ──────────────────────────────────────────────────────────────────

    public static Pago toDomain(PagoEntity e) {
        if (e == null) return null;
        return Pago.reconstituir()
                .id(e.getId())
                .nomina(toDomain(e.getNomina()))
                .fechaPago(e.getFechaPago())
                .monto(e.getMonto())
                .metodoPago(e.getMetodoPago())
                .comprobante(e.getComprobante())
                .observaciones(e.getObservaciones())
                .build();
    }

    public static PagoEntity toEntity(Pago d) {
        if (d == null) return null;
        PagoEntity e = new PagoEntity();
        e.setId(d.getId());
        e.setNomina(toEntity(d.getNomina()));
        e.setFechaPago(d.getFechaPago());
        e.setMonto(d.getMonto());
        e.setMetodoPago(d.getMetodoPago());
        e.setComprobante(d.getComprobante());
        e.setObservaciones(d.getObservaciones());
        return e;
    }
}

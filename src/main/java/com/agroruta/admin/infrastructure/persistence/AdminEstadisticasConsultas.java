package com.agroruta.admin.infrastructure.persistence;

import com.agroruta.crop.domain.EstadoCultivo;
import com.agroruta.worker.domain.EstadoNomina;
import com.agroruta.worker.domain.EstadoTrabajador;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

/**
 * Consultas de solo lectura para el panel de administración. Cruzan tablas de varios módulos, así que
 * van en SQL sobre las tablas y no sobre las entidades JPA de cada módulo.
 * Fincas, lotes y siembras eliminadas (borrado lógico) no cuentan.
 */
public interface AdminEstadisticasConsultas {

    long contarFincas();

    Double sumarHectareas();

    long contarLotes();

    long contarSiembrasActivas(EstadoCultivo finalizado);

    Double sumarCosechaKg();

    long contarTrabajadores(EstadoTrabajador estado);

    long contarNominas(Collection<EstadoNomina> estados);

    BigDecimal sumarPagos();

    // ── Agrupados por agricultor: cada fila es [agricultorId, valor(es)] ──

    List<Object[]> fincasPorAgricultor();

    List<Object[]> trabajadoresPorAgricultor(EstadoTrabajador estado);

    List<Object[]> nominasPorAgricultor();

    List<Object[]> pagosPorAgricultor();
}

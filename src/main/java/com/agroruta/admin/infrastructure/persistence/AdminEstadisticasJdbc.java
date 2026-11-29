package com.agroruta.admin.infrastructure.persistence;

import com.agroruta.crop.domain.EstadoCultivo;
import com.agroruta.worker.domain.EstadoNomina;
import com.agroruta.worker.domain.EstadoTrabajador;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminEstadisticasJdbc implements AdminEstadisticasConsultas {

    private final JdbcTemplate jdbc;

    public AdminEstadisticasJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public long contarFincas() {
        return contar("SELECT COUNT(*) FROM fincas WHERE eliminado_en IS NULL");
    }

    @Override
    public Double sumarHectareas() {
        return jdbc.queryForObject(
                "SELECT COALESCE(SUM(hectareas), 0) FROM fincas WHERE eliminado_en IS NULL", Double.class);
    }

    @Override
    public long contarLotes() {
        return contar("SELECT COUNT(*) FROM lotes WHERE eliminado_en IS NULL");
    }

    @Override
    public long contarSiembrasActivas(EstadoCultivo finalizado) {
        return contar(
                "SELECT COUNT(*) FROM siembras WHERE estado_cultivo <> ? AND eliminado_en IS NULL", finalizado.name());
    }

    @Override
    public Double sumarCosechaKg() {
        return jdbc.queryForObject("SELECT COALESCE(SUM(cantidad_kg), 0) FROM cosechas", Double.class);
    }

    @Override
    public long contarTrabajadores(EstadoTrabajador estado) {
        return contar("SELECT COUNT(*) FROM trabajadores WHERE estado = ?", estado.name());
    }

    @Override
    public long contarNominas(Collection<EstadoNomina> estados) {
        if (estados == null || estados.isEmpty()) return 0;
        String marcas = String.join(", ", Collections.nCopies(estados.size(), "?"));
        return contar(
                "SELECT COUNT(*) FROM nominas WHERE estado IN (" + marcas + ")",
                estados.stream().map(Enum::name).toArray());
    }

    @Override
    public BigDecimal sumarPagos() {
        return jdbc.queryForObject("SELECT SUM(monto) FROM pagos", BigDecimal.class);
    }

    @Override
    public List<Object[]> fincasPorAgricultor() {
        return jdbc.query(
                "SELECT agricultor_id, COUNT(*), COALESCE(SUM(hectareas), 0) FROM fincas "
                        + "WHERE eliminado_en IS NULL GROUP BY agricultor_id",
                AdminEstadisticasJdbc::fila);
    }

    @Override
    public List<Object[]> trabajadoresPorAgricultor(EstadoTrabajador estado) {
        return jdbc.query(
                "SELECT agricultor_id, COUNT(*) FROM trabajadores WHERE estado = ? GROUP BY agricultor_id",
                AdminEstadisticasJdbc::fila,
                estado.name());
    }

    @Override
    public List<Object[]> nominasPorAgricultor() {
        return jdbc.query(
                "SELECT t.agricultor_id, COUNT(*) FROM nominas n "
                        + "JOIN trabajadores t ON t.id = n.trabajador_id GROUP BY t.agricultor_id",
                AdminEstadisticasJdbc::fila);
    }

    @Override
    public List<Object[]> pagosPorAgricultor() {
        return jdbc.query(
                "SELECT t.agricultor_id, SUM(p.monto) FROM pagos p "
                        + "JOIN nominas n ON n.id = p.nomina_id "
                        + "JOIN trabajadores t ON t.id = n.trabajador_id GROUP BY t.agricultor_id",
                AdminEstadisticasJdbc::fila);
    }

    private long contar(String sql, Object... args) {
        Long n = jdbc.queryForObject(sql, Long.class, args);
        return n == null ? 0 : n;
    }

    /** [agricultorId, valor(es)] con el id como Long */
    private static Object[] fila(ResultSet rs, int i) throws SQLException {
        int columnas = rs.getMetaData().getColumnCount();
        Object[] fila = new Object[columnas];
        fila[0] = rs.getLong(1);
        for (int c = 2; c <= columnas; c++) fila[c - 1] = rs.getObject(c);
        return fila;
    }
}

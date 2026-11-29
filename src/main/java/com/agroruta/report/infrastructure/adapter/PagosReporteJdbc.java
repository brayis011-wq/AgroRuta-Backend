package com.agroruta.report.infrastructure.adapter;

import com.agroruta.report.domain.WorkerPayrollDetail;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

/**
 * Las sumas de pagos para el reporte de nómina, en SQL sobre las tablas (pagos → nóminas → trabajadores).
 * Son del reporte: el módulo de trabajadores no tiene por qué conocer sus formas. agricultorId null = todos.
 */
@Repository
public class PagosReporteJdbc {

    private static final String DESDE_PAGOS =
            " FROM pagos p JOIN nominas n ON n.id = p.nomina_id JOIN trabajadores t ON t.id = n.trabajador_id";

    private static final String DETALLE = "SELECT t.id, CONCAT(t.nombre, ' ', t.apellido), COUNT(p.id), SUM(p.monto),"
            + " MIN(n.periodo_inicio), MAX(n.periodo_fin), SUM(n.total_jornales),"
            + " UPPER(CONCAT(SUBSTRING(t.nombre, 1, 1), SUBSTRING(t.apellido, 1, 1)))"
            + DESDE_PAGOS;

    private static final String POR_MES =
            "SELECT YEAR(p.fecha_pago), MONTH(p.fecha_pago), SUM(p.monto), COUNT(p.id)" + DESDE_PAGOS;

    private static final RowMapper<WorkerPayrollDetail> FILA_DETALLE = (rs, i) -> new WorkerPayrollDetail(
            rs.getLong(1),
            rs.getString(2),
            rs.getInt(3),
            rs.getBigDecimal(4),
            fecha(rs.getDate(5)),
            fecha(rs.getDate(6)),
            rs.getInt(7),
            rs.getString(8));

    private final JdbcTemplate jdbc;

    public PagosReporteJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public BigDecimal sumTotalMonto() {
        return jdbc.queryForObject("SELECT SUM(monto) FROM pagos", BigDecimal.class);
    }

    public BigDecimal sumMontoByAgricultorId(Long agricultorId) {
        return jdbc.queryForObject(
                "SELECT SUM(p.monto)" + DESDE_PAGOS + " WHERE t.agricultor_id = ?", BigDecimal.class, agricultorId);
    }

    public List<WorkerPayrollDetail> findDetailPerWorker() {
        return jdbc.query(DETALLE + agrupadoPorTrabajador(), FILA_DETALLE);
    }

    public List<WorkerPayrollDetail> findDetailPerWorkerByAgricultorId(Long agricultorId) {
        return jdbc.query(DETALLE + " WHERE t.agricultor_id = ?" + agrupadoPorTrabajador(), FILA_DETALLE, agricultorId);
    }

    /** Fechas de pago entre desde y hasta, las dos incluidas */
    public BigDecimal sumMontoEnPeriodo(Long agricultorId, LocalDate desde, LocalDate hasta) {
        Filtro f = filtro(agricultorId, desde, hasta);
        return jdbc.queryForObject("SELECT SUM(p.monto)" + DESDE_PAGOS + f.where(), BigDecimal.class, f.args());
    }

    public List<WorkerPayrollDetail> findDetailPerWorkerEnPeriodo(Long agricultorId, LocalDate desde, LocalDate hasta) {
        Filtro f = filtro(agricultorId, desde, hasta);
        return jdbc.query(DETALLE + f.where() + agrupadoPorTrabajador(), FILA_DETALLE, f.args());
    }

    /** [año, mes, total, pagos] de cada mes con pagos entre las dos fechas */
    public List<Object[]> totalesPorMesEntre(Long agricultorId, LocalDate desde, LocalDate hasta) {
        Filtro f = filtro(agricultorId, desde, hasta);
        return jdbc.query(POR_MES + f.where() + agrupadoPorMes(), PagosReporteJdbc::filaMes, f.args());
    }

    /** [año, mes, total, pagos] de cada mes con pagos desde una fecha */
    public List<Object[]> totalesPorMes(Long agricultorId, LocalDate desde) {
        Filtro f = filtro(agricultorId, desde, null);
        return jdbc.query(POR_MES + f.where() + agrupadoPorMes(), PagosReporteJdbc::filaMes, f.args());
    }

    private static String agrupadoPorTrabajador() {
        return " GROUP BY t.id, t.nombre, t.apellido";
    }

    private static String agrupadoPorMes() {
        return " GROUP BY YEAR(p.fecha_pago), MONTH(p.fecha_pago)";
    }

    private static Object[] filaMes(java.sql.ResultSet rs, int i) throws java.sql.SQLException {
        return new Object[] {rs.getInt(1), rs.getInt(2), rs.getBigDecimal(3), rs.getLong(4)};
    }

    private record Filtro(String where, Object[] args) {}

    private static Filtro filtro(Long agricultorId, LocalDate desde, LocalDate hasta) {
        List<String> condiciones = new ArrayList<>();
        List<Object> args = new ArrayList<>();
        if (desde != null) {
            condiciones.add("p.fecha_pago >= ?");
            args.add(Date.valueOf(desde));
        }
        if (hasta != null) {
            condiciones.add("p.fecha_pago <= ?");
            args.add(Date.valueOf(hasta));
        }
        if (agricultorId != null) {
            condiciones.add("t.agricultor_id = ?");
            args.add(agricultorId);
        }
        String where = condiciones.isEmpty() ? "" : " WHERE " + String.join(" AND ", condiciones);
        return new Filtro(where, args.toArray());
    }

    private static LocalDate fecha(Date d) {
        return d == null ? null : d.toLocalDate();
    }
}

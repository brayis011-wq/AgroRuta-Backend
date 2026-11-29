package com.agroruta.report.infrastructure.adapter;

import com.agroruta.report.application.ports.out.CropQueryPort;
import com.agroruta.report.domain.CropDetail;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Las siembras para el reporte de cultivos, en una sola consulta: la siembra, su lote, su finca y los kilos
 * cosechados. Va en SQL sobre las tablas, como los demás reportes: así no depende de las entidades JPA
 * del módulo de cultivos. Las eliminadas también salen (borrado lógico): el historial se conserva.
 */
@Component
public class CropQueryAdapter implements CropQueryPort {

    private static final String SQL = """
            SELECT s.id, s.tipo_cultivo, s.variedad, s.estado_cultivo, s.fecha_siembra, s.fecha_fin, s.eliminado_en,
                   s.lote_id, l.nombre, l.area, l.eliminado_en, f.nombre, f.eliminado_en, c.kg, c.cosechas
            FROM siembras s
            LEFT JOIN lotes l ON l.id = s.lote_id
            LEFT JOIN fincas f ON f.id = l.finca_id
            LEFT JOIN (SELECT siembra_id, SUM(cantidad_kg) AS kg, COUNT(*) AS cosechas
                       FROM cosechas GROUP BY siembra_id) c ON c.siembra_id = s.id
            """;

    private final JdbcTemplate jdbc;
    private final Clock reloj;

    public CropQueryAdapter(JdbcTemplate jdbc, Clock reloj) {
        this.jdbc = jdbc;
        this.reloj = reloj;
    }

    @Override
    public List<CropDetail> getAllCropDetails() {
        return jdbc.query(SQL + " ORDER BY s.id", this::detalle);
    }

    @Override
    public List<CropDetail> getCropDetailsByAgricultor(Long agricultorId) {
        return jdbc.query(SQL + " WHERE f.agricultor_id = ? ORDER BY s.id", this::detalle, agricultorId);
    }

    private CropDetail detalle(ResultSet rs, int fila) throws SQLException {
        String tipo = rs.getString(2);
        String variedad = rs.getString(3);
        LocalDate siembra = fecha(rs.getDate(5));
        boolean eliminada = rs.getTimestamp(7) != null || rs.getTimestamp(11) != null || rs.getTimestamp(13) != null;
        long loteId = rs.getLong(8);
        double area = rs.getDouble(10);
        boolean sinArea = rs.wasNull();
        double kg = rs.getDouble(14);
        boolean sinCosechas = rs.wasNull();
        return new CropDetail(
                rs.getLong(1),
                // "Café · Castillo"; las siembras antiguas solo tienen la variedad
                (tipo == null || tipo.isBlank()) ? variedad : tipo + " · " + variedad,
                rs.getString(4),
                siembra,
                siembra == null ? 0 : ChronoUnit.DAYS.between(siembra, LocalDate.now(reloj)),
                sinCosechas ? null : kg,
                rs.getInt(15),
                tipo,
                rs.getString(9),
                rs.getString(12),
                eliminada,
                loteId == 0 ? null : loteId,
                sinArea ? null : area,
                fecha(rs.getDate(6)));
    }

    private static LocalDate fecha(Date d) {
        return d == null ? null : d.toLocalDate();
    }
}

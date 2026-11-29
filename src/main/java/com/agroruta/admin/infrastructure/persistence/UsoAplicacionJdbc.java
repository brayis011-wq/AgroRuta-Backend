package com.agroruta.admin.infrastructure.persistence;

import com.agroruta.admin.application.ports.out.UsoAplicacionPort;
import com.agroruta.admin.domain.UsoAplicacion;
import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Uso de la aplicación, en SQL de solo lectura sobre varias tablas (como las estadísticas del panel). */
@Repository
public class UsoAplicacionJdbc implements UsoAplicacionPort {

    /** Módulo → (tabla, columna de fecha). Lo que se anota con su fecha en cada pantalla */
    private static final Map<String, String[]> MODULOS = new LinkedHashMap<>();

    static {
        MODULOS.put("JORNALES", new String[] {"jornales", "fecha"});
        MODULOS.put("COSECHAS", new String[] {"cosechas", "fecha"});
        MODULOS.put("FUMIGACIONES", new String[] {"fumigaciones", "fecha"});
        MODULOS.put("ACTIVIDADES", new String[] {"actividades_cultivo", "fecha"});
        MODULOS.put("VENTAS", new String[] {"ventas", "fecha"});
        MODULOS.put("GASTOS", new String[] {"gastos_finca", "fecha"});
        MODULOS.put("PAGOS", new String[] {"pagos", "fecha_pago"});
        MODULOS.put("DIAGNOSTICOS", new String[] {"diagnosticos_plaga", "creado_en"});
    }

    private final JdbcTemplate jdbc;

    public UsoAplicacionJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<UsoAplicacion.Semana> personasPorSemana(LocalDate desde) {
        // Se agrupa en Java por lunes: así no depende de cómo cuenta las semanas MySQL o TiDB
        Map<LocalDate, java.util.Set<Long>> porSemana = new TreeMap<>();
        jdbc.query(
                "SELECT usuario_id, dia FROM actividad_diaria WHERE dia >= ?",
                rs -> {
                    LocalDate dia = rs.getDate(2).toLocalDate();
                    LocalDate lunes = dia.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                    porSemana
                            .computeIfAbsent(lunes, k -> new java.util.HashSet<>())
                            .add(rs.getLong(1));
                },
                Date.valueOf(desde));
        List<UsoAplicacion.Semana> semanas = new ArrayList<>();
        porSemana.forEach((lunes, personas) -> semanas.add(new UsoAplicacion.Semana(lunes, personas.size())));
        return semanas;
    }

    @Override
    public List<UsoAplicacion.Registros> registrosPorModulo(LocalDate desde) {
        List<UsoAplicacion.Registros> lista = new ArrayList<>();
        for (var m : MODULOS.entrySet()) {
            String tabla = m.getValue()[0], columna = m.getValue()[1];
            Long n = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM " + tabla + " WHERE " + columna + " >= ?", Long.class, Date.valueOf(desde));
            lista.add(new UsoAplicacion.Registros(m.getKey(), n == null ? 0 : n));
        }
        return lista;
    }

    @Override
    public List<UsoAplicacion.Inactivo> agricultoresSinActividad(LocalDate desde) {
        return jdbc.query(
                "SELECT u.id, u.nombre, u.email, MAX(a.dia) AS ultimo FROM usuarios u "
                        + "LEFT JOIN actividad_diaria a ON a.usuario_id = u.id "
                        + "WHERE u.rol = 'Agricultor' AND u.activo = 1 "
                        + "GROUP BY u.id, u.nombre, u.email "
                        + "HAVING MAX(a.dia) IS NULL OR MAX(a.dia) < ? "
                        + "ORDER BY ultimo IS NOT NULL, ultimo, u.nombre",
                (rs, i) -> new UsoAplicacion.Inactivo(
                        rs.getLong(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getDate(4) == null ? null : rs.getDate(4).toLocalDate()),
                Date.valueOf(desde));
    }
}

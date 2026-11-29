package com.agroruta.admin.infrastructure.persistence;

import com.agroruta.admin.application.ports.out.BitacoraRepository;
import com.agroruta.admin.domain.RegistroBitacora;
import com.agroruta.shared.util.Pagina;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class BitacoraJdbc implements BitacoraRepository {

    private static final RowMapper<RegistroBitacora> FILA = (rs, i) -> new RegistroBitacora(
            rs.getLong("id"),
            rs.getObject("usuario_id") == null ? null : rs.getLong("usuario_id"),
            rs.getString("usuario_nombre"),
            rs.getString("accion"),
            rs.getString("detalle"),
            rs.getTimestamp("creado_en").toLocalDateTime());

    private final JdbcTemplate jdbc;

    public BitacoraJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void guardar(RegistroBitacora r) {
        jdbc.update(
                "INSERT INTO bitacora (usuario_id, usuario_nombre, accion, detalle, creado_en) VALUES (?, ?, ?, ?, ?)",
                r.usuarioId(),
                r.usuarioNombre(),
                r.accion(),
                r.detalle(),
                Timestamp.valueOf(r.creadoEn()));
    }

    @Override
    public Pagina<RegistroBitacora> pagina(String accion, int pagina, int tamano) {
        String donde = accion == null ? "" : " WHERE accion = ?";
        List<Object> args = new ArrayList<>();
        if (accion != null) args.add(accion);
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM bitacora" + donde, Long.class, args.toArray());
        List<Object> conPagina = new ArrayList<>(args);
        conPagina.add(tamano);
        conPagina.add((long) pagina * tamano);
        List<RegistroBitacora> filas = jdbc.query(
                "SELECT * FROM bitacora" + donde + " ORDER BY creado_en DESC, id DESC LIMIT ? OFFSET ?",
                FILA,
                conPagina.toArray());
        long t = total == null ? 0 : total;
        return new Pagina<>(filas, pagina, tamano, t, (int) Math.ceil((double) t / tamano));
    }

    @Override
    public List<String> acciones() {
        return jdbc.queryForList("SELECT DISTINCT accion FROM bitacora ORDER BY accion", String.class);
    }
}

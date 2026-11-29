package com.agroruta.user.infrastructure.persistence;

import com.agroruta.user.application.ports.out.ActividadRepository;
import java.sql.Date;
import java.time.LocalDate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ActividadDiariaJdbc implements ActividadRepository {

    private final JdbcTemplate jdbc;

    public ActividadDiariaJdbc(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void anotar(Long usuarioId, LocalDate dia) {
        jdbc.update(
                "INSERT IGNORE INTO actividad_diaria (usuario_id, dia) VALUES (?, ?)", usuarioId, Date.valueOf(dia));
    }
}

package com.agroruta.admin.infrastructure.adapter;

import com.agroruta.admin.application.ports.out.ServidorPort;
import com.agroruta.admin.domain.EstadoSistema;
import java.lang.management.ManagementFactory;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** La base de datos (última migración), la máquina (arranque y memoria) y si el correo está configurado. */
@Component
public class ServidorAdapter implements ServidorPort {

    private static final long MB = 1024L * 1024L;

    private final JdbcTemplate jdbc;
    private final boolean correo;

    public ServidorAdapter(
            JdbcTemplate jdbc,
            @Value("${correo.gmail.client-id:}") String clientId,
            @Value("${correo.gmail.refresh-token:}") String refreshToken,
            @Value("${correo.remitente:}") String remitente) {
        this.jdbc = jdbc;
        this.correo = !clientId.isBlank() && !refreshToken.isBlank() && !remitente.isBlank();
    }

    @Override
    public EstadoSistema.Servidor servidor() {
        Runtime rt = Runtime.getRuntime();
        return new EstadoSistema.Servidor(
                versionBaseDatos(),
                Instant.ofEpochMilli(ManagementFactory.getRuntimeMXBean().getStartTime()),
                (rt.totalMemory() - rt.freeMemory()) / MB,
                rt.maxMemory() / MB);
    }

    @Override
    public boolean correoConfigurado() {
        return correo;
    }

    private String versionBaseDatos() {
        try {
            return jdbc
                    .queryForList(
                            "SELECT version FROM flyway_schema_history WHERE success = 1 AND version IS NOT NULL "
                                    + "ORDER BY installed_rank DESC LIMIT 1",
                            String.class)
                    .stream()
                    .findFirst()
                    .orElse(null);
        } catch (RuntimeException e) {
            return null;
        }
    }
}

package com.agroruta.crop.infrastructure.persistence;

import com.agroruta.crop.application.ports.out.AjustesDiagnosticoRepository;
import com.agroruta.crop.domain.LimitesDiagnostico;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** Guarda los límites en ajustes_sistema, una clave por valor. */
@Repository
public class AjustesDiagnosticoJdbc implements AjustesDiagnosticoRepository {

    static final String POR_PERSONA = "diagnostico.max-por-dia";
    static final String TOTAL = "diagnostico.max-total-dia";

    private final JdbcTemplate jdbc;
    private final Clock reloj;

    public AjustesDiagnosticoJdbc(JdbcTemplate jdbc, Clock reloj) {
        this.jdbc = jdbc;
        this.reloj = reloj;
    }

    @Override
    public Optional<LimitesDiagnostico> guardados() {
        Map<String, String> valores = new HashMap<>();
        jdbc.query(
                "SELECT clave, valor FROM ajustes_sistema WHERE clave IN (?, ?)",
                rs -> {
                    valores.put(rs.getString(1), rs.getString(2));
                },
                POR_PERSONA,
                TOTAL);
        if (!valores.containsKey(POR_PERSONA) || !valores.containsKey(TOTAL)) return Optional.empty();
        try {
            return Optional.of(new LimitesDiagnostico(
                    Integer.parseInt(valores.get(POR_PERSONA)), Integer.parseInt(valores.get(TOTAL))));
        } catch (RuntimeException e) {
            return Optional.empty(); // un valor dañado no deja sin diagnóstico: rigen los del servidor
        }
    }

    @Override
    public void guardar(LimitesDiagnostico limites) {
        Timestamp ahora = Timestamp.valueOf(LocalDateTime.now(reloj));
        Map<String, Integer> valores = new LinkedHashMap<>();
        valores.put(POR_PERSONA, limites.porPersona());
        valores.put(TOTAL, limites.totalDia());
        for (var par : valores.entrySet()) {
            int cambiadas = jdbc.update(
                    "UPDATE ajustes_sistema SET valor = ?, actualizado_en = ? WHERE clave = ?",
                    String.valueOf(par.getValue()),
                    ahora,
                    par.getKey());
            if (cambiadas == 0) {
                jdbc.update(
                        "INSERT INTO ajustes_sistema (clave, valor, actualizado_en) VALUES (?, ?, ?)",
                        par.getKey(),
                        String.valueOf(par.getValue()),
                        ahora);
            }
        }
    }
}

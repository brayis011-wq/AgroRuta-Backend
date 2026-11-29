package com.agroruta.user.application;

import com.agroruta.shared.exception.BusinessException;
import com.agroruta.shared.exception.ErrorCode;
import com.agroruta.user.application.ports.in.IntentosLoginUseCase;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Frena la fuerza bruta en el inicio de sesión: después de 10 contraseñas equivocadas seguidas
 * para el mismo correo, ese correo queda bloqueado 15 minutos. Se guarda en memoria (si el
 * servidor se reinicia, los contadores vuelven a cero), suficiente para una sola instancia.
 */
@Component
public class IntentosLogin implements IntentosLoginUseCase {

    static final int MAX_FALLOS = 10;
    static final Duration BLOQUEO = Duration.ofMinutes(15);
    private static final int LIMPIAR_DESDE = 10_000;

    private final Map<String, Registro> registros = new ConcurrentHashMap<>();
    private final Clock reloj;

    public IntentosLogin(Clock reloj) {
        this.reloj = reloj;
    }

    /** Lanza 429 si el correo está bloqueado por demasiados intentos. */
    public void exigirNoBloqueado(String email) {
        Registro r = registros.get(clave(email));
        if (r == null || r.bloqueadoHasta == null) return;
        Instant ahora = reloj.instant();
        if (ahora.isBefore(r.bloqueadoHasta)) {
            long minutos = Math.max(1, Duration.between(ahora, r.bloqueadoHasta).toMinutes() + 1);
            throw new BusinessException(
                    ErrorCode.TOO_MANY_ATTEMPTS,
                    "Demasiados intentos fallidos. Espera " + minutos + " minutos e inténtalo de nuevo.");
        }
        registros.remove(clave(email));
    }

    /** Suma un fallo; al llegar a MAX_FALLOS, bloquea el correo. Devuelve true si este fallo lo bloqueó. */
    public boolean registrarFallo(String email) {
        Instant ahora = reloj.instant();
        if (registros.size() > LIMPIAR_DESDE) {
            registros.values().removeIf(r -> r.vencido(ahora));
        }
        Registro r = registros.compute(clave(email), (k, anterior) -> {
            Registro nuevo = (anterior == null || anterior.vencido(ahora)) ? new Registro(ahora) : anterior;
            nuevo.fallos++;
            if (nuevo.fallos >= MAX_FALLOS && nuevo.bloqueadoHasta == null) {
                nuevo.bloqueadoHasta = ahora.plus(BLOQUEO);
                nuevo.recienBloqueado = true;
            } else {
                nuevo.recienBloqueado = false;
            }
            return nuevo;
        });
        return r.recienBloqueado;
    }

    /** Inicio de sesión correcto: se olvidan los fallos. */
    public void limpiar(String email) {
        registros.remove(clave(email));
    }

    /** Los correos que siguen bloqueados ahora mismo (para que el administrador los desbloquee) */
    @Override
    public java.util.List<com.agroruta.user.domain.BloqueoLogin> bloqueados() {
        Instant ahora = reloj.instant();
        return registros.entrySet().stream()
                .filter(e -> e.getValue().bloqueadoHasta != null && ahora.isBefore(e.getValue().bloqueadoHasta))
                .map(e -> new com.agroruta.user.domain.BloqueoLogin(
                        e.getKey(), e.getValue().fallos, e.getValue().bloqueadoHasta))
                .sorted(java.util.Comparator.comparing(com.agroruta.user.domain.BloqueoLogin::hasta))
                .toList();
    }

    private static String clave(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private static final class Registro {
        private final Instant primero;
        private int fallos;
        private Instant bloqueadoHasta;
        private boolean recienBloqueado;

        private Registro(Instant primero) {
            this.primero = primero;
        }

        /** Los fallos viejos (más de 15 min) ya no cuentan. */
        private boolean vencido(Instant ahora) {
            Instant fin = bloqueadoHasta != null ? bloqueadoHasta : primero.plus(BLOQUEO);
            return !ahora.isBefore(fin);
        }
    }
}

package com.agroruta.user.application;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.agroruta.shared.exception.BusinessException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class IntentosLoginTest {

    /** Reloj que se puede adelantar a mano */
    static final class RelojMovible extends Clock {
        Instant ahora = Instant.parse("2026-11-05T12:00:00Z");

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return ahora;
        }

        void adelantar(Duration d) {
            ahora = ahora.plus(d);
        }
    }

    private final RelojMovible reloj = new RelojMovible();
    private final IntentosLogin intentos = new IntentosLogin(reloj);

    private void fallar(String email, int veces) {
        for (int i = 0; i < veces; i++) intentos.registrarFallo(email);
    }

    @Test
    @DisplayName("nueve fallos no bloquean, el décimo sí")
    void bloqueaAlDecimo() {
        fallar("ana@x.com", IntentosLogin.MAX_FALLOS - 1);
        assertDoesNotThrow(() -> intentos.exigirNoBloqueado("ana@x.com"));

        intentos.registrarFallo("ana@x.com");
        assertThrows(BusinessException.class, () -> intentos.exigirNoBloqueado("ana@x.com"));
    }

    @Test
    @DisplayName("registrarFallo avisa solo en el intento que bloquea (para mandar un único correo)")
    void avisaAlBloquear() {
        for (int i = 1; i < IntentosLogin.MAX_FALLOS; i++) {
            org.junit.jupiter.api.Assertions.assertFalse(intentos.registrarFallo("ana@x.com"));
        }
        org.junit.jupiter.api.Assertions.assertTrue(intentos.registrarFallo("ana@x.com"));
        org.junit.jupiter.api.Assertions.assertFalse(intentos.registrarFallo("ana@x.com"));
    }

    @Test
    @DisplayName("el bloqueo no distingue mayúsculas ni espacios en el correo")
    void mismaClaveSinMayusculas() {
        fallar("Ana@X.com ", IntentosLogin.MAX_FALLOS);
        assertThrows(BusinessException.class, () -> intentos.exigirNoBloqueado("ana@x.com"));
    }

    @Test
    @DisplayName("después de 15 minutos se puede volver a intentar")
    void seDesbloqueaConElTiempo() {
        fallar("ana@x.com", IntentosLogin.MAX_FALLOS);
        reloj.adelantar(Duration.ofMinutes(15));
        assertDoesNotThrow(() -> intentos.exigirNoBloqueado("ana@x.com"));
    }

    @Test
    @DisplayName("los fallos viejos ya no cuentan")
    void fallosViejosNoCuentan() {
        fallar("ana@x.com", IntentosLogin.MAX_FALLOS - 1);
        reloj.adelantar(Duration.ofMinutes(16));
        intentos.registrarFallo("ana@x.com");
        assertDoesNotThrow(() -> intentos.exigirNoBloqueado("ana@x.com"));
    }

    @Test
    @DisplayName("un inicio de sesión correcto borra los fallos")
    void limpiarBorraLosFallos() {
        fallar("ana@x.com", IntentosLogin.MAX_FALLOS - 1);
        intentos.limpiar("ana@x.com");
        intentos.registrarFallo("ana@x.com");
        assertDoesNotThrow(() -> intentos.exigirNoBloqueado("ana@x.com"));
    }

    @Test
    @DisplayName("bloquear un correo no afecta a otro")
    void correosIndependientes() {
        fallar("ana@x.com", IntentosLogin.MAX_FALLOS);
        assertDoesNotThrow(() -> intentos.exigirNoBloqueado("luis@x.com"));
    }

    @Test
    @DisplayName("el administrador ve los correos bloqueados y al desbloquear se puede volver a entrar")
    void listaYDesbloquea() {
        fallar("Ana@x.com", IntentosLogin.MAX_FALLOS);
        fallar("beto@x.com", 3);

        var bloqueados = intentos.bloqueados();
        assertEquals(1, bloqueados.size());
        assertEquals("ana@x.com", bloqueados.get(0).email());
        assertEquals(IntentosLogin.MAX_FALLOS, bloqueados.get(0).fallos());

        intentos.limpiar("ana@x.com");
        assertTrue(intentos.bloqueados().isEmpty());
        assertDoesNotThrow(() -> intentos.exigirNoBloqueado("ana@x.com"));

        fallar("ana@x.com", IntentosLogin.MAX_FALLOS);
        reloj.adelantar(IntentosLogin.BLOQUEO.plusSeconds(1));
        assertTrue(intentos.bloqueados().isEmpty(), "ya venció el bloqueo");
    }
}

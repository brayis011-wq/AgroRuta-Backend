package com.agroruta.integracion;

import static org.assertj.core.api.Assertions.assertThat;

import com.agroruta.admin.application.ports.out.BitacoraRepository;
import com.agroruta.admin.application.ports.out.ServidorPort;
import com.agroruta.admin.application.ports.out.UsoAplicacionPort;
import com.agroruta.admin.domain.RegistroBitacora;
import com.agroruta.admin.domain.UsoAplicacion;
import com.agroruta.crop.application.ports.out.AjustesDiagnosticoRepository;
import com.agroruta.crop.domain.LimitesDiagnostico;
import com.agroruta.user.application.ports.out.ActividadRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

/** Las consultas de las herramientas del administrador contra MySQL real (y la migración V25). */
@Transactional
class HerramientasAdminConBaseRealTest extends ConBaseReal {

    private static final LocalDate LUNES = LocalDate.of(2026, 11, 23);

    @Autowired
    private BitacoraRepository bitacora;

    @Autowired
    private AjustesDiagnosticoRepository ajustes;

    @Autowired
    private ActividadRepository actividad;

    @Autowired
    private UsoAplicacionPort uso;

    @Autowired
    private ServidorPort servidor;

    private long agricultor(String nombre) {
        return insertar(
                "INSERT INTO usuarios (activo, email, creado_en, nombre, password, rol) VALUES (1, ?, ?, ?, 'x', 'Agricultor')",
                nombre + "-" + System.nanoTime() + "@agroruta.test",
                LocalDateTime.now(),
                nombre);
    }

    @Test
    void laBitacoraGuardaPaginaYFiltraPorAccion() {
        LocalDateTime t = LocalDateTime.of(2026, 11, 28, 9, 0);
        bitacora.guardar(RegistroBitacora.nueva(1L, "Carolina", "USUARIO_ROL", "Cambió el rol", t));
        bitacora.guardar(RegistroBitacora.nueva(1L, "Carolina", "COPIA_CREADA", "Copia x", t.plusMinutes(1)));
        bitacora.guardar(RegistroBitacora.nueva(1L, "Carolina", "USUARIO_ROL", "Otro cambio", t.plusMinutes(2)));

        var roles = bitacora.pagina("USUARIO_ROL", 0, 20);
        assertThat(roles.total()).isGreaterThanOrEqualTo(2);
        assertThat(roles.contenido().get(0).detalle()).isEqualTo("Otro cambio");
        assertThat(bitacora.pagina(null, 0, 1).contenido()).hasSize(1);
        assertThat(bitacora.acciones()).contains("USUARIO_ROL", "COPIA_CREADA");
    }

    @Test
    void losLimitesDelDiagnosticoSeGuardanYSeCambian() {
        jdbc.update("DELETE FROM ajustes_sistema WHERE clave LIKE 'diagnostico.%'");
        assertThat(ajustes.guardados()).isEmpty();

        ajustes.guardar(new LimitesDiagnostico(4, 80));
        assertThat(ajustes.guardados()).contains(new LimitesDiagnostico(4, 80));

        ajustes.guardar(new LimitesDiagnostico(6, 90));
        assertThat(ajustes.guardados()).contains(new LimitesDiagnostico(6, 90));
    }

    @Test
    void elUsoCuentaPersonasPorSemanaYEncuentraAgricultoresSinActividad() {
        long ana = agricultor("Ana");
        long beto = agricultor("Beto");
        actividad.anotar(ana, LUNES.plusDays(1));
        actividad.anotar(ana, LUNES.plusDays(1)); // el mismo día no se repite
        actividad.anotar(ana, LUNES.plusDays(3));
        actividad.anotar(beto, LUNES.minusDays(60));

        Integer filas =
                jdbc.queryForObject("SELECT COUNT(*) FROM actividad_diaria WHERE usuario_id = ?", Integer.class, ana);
        assertThat(filas).isEqualTo(2);

        var semana = uso.personasPorSemana(LUNES).stream()
                .filter(s -> s.inicio().equals(LUNES))
                .findFirst()
                .orElseThrow();
        assertThat(semana.personas()).isGreaterThanOrEqualTo(1);

        var inactivos = uso.agricultoresSinActividad(LUNES.minusDays(30));
        assertThat(inactivos)
                .extracting(UsoAplicacion.Inactivo::id)
                .contains(beto)
                .doesNotContain(ana);
        assertThat(inactivos.stream()
                        .filter(i -> i.id() == beto)
                        .findFirst()
                        .orElseThrow()
                        .ultimoUso())
                .isEqualTo(LUNES.minusDays(60));

        assertThat(uso.registrosPorModulo(LUNES.minusDays(30)))
                .extracting(UsoAplicacion.Registros::modulo)
                .containsExactly(
                        "JORNALES",
                        "COSECHAS",
                        "FUMIGACIONES",
                        "ACTIVIDADES",
                        "VENTAS",
                        "GASTOS",
                        "PAGOS",
                        "DIAGNOSTICOS");
    }

    @Test
    void elServidorDiceLaUltimaMigracion() {
        assertThat(servidor.servidor().versionBaseDatos()).isEqualTo("25");
        assertThat(servidor.servidor().memoriaMaximaMb()).isPositive();
    }
}

package com.agroruta.integracion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.agroruta.shared.security.ConsultaPropiedad;
import com.agroruta.shared.security.Recurso;
import com.agroruta.worker.application.ports.out.JornalRepository;
import com.agroruta.worker.application.ports.out.TrabajadorRepository;
import com.agroruta.worker.domain.ResumenJornalesInicio;
import com.agroruta.worker.domain.Trabajador;
import com.agroruta.worker.infrastructure.persistence.JpaPagoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;

/**
 * Las consultas escritas a mano (JPQL y SQL) y las reglas únicas, contra MySQL de verdad.
 * Cada prueba corre en una transacción que se deshace al terminar.
 */
@Transactional
class ConsultasConBaseRealTest extends ConBaseReal {

    private static final LocalDate DIA = LocalDate.of(2026, 11, 10);

    @Autowired
    private ConsultaPropiedad consultaPropiedad;

    @Autowired
    private com.agroruta.crop.infrastructure.persistence.JpaCosechaRepository cosechas;

    @Autowired
    private com.agroruta.report.application.ports.out.CropQueryPort cultivosDelReporte;

    @Autowired
    private com.agroruta.report.infrastructure.adapter.PagosReporteJdbc pagosDelReporte;

    @Autowired
    private JpaPagoRepository pagos;

    @Autowired
    private TrabajadorRepository trabajadores;

    @Autowired
    private JornalRepository jornales;

    private long ana; // agricultora dueña de todo
    private long beto; // otro agricultor, sin nada
    private long siembra;
    private long cargo;
    private long trabajador;
    private final Map<Recurso, Long> ids = new EnumMap<>(Recurso.class);

    @BeforeEach
    void datos() {
        ana = usuario("ana");
        beto = usuario("beto");

        long finca = insertar(
                "INSERT INTO fincas (agricultor_id, creado_en, hectareas, nombre, ubicacion) VALUES (?, ?, 3, 'El Triunfo', 'Subia')",
                ana,
                LocalDateTime.now());
        long lote = insertar(
                "INSERT INTO lotes (area, estado, finca_id, nombre) VALUES (1.5, 'EN_CULTIVO', ?, 'Lote A')", finca);
        siembra = insertar(
                "INSERT INTO siembras (cantidad_plantas, estado_cultivo, fecha_siembra, lote_id, variedad) VALUES (100, 'PRODUCCION', ?, ?, 'Bola roja')",
                DIA.minusDays(60),
                lote);
        long cosecha = cosecha(DIA, "PRIMERA", 12.5);
        long fumigacion = insertar(
                "INSERT INTO fumigaciones (area_aplicada, dosis, fecha, producto, siembra_id, unidad_medida) VALUES (1, 2, ?, 'Mancozeb', ?, 'KG')",
                DIA.minusDays(20),
                siembra);
        long actividad = insertar(
                "INSERT INTO actividades_cultivo (descripcion, fecha, siembra_id, tipo) VALUES ('Riego', ?, ?, 'RIEGO')",
                DIA,
                siembra);

        long labor =
                insertar("INSERT INTO actividades (activa, nombre, agricultor_id) VALUES (1, 'Recolectar', ?)", ana);
        cargo = insertar(
                "INSERT INTO cargos (activo, nombre, valor_jornal, agricultor_id) VALUES (1, 'Recolector', 50000, ?)",
                ana);
        trabajador = trabajador("1.052.334-120", ana);
        long jornal = insertar(
                "INSERT INTO jornales (cultivo_id, fecha, liquidado, valor_jornal, trabajador_id) VALUES (?, ?, 0, 50000, ?)",
                siembra,
                DIA,
                trabajador);
        long nomina = nomina("PAGADA");
        long pago = pago(nomina, DIA, "100000.00");

        ids.put(Recurso.FINCA, finca);
        ids.put(Recurso.LOTE, lote);
        ids.put(Recurso.SIEMBRA, siembra);
        ids.put(Recurso.COSECHA, cosecha);
        ids.put(Recurso.FUMIGACION, fumigacion);
        ids.put(Recurso.ACTIVIDAD_CULTIVO, actividad);
        ids.put(Recurso.LABOR, labor);
        ids.put(Recurso.TRABAJADOR, trabajador);
        ids.put(Recurso.CARGO, cargo);
        ids.put(Recurso.JORNAL, jornal);
        ids.put(Recurso.NOMINA, nomina);
        ids.put(Recurso.PAGO, pago);
        ids.put(
                Recurso.GASTO_FINCA,
                insertar(
                        "INSERT INTO gastos_finca (finca_id, fecha, categoria, descripcion, monto, creado_en) VALUES (?, ?, 'TRANSPORTE', 'Flete', 80000, ?)",
                        finca,
                        DIA,
                        LocalDateTime.now()));
        ids.put(
                Recurso.VENTA,
                insertar(
                        "INSERT INTO ventas (agricultor_id, siembra_id, comprador, fecha, producto, total, creado_en) VALUES (?, ?, 'Cooperativa', ?, 'Fríjol', 300000, ?)",
                        ana,
                        siembra,
                        DIA,
                        LocalDateTime.now()));
        ids.put(
                Recurso.ACTIVIDAD_PROGRAMADA,
                insertar(
                        "INSERT INTO actividades_programadas (siembra_id, tipo, cada_dias, desde, creado_en) VALUES (?, 'DESHIERBE', 30, ?, ?)",
                        siembra,
                        DIA,
                        LocalDateTime.now()));
        long insumo = jdbc.queryForObject("SELECT MIN(id) FROM insumos_agricolas", Long.class);
        ids.put(
                Recurso.MOVIMIENTO_INVENTARIO,
                insertar(
                        "INSERT INTO movimientos_inventario (agricultor_id, agricultural_input_id, tipo, cantidad, fecha, creado_en) VALUES (?, ?, 'COMPRA', 1000, ?, ?)",
                        ana,
                        insumo,
                        DIA,
                        LocalDateTime.now()));
    }

    // ── propiedad ───────────────────────────────────────────────────────────

    @Test
    void cadaRecursoEsDeSuDuenoYDeNadieMas() {
        for (Recurso recurso : Recurso.values()) {
            Long id = ids.get(recurso);
            assertTrue(consultaPropiedad.esDueno(recurso, id, ana), recurso + " es de Ana");
            assertFalse(consultaPropiedad.esDueno(recurso, id, beto), recurso + " no es de Beto");
            assertFalse(
                    consultaPropiedad.esDueno(recurso, 999_999_999L, ana), recurso + " que no existe no es de nadie");
        }
    }

    // ── reportes ────────────────────────────────────────────────────────────

    @Test
    void elReporteDeCultivosSumaKilosYCuentaCosechas() {
        cosecha(DIA, "SEGUNDA", 7.5);
        cosecha(DIA.plusDays(1), "PRIMERA", 5);

        List<com.agroruta.report.domain.CropDetail> deAna = cultivosDelReporte.getCropDetailsByAgricultor(ana);

        assertEquals(1, deAna.size());
        var detalle = deAna.get(0);
        assertEquals(siembra, detalle.siembraId());
        assertEquals(25.0, detalle.totalKgCosechado(), 0.0001);
        assertEquals(3, detalle.totalCosechas());
        assertEquals("Bola roja", detalle.variedad(), "sin cultivo anotado sale solo la variedad");
        assertFalse(detalle.eliminada());
        assertTrue(cultivosDelReporte.getCropDetailsByAgricultor(beto).isEmpty(), "Beto no tiene siembras");
        assertTrue(
                cultivosDelReporte.getAllCropDetails().stream().anyMatch(d -> d.siembraId() == siembra),
                "sin agricultor (Administrador) salen todas");
    }

    @Test
    void elReporteDeCultivosMarcaLasSiembrasDeUnLoteEliminado() {
        jdbc.update(
                "UPDATE lotes SET eliminado_en = ? WHERE id = (SELECT lote_id FROM siembras WHERE id = ?)",
                LocalDateTime.now(),
                siembra);

        var detalle = cultivosDelReporte.getCropDetailsByAgricultor(ana).get(0);

        assertTrue(detalle.eliminada(), "sigue en el reporte, marcada como eliminada");
        assertEquals(1, detalle.totalCosechas(), "con su historial de cosechas");
    }

    @Test
    void elReporteDeNominaSumaYDetallaLosPagos() {
        pago(nomina("PAGADA"), DIA.plusDays(2), "50000.50");
        pago(nomina("PAGADA"), DIA.minusMonths(1), "30000.00");

        assertEquals(0, new BigDecimal("180000.50").compareTo(pagosDelReporte.sumMontoByAgricultorId(ana)));
        assertEquals(null, pagosDelReporte.sumMontoByAgricultorId(beto));
        assertEquals(
                0, new BigDecimal("150000.50").compareTo(pagosDelReporte.sumMontoEnPeriodo(ana, DIA, DIA.plusDays(5))));
        var porTrabajador = pagosDelReporte.findDetailPerWorkerEnPeriodo(ana, null, null);
        assertEquals(1, porTrabajador.size());
        assertEquals(trabajador, porTrabajador.get(0).workerId());
        assertEquals(3, porTrabajador.get(0).totalPagos(), "el pago de los datos de partida y los dos nuevos");
        assertEquals("Luis Herrera", porTrabajador.get(0).workerName());
        assertEquals("LH", porTrabajador.get(0).workerInitials());
        assertEquals(6, porTrabajador.get(0).totalJornales(), "tres nóminas de dos jornales");
        assertEquals(
                2,
                pagosDelReporte
                        .totalesPorMesEntre(ana, DIA.minusMonths(1).withDayOfMonth(1), DIA.plusDays(5))
                        .size());
        assertTrue(pagosDelReporte.findDetailPerWorker().stream().anyMatch(d -> d.workerId() == trabajador));
    }

    @Test
    void totalesPorMesAgrupaLosPagosDelAgricultor() {
        pago(nomina("PAGADA"), DIA.plusDays(2), "50000.50");
        pago(nomina("PAGADA"), DIA.minusMonths(1), "30000.00");

        List<Object[]> meses = pagos.totalesPorMes(ana, DIA.minusMonths(1).withDayOfMonth(1));

        assertEquals(2, meses.size(), "octubre y noviembre");
        Object[] noviembre = meses.stream()
                .filter(f -> ((Number) f[1]).intValue() == 11)
                .findFirst()
                .orElseThrow();
        assertEquals(2026, ((Number) noviembre[0]).intValue());
        assertEquals(0, new BigDecimal("150000.50").compareTo((BigDecimal) noviembre[2]));
        assertEquals(2L, ((Number) noviembre[3]).longValue());
        assertEquals(1, pagos.totalesPorMes(ana, DIA.withDayOfMonth(1)).size(), "desde noviembre, solo noviembre");
        assertTrue(pagos.totalesPorMes(beto, DIA.minusMonths(1)).isEmpty(), "Beto no ha pagado nada");
    }

    @Test
    void elReporteDeNominaPorPeriodoSoloCuentaLosPagosDeEsasFechas() {
        pago(nomina("PAGADA"), DIA.plusDays(2), "50000.50");
        pago(nomina("PAGADA"), DIA.minusMonths(1), "30000.00");
        LocalDate desde = DIA.withDayOfMonth(1);
        LocalDate hasta = DIA.withDayOfMonth(DIA.lengthOfMonth());

        assertEquals(
                0,
                new BigDecimal("150000.50").compareTo(pagosDelReporte.sumMontoEnPeriodo(ana, desde, hasta)),
                "el pago del montaje y el de este mes");
        assertEquals(
                0,
                new BigDecimal("180000.50")
                        .compareTo(pagosDelReporte.sumMontoEnPeriodo(ana, DIA.minusMonths(2), hasta)));
        assertEquals(
                2,
                pagosDelReporte
                        .findDetailPerWorkerEnPeriodo(ana, desde, hasta)
                        .get(0)
                        .totalPagos());
        assertEquals(1, pagosDelReporte.totalesPorMesEntre(ana, desde, hasta).size(), "solo el mes del periodo");
        assertTrue(
                pagosDelReporte.findDetailPerWorkerEnPeriodo(beto, desde, hasta).isEmpty(), "Beto no ha pagado nada");
        assertTrue(
                pagosDelReporte.findDetailPerWorkerEnPeriodo(null, desde, hasta).size() >= 1,
                "sin agricultor (Administrador) salen todos");
    }

    @Test
    void elDetalleDeNominaTraeLasInicialesDelNombreYDelApellido() {
        jdbc.update(
                "UPDATE trabajadores SET nombre = 'luis eduardo', apellido = 'herrera díaz' WHERE id = ?", trabajador);

        var detalle = pagosDelReporte.findDetailPerWorkerByAgricultorId(ana);

        assertEquals(1, detalle.size());
        assertEquals("LH", detalle.get(0).workerInitials());
        assertEquals("luis eduardo herrera díaz", detalle.get(0).workerName());
    }

    // ── jornales del inicio ─────────────────────────────────────────────────

    @Test
    void elResumenDelInicioCuentaLosDosMesesYQuienTrabajoHoy() {
        jornal(trabajador, DIA.minusDays(7)); // 3 nov: mes en curso
        jornal(trabajador, LocalDate.of(2026, 10, 20)); // octubre
        jornal(trabajador, LocalDate.of(2026, 10, 1)); // octubre, primer día
        jornal(trabajador, LocalDate.of(2026, 9, 30)); // septiembre: fuera
        jornal(trabajador, DIA.plusDays(2)); // después de hoy: fuera
        long inactivo = insertar(
                "INSERT INTO trabajadores (apellido, cedula, estado, fecha_ingreso, nombre, tipo_contrato, cargo_id, agricultor_id) VALUES ('Rojas', '77', 'INACTIVO', ?, 'Eva', 'JORNAL', ?, ?)",
                DIA,
                cargo,
                ana);
        jornal(inactivo, DIA); // ya no trabaja: no cuenta
        long cargoDeBeto = insertar(
                "INSERT INTO cargos (activo, nombre, valor_jornal, agricultor_id) VALUES (1, 'Recolector', 60000, ?)",
                beto);
        long deBeto = insertar(
                "INSERT INTO trabajadores (apellido, cedula, estado, fecha_ingreso, nombre, tipo_contrato, cargo_id, agricultor_id) VALUES ('Mora', '88', 'ACTIVO', ?, 'Leo', 'JORNAL', ?, ?)",
                DIA,
                cargoDeBeto,
                beto);
        jornal(deBeto, DIA);

        ResumenJornalesInicio r = jornales.resumenInicio(ana, DIA);

        assertEquals(2, r.mesActual(), "10 y 3 de noviembre");
        assertEquals(2, r.mesAnterior(), "20 y 1 de octubre");
        assertEquals(List.of(trabajador), r.trabajadoresHoy());

        ResumenJornalesInicio todos = jornales.resumenInicio(null, DIA);
        // Otras pruebas pueden dejar datos en la misma base: sin filtro de dueño solo se exige lo de aquí
        assertTrue(todos.mesActual() >= 3, "el administrador ve también el de Beto");
        assertTrue(todos.trabajadoresHoy().containsAll(List.of(trabajador, deBeto)));
        assertFalse(todos.trabajadoresHoy().contains(inactivo));

        ResumenJornalesInicio vacio = jornales.resumenInicio(beto, LocalDate.of(2026, 8, 15));
        assertEquals(0, vacio.mesActual());
        assertEquals(0, vacio.mesAnterior());
        assertTrue(vacio.trabajadoresHoy().isEmpty());
    }

    // ── cédula ──────────────────────────────────────────────────────────────

    @Test
    void laMismaCedulaPuedeEstarConDosAgricultoresPeroNoDosVecesConUno() {
        long cargoDeBeto = insertar(
                "INSERT INTO cargos (activo, nombre, valor_jornal, agricultor_id) VALUES (1, 'Recolector', 60000, ?)",
                beto);
        insertar(
                "INSERT INTO trabajadores (apellido, cedula, estado, fecha_ingreso, nombre, tipo_contrato, cargo_id, agricultor_id) VALUES ('Herrera', '1.052.334-120', 'ACTIVO', ?, 'Luis', 'JORNAL', ?, ?)",
                DIA,
                cargoDeBeto,
                beto);

        List<Trabajador> conEsaCedula = trabajadores.buscarPorCedulaNormalizada("1052334120");
        assertEquals(2, conEsaCedula.size(), "la búsqueda ignora puntos y guiones y trae los dos registros");
        assertTrue(trabajadores.existePorCedulaYAgricultor("1.052.334-120", ana));
        assertFalse(trabajadores.existePorCedulaYAgricultor("1.052.334-120", 999_999_999L));

        assertThrows(DuplicateKeyException.class, () -> trabajador("1.052.334-120", ana));
    }

    // ── cosechas ────────────────────────────────────────────────────────────

    @Test
    void elMismoDiaCabeUnaCosechaPorCalidad() {
        cosecha(DIA, "SEGUNDA", 7.5);
        cosecha(DIA, "TERCERA", 2);

        assertTrue(cosechas.existsByFechaAndSiembraIdAndCalidad(
                DIA, siembra, com.agroruta.crop.domain.CalidadCosecha.SEGUNDA));
        assertThrows(DuplicateKeyException.class, () -> cosecha(DIA, "PRIMERA", 1));
    }

    @Test
    void unaCosechaNoPuedeApuntarAUnaSiembraQueNoExiste() {
        assertThrows(
                DataIntegrityViolationException.class,
                () -> insertar(
                        "INSERT INTO cosechas (calidad, cantidad_kg, fecha, siembra_id) VALUES ('PRIMERA', 1, ?, 999999999)",
                        DIA));
    }

    @Test
    void elPrecioSeGuardaConDosDecimales() {
        long id = insertar(
                "INSERT INTO cosechas (calidad, cantidad_kg, fecha, siembra_id, precio_kg) VALUES ('TERCERA', 1, ?, ?, 2500.555)",
                DIA.plusDays(5),
                siembra);

        assertEquals(
                new BigDecimal("2500.56"), cosechas.findById(id).orElseThrow().getPrecioKg());
    }

    // ── apoyo ───────────────────────────────────────────────────────────────

    private long usuario(String nombre) {
        return insertar(
                "INSERT INTO usuarios (activo, email, creado_en, nombre, password, rol) VALUES (1, ?, ?, ?, 'sin-clave', 'Agricultor')",
                nombre + "-" + System.nanoTime() + "@agroruta.test",
                LocalDateTime.now(),
                nombre);
    }

    private long cosecha(LocalDate fecha, String calidad, double kg) {
        return insertar(
                "INSERT INTO cosechas (calidad, cantidad_kg, fecha, siembra_id) VALUES (?, ?, ?, ?)",
                calidad,
                kg,
                fecha,
                siembra);
    }

    private long trabajador(String cedula, long agricultor) {
        return insertar(
                "INSERT INTO trabajadores (apellido, cedula, estado, fecha_ingreso, nombre, tipo_contrato, cargo_id, agricultor_id) VALUES ('Herrera', ?, 'ACTIVO', ?, 'Luis', 'JORNAL', ?, ?)",
                cedula,
                DIA,
                cargo,
                agricultor);
    }

    private long jornal(long trabajadorId, LocalDate fecha) {
        return insertar(
                "INSERT INTO jornales (cultivo_id, fecha, liquidado, valor_jornal, trabajador_id) VALUES (?, ?, 0, 50000, ?)",
                siembra,
                fecha,
                trabajadorId);
    }

    private long nomina(String estado) {
        return insertar(
                "INSERT INTO nominas (estado, fecha_generacion, periodo_fin, periodo_inicio, total_jornales, valor_total, trabajador_id) VALUES (?, ?, ?, ?, 2, 100000, ?)",
                estado,
                DIA,
                DIA,
                DIA.minusDays(7),
                trabajador);
    }

    private long pago(long nomina, LocalDate fecha, String monto) {
        return insertar(
                "INSERT INTO pagos (fecha_pago, metodo_pago, monto, nomina_id) VALUES (?, 'EFECTIVO', ?, ?)",
                fecha,
                new BigDecimal(monto),
                nomina);
    }
}

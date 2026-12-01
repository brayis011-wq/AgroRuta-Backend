package com.agroruta.worker.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.agroruta.shared.exception.BusinessException;
import com.agroruta.shared.exception.EstadoInvalidoException;
import com.agroruta.shared.exception.ResourceNotFoundException;
import com.agroruta.worker.application.ports.out.CultivoPort;
import com.agroruta.worker.application.ports.out.JornalRepository;
import com.agroruta.worker.application.ports.out.LaborRepository;
import com.agroruta.worker.application.ports.out.NominaRepository;
import com.agroruta.worker.application.ports.out.TrabajadorRepository;
import com.agroruta.worker.domain.*;
import com.agroruta.worker.domain.CultivoInfo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias - JornalService")
class JornalServiceTest {

    @Mock
    private JornalRepository jornalRepository;

    @Mock
    private TrabajadorRepository trabajadorRepository;

    @Mock
    private LaborRepository laborRepository;

    @Mock
    private CultivoPort cultivoPort;

    @Mock
    private NominaRepository nominaRepository;

    @org.mockito.Spy
    java.time.Clock reloj = new com.agroruta.shared.prueba.RelojDePrueba();

    @InjectMocks
    private JornalService jornalService;

    private ConsultaJornalesService consulta;

    private Cargo cargoBase;
    private Trabajador trabajadorActivo;
    private Trabajador trabajadorInactivo;
    private Labor actividad1;
    private Labor actividad2;
    private Jornal jornalBase;
    private LocalDate fecha;

    @BeforeEach
    void setUp() {
        consulta = new ConsultaJornalesService(jornalRepository, trabajadorRepository, cultivoPort, reloj);
        cargoBase = new Cargo(1L, "Operario", "Cargo base", new BigDecimal("80000"), true);

        trabajadorActivo = new Trabajador(
                1L,
                "Carlos",
                "Pérez",
                "123456",
                "3001234567",
                "Calle 1",
                LocalDate.of(2022, 1, 10),
                TipoContrato.JORNAL,
                cargoBase);

        trabajadorInactivo = new Trabajador(
                2L,
                "Ana",
                "Gómez",
                "654321",
                "3009876543",
                "Calle 2",
                LocalDate.of(2021, 3, 5),
                TipoContrato.JORNAL,
                cargoBase);
        trabajadorInactivo.desactivar();

        actividad1 = new Labor(1L, "Siembra", "Desc siembra");
        actividad2 = new Labor(2L, "Fumigación", "Desc fumigación");

        fecha = LocalDate.of(2024, 6, 15);

        jornalBase = new Jornal(1L, fecha, trabajadorActivo, 10L, "Cultivo A", "Sin observaciones");

        // El cultivo 10 existe y está en una finca del mismo agricultor (7) que el trabajador
        ReflectionTestUtils.setField(trabajadorActivo, "agricultorId", 7L);
        lenient().when(cultivoPort.buscar(10L)).thenReturn(Optional.of(cultivo(7L, "PRODUCCION")));
    }

    private static CultivoInfo cultivo(Long agricultorId, String estado) {
        return new CultivoInfo(10L, agricultorId, 3L, "La Esperanza", 4L, "Lote 2", "Uchuva", "Colombia", estado);
    }

    // ── validación del cultivo ────────────────────────────────────────────

    @Test
    @DisplayName("registrarJornal guarda el nombre real del cultivo e ignora el que envía el cliente")
    void registrarJornal_usaNombreRealDelCultivo() {
        when(trabajadorRepository.buscarPorId(1L)).thenReturn(Optional.of(trabajadorActivo));
        when(jornalRepository.guardar(any(Jornal.class))).thenAnswer(inv -> inv.getArgument(0));

        Jornal resultado = jornalService.registrarJornal(1L, 10L, "cualquier cosa", fecha, List.of(), "Obs");

        assertEquals("Lote 2 · La Esperanza", resultado.getNombreCultivo());
    }

    @Test
    @DisplayName("registrarJornal rechaza un cultivo que no existe")
    void registrarJornal_cultivoInexistente_debeLanzar404() {
        when(trabajadorRepository.buscarPorId(1L)).thenReturn(Optional.of(trabajadorActivo));
        when(cultivoPort.buscar(555L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> jornalService.registrarJornal(1L, 555L, null, fecha, List.of(), null));
        verifyNoInteractions(jornalRepository);
    }

    @Test
    @DisplayName("registrarJornal rechaza un cultivo de otro agricultor")
    void registrarJornal_cultivoAjeno_debeLanzarBusinessException() {
        when(trabajadorRepository.buscarPorId(1L)).thenReturn(Optional.of(trabajadorActivo));
        when(cultivoPort.buscar(10L)).thenReturn(Optional.of(cultivo(8L, "PRODUCCION")));

        assertThrows(
                BusinessException.class, () -> jornalService.registrarJornal(1L, 10L, null, fecha, List.of(), null));
        verifyNoInteractions(jornalRepository);
    }

    @Test
    @DisplayName("registrarJornal rechaza un cultivo finalizado")
    void registrarJornal_cultivoFinalizado_debeLanzarBusinessException() {
        when(trabajadorRepository.buscarPorId(1L)).thenReturn(Optional.of(trabajadorActivo));
        when(cultivoPort.buscar(10L)).thenReturn(Optional.of(cultivo(7L, "FINALIZADO")));

        BusinessException ex = assertThrows(
                BusinessException.class, () -> jornalService.registrarJornal(1L, 10L, null, fecha, List.of(), null));
        assertTrue(ex.getMessage().contains("finalizado"));
    }

    @Test
    @DisplayName("cultivosDisponibles delega en el puerto de cultivos")
    void cultivosDisponibles_delegaEnPuerto() {
        when(cultivoPort.activosDelAgricultor(7L)).thenReturn(List.of(cultivo(7L, "CRECIMIENTO")));

        assertEquals(1, consulta.cultivosDisponibles(7L).size());
    }

    // ── registrarJornal ───────────────────────────────────────────────────

    @Test
    @DisplayName("registrarJornal debe crear jornal con actividades y retornarlo guardado")
    void registrarJornal_datosValidos_debeCrearYGuardar() {
        when(trabajadorRepository.buscarPorId(1L)).thenReturn(Optional.of(trabajadorActivo));
        when(laborRepository.buscarPorId(1L)).thenReturn(Optional.of(actividad1));
        when(laborRepository.buscarPorId(2L)).thenReturn(Optional.of(actividad2));
        when(jornalRepository.guardar(any(Jornal.class))).thenReturn(jornalBase);

        Jornal resultado =
                jornalService.registrarJornal(1L, 10L, "Cultivo A", fecha, List.of(1L, 2L), "Sin observaciones");

        assertNotNull(resultado);
        verify(jornalRepository).guardar(any(Jornal.class));
    }

    @Test
    @DisplayName("registrarJornal debe asignar valorJornal desde el cargo del trabajador")
    void registrarJornal_debeAsignarValorJornalDesdeCargo() {
        when(trabajadorRepository.buscarPorId(1L)).thenReturn(Optional.of(trabajadorActivo));
        when(jornalRepository.guardar(any(Jornal.class))).thenAnswer(inv -> inv.getArgument(0));

        Jornal resultado = jornalService.registrarJornal(1L, 10L, "Cultivo A", fecha, List.of(), "Obs");

        assertEquals(new BigDecimal("80000"), resultado.getValorJornal());
    }

    @Test
    @DisplayName("registrarJornal debe lanzar ResourceNotFoundException cuando el trabajador no existe")
    void registrarJornal_trabajadorInexistente_debeLanzarResourceNotFoundException() {
        when(trabajadorRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> jornalService.registrarJornal(99L, 10L, "Cultivo A", fecha, List.of(), "Obs"));

        assertTrue(ex.getMessage().contains("99"));
        verifyNoInteractions(jornalRepository);
    }

    @Test
    @DisplayName("registrarJornal debe lanzar EstadoInvalidoException cuando el trabajador no está activo")
    void registrarJornal_trabajadorInactivo_debeLanzarIllegalStateException() {
        when(trabajadorRepository.buscarPorId(2L)).thenReturn(Optional.of(trabajadorInactivo));

        EstadoInvalidoException ex = assertThrows(
                EstadoInvalidoException.class,
                () -> jornalService.registrarJornal(2L, 10L, "Cultivo A", fecha, List.of(), "Obs"));

        assertTrue(ex.getMessage().contains("Ana Gómez"));
        verifyNoInteractions(jornalRepository);
    }

    @Test
    @DisplayName("registrarJornal debe lanzar ResourceNotFoundException cuando una actividad no existe")
    void registrarJornal_actividadInexistente_debeLanzarResourceNotFoundException() {
        when(trabajadorRepository.buscarPorId(1L)).thenReturn(Optional.of(trabajadorActivo));
        when(laborRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> jornalService.registrarJornal(1L, 10L, "Cultivo A", fecha, List.of(99L), "Obs"));

        assertTrue(ex.getMessage().contains("99"));
        verifyNoInteractions(jornalRepository);
    }

    @Test
    @DisplayName("registrarJornal sin actividades debe guardar jornal con lista vacía")
    void registrarJornal_sinActividades_debeGuardarJornalVacio() {
        when(trabajadorRepository.buscarPorId(1L)).thenReturn(Optional.of(trabajadorActivo));
        when(jornalRepository.guardar(any(Jornal.class))).thenAnswer(inv -> inv.getArgument(0));

        Jornal resultado = jornalService.registrarJornal(1L, 10L, "Cultivo A", fecha, List.of(), "Obs");

        assertTrue(resultado.getActividades().isEmpty());
        verify(jornalRepository).guardar(any(Jornal.class));
    }

    // ── agregarActividad ──────────────────────────────────────────────────

    @Test
    @DisplayName("agregarActividad debe agregar la actividad al jornal y guardarlo")
    void agregarActividad_datosValidos_debeAgregarYGuardar() {
        when(jornalRepository.buscarPorId(1L)).thenReturn(Optional.of(jornalBase));
        when(laborRepository.buscarPorId(1L)).thenReturn(Optional.of(actividad1));
        when(jornalRepository.guardar(any(Jornal.class))).thenReturn(jornalBase);

        Jornal resultado = jornalService.agregarActividad(1L, 1L);

        assertNotNull(resultado);
        verify(jornalRepository).guardar(jornalBase);
    }

    @Test
    @DisplayName("agregarActividad debe lanzar ResourceNotFoundException cuando el jornal no existe")
    void agregarActividad_jornalInexistente_debeLanzarResourceNotFoundException() {
        when(jornalRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> jornalService.agregarActividad(99L, 1L));

        assertTrue(ex.getMessage().contains("99"));
        verifyNoInteractions(laborRepository);
    }

    @Test
    @DisplayName("agregarActividad debe lanzar ResourceNotFoundException cuando la actividad no existe")
    void agregarActividad_actividadInexistente_debeLanzarResourceNotFoundException() {
        when(jornalRepository.buscarPorId(1L)).thenReturn(Optional.of(jornalBase));
        when(laborRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> jornalService.agregarActividad(1L, 99L));

        assertTrue(ex.getMessage().contains("99"));
        verify(jornalRepository, never()).guardar(any());
    }

    @Test
    @DisplayName("agregarActividad debe lanzar EstadoInvalidoException cuando el jornal está liquidado")
    void agregarActividad_jornalLiquidado_debeLanzarIllegalStateException() {
        jornalBase.marcarComoLiquidado();
        when(jornalRepository.buscarPorId(1L)).thenReturn(Optional.of(jornalBase));
        when(laborRepository.buscarPorId(1L)).thenReturn(Optional.of(actividad1));

        assertThrows(EstadoInvalidoException.class, () -> jornalService.agregarActividad(1L, 1L));

        verify(jornalRepository, never()).guardar(any());
    }

    // ── removerActividad ──────────────────────────────────────────────────

    @Test
    @DisplayName("removerActividad debe quitar la actividad del jornal y guardarlo")
    void removerActividad_datosValidos_debeRemoverYGuardar() {
        jornalBase.agregarActividad(actividad1);
        when(jornalRepository.buscarPorId(1L)).thenReturn(Optional.of(jornalBase));
        when(laborRepository.buscarPorId(1L)).thenReturn(Optional.of(actividad1));
        when(jornalRepository.guardar(any(Jornal.class))).thenReturn(jornalBase);

        Jornal resultado = jornalService.removerActividad(1L, 1L);

        assertNotNull(resultado);
        verify(jornalRepository).guardar(jornalBase);
    }

    @Test
    @DisplayName("removerActividad debe lanzar ResourceNotFoundException cuando el jornal no existe")
    void removerActividad_jornalInexistente_debeLanzarResourceNotFoundException() {
        when(jornalRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> jornalService.removerActividad(99L, 1L));

        assertTrue(ex.getMessage().contains("99"));
        verifyNoInteractions(laborRepository);
    }

    @Test
    @DisplayName("removerActividad debe lanzar ResourceNotFoundException cuando la actividad no existe")
    void removerActividad_actividadInexistente_debeLanzarResourceNotFoundException() {
        when(jornalRepository.buscarPorId(1L)).thenReturn(Optional.of(jornalBase));
        when(laborRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex =
                assertThrows(ResourceNotFoundException.class, () -> jornalService.removerActividad(1L, 99L));

        assertTrue(ex.getMessage().contains("99"));
        verify(jornalRepository, never()).guardar(any());
    }

    @Test
    @DisplayName("removerActividad debe lanzar EstadoInvalidoException cuando el jornal está liquidado")
    void removerActividad_jornalLiquidado_debeLanzarIllegalStateException() {
        jornalBase.agregarActividad(actividad1);
        jornalBase.marcarComoLiquidado();
        when(jornalRepository.buscarPorId(1L)).thenReturn(Optional.of(jornalBase));
        when(laborRepository.buscarPorId(1L)).thenReturn(Optional.of(actividad1));

        assertThrows(EstadoInvalidoException.class, () -> jornalService.removerActividad(1L, 1L));

        verify(jornalRepository, never()).guardar(any());
    }

    // ── buscarPorId ───────────────────────────────────────────────────────

    @Test
    @DisplayName("buscarPorId debe retornar el jornal cuando el id existe")
    void buscarPorId_idExiste_debeRetornarJornal() {
        when(jornalRepository.buscarPorId(1L)).thenReturn(Optional.of(jornalBase));

        Jornal resultado = consulta.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    @DisplayName("buscarPorId debe lanzar ResourceNotFoundException cuando el id no existe")
    void buscarPorId_idInexistente_debeLanzarResourceNotFoundException() {
        when(jornalRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class, () -> consulta.buscarPorId(99L));

        assertTrue(ex.getMessage().contains("99"));
    }

    // ── listarPorTrabajador ───────────────────────────────────────────────

    @Test
    @DisplayName("listarPorTrabajador debe retornar los jornales del trabajador")
    void listarPorTrabajador_debeRetornarLista() {
        when(jornalRepository.buscarPorTrabajador(1L)).thenReturn(List.of(jornalBase));

        List<Jornal> resultado = consulta.listarPorTrabajador(1L);

        assertEquals(1, resultado.size());
        verify(jornalRepository).buscarPorTrabajador(1L);
    }

    @Test
    @DisplayName("listarPorTrabajador debe retornar lista vacía cuando no hay jornales")
    void listarPorTrabajador_sinJornales_debeRetornarListaVacia() {
        when(jornalRepository.buscarPorTrabajador(1L)).thenReturn(List.of());

        assertTrue(consulta.listarPorTrabajador(1L).isEmpty());
    }

    // ── listarPorTrabajadorYPeriodo ───────────────────────────────────────

    @Test
    @DisplayName("listarPorTrabajadorYPeriodo debe retornar jornales en el rango de fechas")
    void listarPorTrabajadorYPeriodo_debeRetornarLista() {
        LocalDate inicio = LocalDate.of(2024, 6, 1);
        LocalDate fin = LocalDate.of(2024, 6, 30);
        when(jornalRepository.buscarPorTrabajadorYPeriodo(1L, inicio, fin)).thenReturn(List.of(jornalBase));

        List<Jornal> resultado = consulta.listarPorTrabajadorYPeriodo(1L, inicio, fin);

        assertEquals(1, resultado.size());
        verify(jornalRepository).buscarPorTrabajadorYPeriodo(1L, inicio, fin);
    }

    @Test
    @DisplayName("listarPorTrabajadorYPeriodo debe retornar lista vacía cuando no hay jornales en el periodo")
    void listarPorTrabajadorYPeriodo_sinJornales_debeRetornarListaVacia() {
        LocalDate inicio = LocalDate.of(2024, 1, 1);
        LocalDate fin = LocalDate.of(2024, 1, 31);
        when(jornalRepository.buscarPorTrabajadorYPeriodo(1L, inicio, fin)).thenReturn(List.of());

        assertTrue(consulta.listarPorTrabajadorYPeriodo(1L, inicio, fin).isEmpty());
    }

    // ── listarPorCultivo ──────────────────────────────────────────────────

    @Test
    @DisplayName("listarPorCultivo debe retornar los jornales del cultivo")
    void listarPorCultivo_debeRetornarLista() {
        when(jornalRepository.buscarPorCultivo(10L)).thenReturn(List.of(jornalBase));

        List<Jornal> resultado = consulta.listarPorCultivo(10L);

        assertEquals(1, resultado.size());
        verify(jornalRepository).buscarPorCultivo(10L);
    }

    @Test
    @DisplayName("listarPorCultivo debe retornar lista vacía cuando no hay jornales")
    void listarPorCultivo_sinJornales_debeRetornarListaVacia() {
        when(jornalRepository.buscarPorCultivo(10L)).thenReturn(List.of());

        assertTrue(consulta.listarPorCultivo(10L).isEmpty());
    }

    // ── listarPorCultivoYPeriodo ──────────────────────────────────────────

    @Test
    @DisplayName("listarPorCultivoYPeriodo debe retornar jornales en el rango de fechas")
    void listarPorCultivoYPeriodo_debeRetornarLista() {
        LocalDate inicio = LocalDate.of(2024, 6, 1);
        LocalDate fin = LocalDate.of(2024, 6, 30);
        when(jornalRepository.buscarPorCultivoYPeriodo(10L, inicio, fin)).thenReturn(List.of(jornalBase));

        List<Jornal> resultado = consulta.listarPorCultivoYPeriodo(10L, inicio, fin);

        assertEquals(1, resultado.size());
        verify(jornalRepository).buscarPorCultivoYPeriodo(10L, inicio, fin);
    }

    @Test
    @DisplayName("listarPorCultivoYPeriodo debe retornar lista vacía cuando no hay jornales en el periodo")
    void listarPorCultivoYPeriodo_sinJornales_debeRetornarListaVacia() {
        LocalDate inicio = LocalDate.of(2024, 1, 1);
        LocalDate fin = LocalDate.of(2024, 1, 31);
        when(jornalRepository.buscarPorCultivoYPeriodo(10L, inicio, fin)).thenReturn(List.of());

        assertTrue(consulta.listarPorCultivoYPeriodo(10L, inicio, fin).isEmpty());
    }

    @Test
    @DisplayName("resumenInicio usa la fecha pedida")
    void resumenInicio_conFecha() {
        com.agroruta.worker.domain.ResumenJornalesInicio r =
                new com.agroruta.worker.domain.ResumenJornalesInicio(3, 4, List.of(1L));
        when(jornalRepository.resumenInicio(7L, fecha)).thenReturn(r);

        assertSame(r, consulta.resumenInicio(7L, fecha));
    }

    @Test
    @DisplayName("resumenInicio sin fecha usa el día de hoy en Colombia")
    void resumenInicio_sinFecha() {
        consulta.resumenInicio(7L, null);

        verify(jornalRepository).resumenInicio(7L, LocalDate.now(java.time.ZoneId.of("America/Bogota")));
    }
}

package com.agroruta.worker.infrastructure.web;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

import com.agroruta.shared.exception.BusinessException;
import com.agroruta.shared.exception.ErrorCode;
import com.agroruta.shared.exception.EstadoInvalidoException;
import com.agroruta.shared.exception.ResourceNotFoundException;
import com.agroruta.user.domain.Rol;
import com.agroruta.user.domain.Usuario;
import com.agroruta.user.infrastructure.security.CustomUserDetails;
import com.agroruta.worker.application.ports.in.ConsultarJornalesUseCase;
import com.agroruta.worker.application.ports.in.RegistrarJornalUseCase;
import com.agroruta.worker.domain.Cargo;
import com.agroruta.worker.domain.CultivoInfo;
import com.agroruta.worker.domain.Jornal;
import com.agroruta.worker.domain.Labor;
import com.agroruta.worker.domain.TipoContrato;
import com.agroruta.worker.domain.Trabajador;
import com.agroruta.worker.infrastructure.web.dto.JornalRequest;
import com.agroruta.worker.infrastructure.web.dto.JornalResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
@DisplayName("JornalController - Pruebas Unitarias")
class JornalControllerTest {

    @Mock
    private RegistrarJornalUseCase registro;

    @Mock
    private ConsultarJornalesUseCase consulta;

    @InjectMocks
    private JornalController jornalController;

    private Jornal jornalBase;
    private Trabajador trabajadorBase;
    private Cargo cargoBase;
    private final LocalDate FECHA = LocalDate.of(2025, 1, 15);

    @BeforeEach
    void setUp() {
        cargoBase = new Cargo(1L, "Operario", "Cargo operario", new BigDecimal("80000"), true);

        trabajadorBase = new Trabajador(
                1L,
                "Juan",
                "Pérez",
                "123456789",
                "3001234567",
                "Calle 1",
                LocalDate.of(2020, 1, 1),
                TipoContrato.JORNAL,
                cargoBase);

        jornalBase = new Jornal(1L, FECHA, trabajadorBase, 10L, "Maíz", "Sin observaciones");
    }

    private Authentication auth(Long id, Rol rol) {
        CustomUserDetails d = new CustomUserDetails(new Usuario(id, "Nombre", "a@a.com", "pw", rol));
        return new UsernamePasswordAuthenticationToken(d, null, d.getAuthorities());
    }

    private JornalRequest request() {
        JornalRequest req = new JornalRequest();
        req.trabajadorId = 1L;
        req.cultivoId = 10L;
        req.nombreCultivo = "Maíz";
        req.fecha = FECHA;
        req.actividadIds = List.of(1L, 2L);
        req.observaciones = "Sin observaciones";
        return req;
    }

    // ══════════════════════════════════════════════════════════════════════
    //  POST - registrar
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("registrar()")
    class Registrar {

        @Test
        @DisplayName("Debe retornar 201 con el jornal registrado")
        void debeRetornar201AlRegistrar() {
            when(registro.registrarJornal(
                            eq(1L),
                            eq(10L),
                            eq("Maíz"),
                            eq(FECHA),
                            eq(List.of(1L, 2L)),
                            eq("Sin observaciones"),
                            isNull()))
                    .thenReturn(jornalBase);

            ResponseEntity<JornalResponse> response = jornalController.registrar(request());

            assertEquals(HttpStatus.CREATED, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(1L, response.getBody().id);
            assertEquals(FECHA, response.getBody().fecha);
            assertEquals(10L, response.getBody().cultivoId);
            assertEquals("Maíz", response.getBody().nombreCultivo);
            assertEquals(new BigDecimal("80000"), response.getBody().valorJornal);
            assertFalse(response.getBody().liquidado);
            verify(registro, times(1))
                    .registrarJornal(
                            eq(1L),
                            eq(10L),
                            eq("Maíz"),
                            eq(FECHA),
                            eq(List.of(1L, 2L)),
                            eq("Sin observaciones"),
                            isNull());
        }

        @Test
        @DisplayName("Debe propagar ResourceNotFoundException si el trabajador no existe")
        void debePropaglarExcepcionSiTrabajadorNoExiste() {
            when(registro.registrarJornal(any(), any(), any(), any(), any(), any(), any()))
                    .thenThrow(new ResourceNotFoundException("Trabajador", 99L));

            ResourceNotFoundException ex =
                    assertThrows(ResourceNotFoundException.class, () -> jornalController.registrar(request()));

            assertTrue(ex.getMessage().contains("99"));
            verify(registro, times(1)).registrarJornal(any(), any(), any(), any(), any(), any(), any());
        }

        @Test
        @DisplayName("Debe propagar BusinessException si el jornal viola una regla de negocio")
        void debePropaglarExcepcionPorReglaNegocio() {
            when(registro.registrarJornal(any(), any(), any(), any(), any(), any(), any()))
                    .thenThrow(new BusinessException(
                            ErrorCode.BUSINESS_RULE_VIOLATION, "El trabajador ya tiene un jornal en esa fecha"));

            BusinessException ex = assertThrows(BusinessException.class, () -> jornalController.registrar(request()));

            assertEquals(ErrorCode.BUSINESS_RULE_VIOLATION, ex.getErrorCode());
            verify(registro, times(1)).registrarJornal(any(), any(), any(), any(), any(), any(), any());
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  GET /{id} - buscarPorId
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("buscarPorId()")
    class BuscarPorId {

        @Test
        @DisplayName("Debe retornar 200 con el jornal cuando el id existe")
        void debeRetornar200SiIdExiste() {
            when(consulta.buscarPorId(1L)).thenReturn(jornalBase);

            ResponseEntity<JornalResponse> response = jornalController.buscarPorId(1L);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(1L, response.getBody().id);
            assertEquals(FECHA, response.getBody().fecha);
            assertEquals("Sin observaciones", response.getBody().observaciones);
            verify(consulta, times(1)).buscarPorId(1L);
        }

        @Test
        @DisplayName("Debe propagar ResourceNotFoundException si el id no existe")
        void debePropaglarExcepcionSiIdNoExiste() {
            when(consulta.buscarPorId(99L)).thenThrow(new ResourceNotFoundException("Jornal", 99L));

            ResourceNotFoundException ex =
                    assertThrows(ResourceNotFoundException.class, () -> jornalController.buscarPorId(99L));

            assertTrue(ex.getMessage().contains("99"));
            verify(consulta, times(1)).buscarPorId(99L);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  GET /trabajador/{trabajadorId} - porTrabajador
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("porTrabajador()")
    class PorTrabajador {

        @Test
        @DisplayName("Debe retornar 200 con todos los jornales del trabajador sin filtro de fechas")
        void debeRetornar200SinFiltroFechas() {
            when(consulta.listarPorTrabajador(1L)).thenReturn(List.of(jornalBase));

            ResponseEntity<List<JornalResponse>> response = jornalController.porTrabajador(1L, null, null);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(1, response.getBody().size());
            verify(consulta, times(1)).listarPorTrabajador(1L);
            verify(consulta, never()).listarPorTrabajadorYPeriodo(any(), any(), any());
        }

        @Test
        @DisplayName("Debe retornar 200 filtrando por periodo cuando se pasan inicio y fin")
        void debeRetornar200ConFiltroPeriodo() {
            LocalDate inicio = LocalDate.of(2025, 1, 1);
            LocalDate fin = LocalDate.of(2025, 1, 31);
            when(consulta.listarPorTrabajadorYPeriodo(1L, inicio, fin)).thenReturn(List.of(jornalBase));

            ResponseEntity<List<JornalResponse>> response = jornalController.porTrabajador(1L, inicio, fin);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(1, response.getBody().size());
            verify(consulta, times(1)).listarPorTrabajadorYPeriodo(1L, inicio, fin);
            verify(consulta, never()).listarPorTrabajador(any());
        }

        @Test
        @DisplayName("Debe retornar 200 con lista vacía si el trabajador no tiene jornales")
        void debeRetornar200ConListaVacia() {
            when(consulta.listarPorTrabajador(1L)).thenReturn(List.of());

            ResponseEntity<List<JornalResponse>> response = jornalController.porTrabajador(1L, null, null);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().isEmpty());
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  GET /cultivo/{cultivoId} - porCultivo
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("porCultivo()")
    class PorCultivo {

        @Test
        @DisplayName("Debe retornar 200 con todos los jornales del cultivo sin filtro de fechas")
        void debeRetornar200SinFiltroFechas() {
            when(consulta.listarPorCultivo(10L)).thenReturn(List.of(jornalBase));

            ResponseEntity<List<JornalResponse>> response =
                    jornalController.porCultivo(10L, null, null, auth(99L, Rol.Administrador));

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(1, response.getBody().size());
            verify(consulta, times(1)).listarPorCultivo(10L);
            verify(consulta, never()).listarPorCultivoYPeriodo(any(), any(), any());
        }

        @Test
        @DisplayName("Debe retornar 200 filtrando por periodo cuando se pasan inicio y fin")
        void debeRetornar200ConFiltroPeriodo() {
            LocalDate inicio = LocalDate.of(2025, 1, 1);
            LocalDate fin = LocalDate.of(2025, 1, 31);
            when(consulta.listarPorCultivoYPeriodo(10L, inicio, fin)).thenReturn(List.of(jornalBase));

            ResponseEntity<List<JornalResponse>> response =
                    jornalController.porCultivo(10L, inicio, fin, auth(99L, Rol.Administrador));

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(1, response.getBody().size());
            verify(consulta, times(1)).listarPorCultivoYPeriodo(10L, inicio, fin);
            verify(consulta, never()).listarPorCultivo(any());
        }

        @Test
        @DisplayName("Debe retornar 200 con lista vacía si el cultivo no tiene jornales")
        void debeRetornar200ConListaVacia() {
            when(consulta.listarPorCultivo(10L)).thenReturn(List.of());

            ResponseEntity<List<JornalResponse>> response =
                    jornalController.porCultivo(10L, null, null, auth(99L, Rol.Administrador));

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(response.getBody().isEmpty());
        }

        @Test
        @DisplayName("Un agricultor solo ve los jornales de sus propios trabajadores")
        void agricultorSoloVeLosDeSusTrabajadores() {
            ReflectionTestUtils.setField(trabajadorBase, "agricultorId", 5L);
            Trabajador ajeno = new Trabajador(
                    2L,
                    "Ana",
                    "Gómez",
                    "987654321",
                    "3009876543",
                    "Calle 2",
                    LocalDate.of(2020, 1, 1),
                    TipoContrato.JORNAL,
                    cargoBase);
            ReflectionTestUtils.setField(ajeno, "agricultorId", 6L);
            Jornal jornalAjeno = new Jornal(2L, FECHA, ajeno, 10L, "Maíz", "De otro usuario");
            when(consulta.listarPorCultivo(10L)).thenReturn(List.of(jornalBase, jornalAjeno));

            ResponseEntity<List<JornalResponse>> response =
                    jornalController.porCultivo(10L, null, null, auth(5L, Rol.Agricultor));

            assertEquals(1, response.getBody().size());
            assertEquals(1L, response.getBody().get(0).id);
        }

        @Test
        @DisplayName("El Administrador ve los jornales de todos los usuarios")
        void administradorVeTodos() {
            ReflectionTestUtils.setField(trabajadorBase, "agricultorId", 5L);
            Trabajador ajeno = new Trabajador(
                    2L,
                    "Ana",
                    "Gómez",
                    "987654321",
                    "3009876543",
                    "Calle 2",
                    LocalDate.of(2020, 1, 1),
                    TipoContrato.JORNAL,
                    cargoBase);
            ReflectionTestUtils.setField(ajeno, "agricultorId", 6L);
            Jornal jornalAjeno = new Jornal(2L, FECHA, ajeno, 10L, "Maíz", "De otro usuario");
            when(consulta.listarPorCultivo(10L)).thenReturn(List.of(jornalBase, jornalAjeno));

            ResponseEntity<List<JornalResponse>> response =
                    jornalController.porCultivo(10L, null, null, auth(99L, Rol.Administrador));

            assertEquals(2, response.getBody().size());
        }

        @Test
        @DisplayName("Un usuario sin id no ve jornales aunque haya trabajadores sin dueño")
        void usuarioSinIdNoVeNada() {
            // trabajadorBase queda con agricultorId null (dato antiguo sin migrar)
            when(consulta.listarPorCultivo(10L)).thenReturn(List.of(jornalBase));

            ResponseEntity<List<JornalResponse>> response =
                    jornalController.porCultivo(10L, null, null, auth(null, Rol.Agricultor));

            assertTrue(response.getBody().isEmpty());
        }
    }

    @Test
    @DisplayName("cultivosDisponibles() devuelve los cultivos activos del usuario autenticado")
    void cultivosDisponibles_usaElUsuarioAutenticado() {
        CultivoInfo info =
                new CultivoInfo(10L, 5L, 3L, "La Esperanza", 4L, "Lote 2", "Uchuva", "Colombia", "PRODUCCION");
        when(consulta.cultivosDisponibles(5L)).thenReturn(List.of(info));

        var response = jornalController.cultivosDisponibles(auth(5L, Rol.Agricultor));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(
                List.of(com.agroruta.worker.infrastructure.web.dto.CultivoInfoResponse.de(info)), response.getBody());
    }

    // ══════════════════════════════════════════════════════════════════════
    //  PATCH /{id}/actividades/{actividadId} - agregarActividad
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("agregarActividad()")
    class AgregarActividad {

        @Test
        @DisplayName("Debe retornar 200 con el jornal actualizado al agregar actividad")
        void debeRetornar200AlAgregarActividad() {
            Labor actividad = new Labor(2L, "Riego", "Labor de riego");
            jornalBase.agregarActividad(actividad);
            when(registro.agregarActividad(1L, 2L)).thenReturn(jornalBase);

            ResponseEntity<JornalResponse> response = jornalController.agregarActividad(1L, 2L);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(1, response.getBody().actividades.size());
            assertEquals("Riego", response.getBody().actividades.get(0).nombre);
            verify(registro, times(1)).agregarActividad(1L, 2L);
        }

        @Test
        @DisplayName("Debe propagar ResourceNotFoundException si el jornal no existe")
        void debePropaglarExcepcionSiJornalNoExiste() {
            when(registro.agregarActividad(99L, 2L)).thenThrow(new ResourceNotFoundException("Jornal", 99L));

            ResourceNotFoundException ex =
                    assertThrows(ResourceNotFoundException.class, () -> jornalController.agregarActividad(99L, 2L));

            assertTrue(ex.getMessage().contains("99"));
            verify(registro, times(1)).agregarActividad(99L, 2L);
        }

        @Test
        @DisplayName("Debe propagar EstadoInvalidoException si el jornal ya está liquidado")
        void debePropaglarExcepcionSiJornalLiquidado() {
            when(registro.agregarActividad(1L, 2L))
                    .thenThrow(new EstadoInvalidoException(
                            "No se pueden modificar actividades de un jornal ya liquidado."));

            EstadoInvalidoException ex =
                    assertThrows(EstadoInvalidoException.class, () -> jornalController.agregarActividad(1L, 2L));

            assertTrue(ex.getMessage().contains("liquidado"));
            verify(registro, times(1)).agregarActividad(1L, 2L);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  DELETE /{id}/actividades/{actividadId} - removerActividad
    // ══════════════════════════════════════════════════════════════════════
    @Nested
    @DisplayName("removerActividad()")
    class RemoverActividad {

        @Test
        @DisplayName("Debe retornar 200 con el jornal actualizado al remover actividad")
        void debeRetornar200AlRemoverActividad() {
            when(registro.removerActividad(1L, 2L)).thenReturn(jornalBase);

            ResponseEntity<JornalResponse> response = jornalController.removerActividad(1L, 2L);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertNotNull(response.getBody());
            assertTrue(response.getBody().actividades.isEmpty());
            verify(registro, times(1)).removerActividad(1L, 2L);
        }

        @Test
        @DisplayName("Debe propagar ResourceNotFoundException si el jornal no existe")
        void debePropaglarExcepcionSiJornalNoExiste() {
            when(registro.removerActividad(99L, 2L)).thenThrow(new ResourceNotFoundException("Jornal", 99L));

            ResourceNotFoundException ex =
                    assertThrows(ResourceNotFoundException.class, () -> jornalController.removerActividad(99L, 2L));

            assertTrue(ex.getMessage().contains("99"));
            verify(registro, times(1)).removerActividad(99L, 2L);
        }

        @Test
        @DisplayName("Debe propagar EstadoInvalidoException si el jornal ya está liquidado")
        void debePropaglarExcepcionSiJornalLiquidado() {
            when(registro.removerActividad(1L, 2L))
                    .thenThrow(new EstadoInvalidoException(
                            "No se pueden modificar actividades de un jornal ya liquidado."));

            EstadoInvalidoException ex =
                    assertThrows(EstadoInvalidoException.class, () -> jornalController.removerActividad(1L, 2L));

            assertTrue(ex.getMessage().contains("liquidado"));
            verify(registro, times(1)).removerActividad(1L, 2L);
        }
    }

    @Nested
    @DisplayName("GET /api/workdays/home-summary")
    class ResumenInicio {

        private final com.agroruta.worker.domain.ResumenJornalesInicio resumen =
                new com.agroruta.worker.domain.ResumenJornalesInicio(12, 9, List.of(1L, 3L));

        @Test
        @DisplayName("el agricultor solo ve lo suyo")
        void agricultorVeLoSuyo() {
            when(consulta.resumenInicio(5L, FECHA)).thenReturn(resumen);

            var r = jornalController.resumenInicio(FECHA, auth(5L, Rol.Agricultor));

            assertEquals(HttpStatus.OK, r.getStatusCode());
            assertEquals(
                    com.agroruta.worker.infrastructure.web.dto.ResumenJornalesInicioResponse.de(resumen), r.getBody());
            verify(consulta).resumenInicio(5L, FECHA);
        }

        @Test
        @DisplayName("el administrador ve todo (sin filtro de dueño)")
        void adminVeTodo() {
            when(consulta.resumenInicio(null, null)).thenReturn(resumen);

            jornalController.resumenInicio(null, auth(99L, Rol.Administrador));

            verify(consulta).resumenInicio(null, null);
        }
    }
}

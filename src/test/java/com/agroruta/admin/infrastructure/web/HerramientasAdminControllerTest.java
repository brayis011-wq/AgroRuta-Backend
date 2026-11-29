package com.agroruta.admin.infrastructure.web;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.agroruta.admin.application.ports.in.AnunciosUseCase;
import com.agroruta.admin.application.ports.in.BitacoraUseCase;
import com.agroruta.admin.application.ports.in.CuentasAdminUseCase;
import com.agroruta.admin.application.ports.in.MonitoreoUseCase;
import com.agroruta.crop.application.ports.in.LimitesDiagnosticoUseCase;
import com.agroruta.shared.exception.GlobalExceptionHandler;
import com.agroruta.user.domain.Rol;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
@DisplayName("HerramientasAdminController")
class HerramientasAdminControllerTest {

    private MockMvc mockMvc;

    @Mock
    private BitacoraUseCase bitacora;

    @Mock
    private CuentasAdminUseCase cuentas;

    @Mock
    private MonitoreoUseCase monitoreo;

    @Mock
    private AnunciosUseCase anuncios;

    @Mock
    private LimitesDiagnosticoUseCase diagnostico;

    @InjectMocks
    private HerramientasAdminController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler(Clock.systemUTC()))
                .build();
    }

    @Test
    @DisplayName("el anuncio acepta el rol tal como lo manda la pantalla (Trabajador)")
    void anuncioAUnRol() throws Exception {
        when(anuncios.anunciar(anyString(), anyString(), eq(Rol.Trabajador))).thenReturn(4);

        mockMvc.perform(post("/api/admin/announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Mantenimiento", "mensaje": "El domingo no hay servicio.", "rol": "Trabajador"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enviados").value(4))
                .andExpect(jsonPath("$.rol").value("Trabajador"));
    }

    @Test
    @DisplayName("sin rol, el anuncio va a todos")
    void anuncioATodos() throws Exception {
        when(anuncios.anunciar(anyString(), anyString(), isNull())).thenReturn(40);

        mockMvc.perform(post("/api/admin/announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Hola", "mensaje": "Mensaje para todos.", "rol": ""}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enviados").value(40));
    }

    @Test
    @DisplayName("un rol que no existe responde 400")
    void rolDesconocido() throws Exception {
        mockMvc.perform(post("/api/admin/announcements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Hola", "mensaje": "Mensaje.", "rol": "Capataz"}
                                """))
                .andExpect(status().isBadRequest());
    }
}

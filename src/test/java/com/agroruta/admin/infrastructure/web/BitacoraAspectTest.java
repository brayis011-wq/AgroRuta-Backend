package com.agroruta.admin.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.agroruta.admin.application.ports.in.BitacoraUseCase;
import com.agroruta.shared.bitacora.EnBitacora;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;

class BitacoraAspectTest {

    /** Un controlador de prueba con las mismas formas que los reales */
    public static class Controlador {
        public record Respuesta(String nombre, String rol) {}

        @EnBitacora(accion = "USUARIO_ROL", detalle = "'Cambió el rol de ' + #resultado.nombre() + ' a ' + #rol")
        public ResponseEntity<Respuesta> cambiarRol(Long id, String rol) {
            return ResponseEntity.ok(new Respuesta("Ana", rol));
        }

        @EnBitacora(accion = "COPIA_BORRADA", detalle = "#noExiste.algo()")
        public void detalleMalo() {}

        @EnBitacora(accion = "FALLA")
        public void falla() {
            throw new IllegalStateException("no se pudo");
        }
    }

    private final BitacoraUseCase bitacora = mock(BitacoraUseCase.class);
    private final Controlador controlador = proxy();

    private Controlador proxy() {
        AspectJProxyFactory fabrica = new AspectJProxyFactory(new Controlador());
        fabrica.setProxyTargetClass(true);
        fabrica.addAspect(new BitacoraAspect(bitacora));
        return fabrica.getProxy();
    }

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void anotaLaAccionConElDetalleArmadoConLosParametrosYLaRespuesta() {
        controlador.cambiarRol(4L, "Trabajador");

        verify(bitacora).registrar(isNull(), isNull(), eq("USUARIO_ROL"), eq("Cambió el rol de Ana a Trabajador"));
    }

    @Test
    void unDetalleQueFallaNoImpideAnotarLaAccion() {
        controlador.detalleMalo();

        verify(bitacora).registrar(isNull(), isNull(), eq("COPIA_BORRADA"), isNull());
    }

    @Test
    void siLaAccionFallaNoSeAnota() {
        assertThatThrownBy(controlador::falla).isInstanceOf(IllegalStateException.class);

        verify(bitacora, never()).registrar(any(), any(), any(), any());
    }

    @Test
    void siLaBitacoraFallaLaRespuestaSaleIgual() {
        doThrow(new IllegalStateException("sin base")).when(bitacora).registrar(any(), any(), any(), any());

        assertThat(controlador.cambiarRol(4L, "Agricultor").getBody().nombre()).isEqualTo("Ana");
    }
}

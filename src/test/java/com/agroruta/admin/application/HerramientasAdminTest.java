package com.agroruta.admin.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agroruta.admin.application.ports.out.CuentasAdminPort;
import com.agroruta.admin.application.ports.out.ServidorPort;
import com.agroruta.admin.application.ports.out.UsoAplicacionPort;
import com.agroruta.admin.domain.EstadoSistema;
import com.agroruta.admin.domain.UsoAplicacion;
import com.agroruta.backup.application.ports.in.ListBackupsUseCase;
import com.agroruta.crop.application.ports.in.LimitesDiagnosticoUseCase;
import com.agroruta.finance.application.ports.in.PreciosReferenciaUseCase;
import com.agroruta.notification.application.ports.in.BandejaAvisosUseCase;
import com.agroruta.notification.application.ports.in.RecuperarContrasenaUseCase;
import com.agroruta.notification.application.ports.in.VerificacionCorreoUseCase;
import com.agroruta.notification.domain.AvisoBandeja;
import com.agroruta.shared.exception.BusinessException;
import com.agroruta.shared.exception.DatoInvalidoException;
import com.agroruta.user.application.ports.in.IntentosLoginUseCase;
import com.agroruta.user.application.ports.in.SesionesAbiertasUseCase;
import com.agroruta.user.domain.Rol;
import com.agroruta.user.domain.Usuario;
import com.agroruta.weather.application.ports.in.WeatherUseCase;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class HerramientasAdminTest {

    private static final Clock RELOJ = Clock.fixed(Instant.parse("2026-11-28T15:00:00Z"), ZoneId.of("America/Bogota"));

    private static Usuario usuario(long id, Rol rol, boolean activo, boolean verificado) {
        return Usuario.reconstituir()
                .id(id)
                .nombre("Persona " + id)
                .email("p" + id + "@agroruta.test")
                .rol(rol)
                .activo(activo)
                .emailVerificado(verificado)
                .build();
    }

    @Nested
    class Anuncios {
        private final CuentasAdminPort cuentas = mock(CuentasAdminPort.class);
        private final BandejaAvisosUseCase bandeja = mock(BandejaAvisosUseCase.class);
        private final AnunciosService service = new AnunciosService(cuentas, bandeja, RELOJ);

        @Test
        void llegaSoloALasCuentasActivasDelRolElegido() {
            when(cuentas.todas())
                    .thenReturn(List.of(
                            usuario(1, Rol.Agricultor, true, true),
                            usuario(2, Rol.Agricultor, false, true),
                            usuario(3, Rol.Trabajador, true, true)));

            assertThat(service.anunciar("Mantenimiento", "El domingo a las 6 a. m.", Rol.Agricultor))
                    .isEqualTo(1);

            ArgumentCaptor<AvisoBandeja.Nuevo> aviso = ArgumentCaptor.forClass(AvisoBandeja.Nuevo.class);
            verify(bandeja).avisar(aviso.capture());
            assertThat(aviso.getValue().usuarioId()).isEqualTo(1L);
            assertThat(aviso.getValue().tipo()).isEqualTo(AvisoBandeja.Tipo.ANUNCIO);
            assertThat(aviso.getValue().etiqueta()).startsWith("anuncio-");
        }

        @Test
        void sinRolLlegaATodasLasActivas() {
            when(cuentas.todas())
                    .thenReturn(
                            List.of(usuario(1, Rol.Agricultor, true, true), usuario(3, Rol.Trabajador, true, true)));

            assertThat(service.anunciar("Hola", "Mensaje", null)).isEqualTo(2);
            verify(bandeja, times(2)).avisar(any());
        }

        @Test
        void exigeTituloYMensaje() {
            assertThatThrownBy(() -> service.anunciar(" ", "Mensaje", null)).isInstanceOf(DatoInvalidoException.class);
            assertThatThrownBy(() -> service.anunciar("Título", "x".repeat(401), null))
                    .isInstanceOf(DatoInvalidoException.class);
        }
    }

    @Nested
    class Cuentas {
        private final CuentasAdminPort cuentas = mock(CuentasAdminPort.class);
        private final IntentosLoginUseCase intentos = mock(IntentosLoginUseCase.class);
        private final SesionesAbiertasUseCase sesiones = mock(SesionesAbiertasUseCase.class);
        private final RecuperarContrasenaUseCase recuperar = mock(RecuperarContrasenaUseCase.class);
        private final VerificacionCorreoUseCase verificacion = mock(VerificacionCorreoUseCase.class);
        private final CuentasAdminService service =
                new CuentasAdminService(cuentas, intentos, sesiones, recuperar, verificacion);

        @Test
        void noCierraSusPropiasSesiones() {
            assertThatThrownBy(() -> service.cerrarSesiones(7L, 7L)).isInstanceOf(BusinessException.class);
            verify(sesiones, never()).cerrarTodas(any());
        }

        @Test
        void cierraLasSesionesDeOtro() {
            when(cuentas.porId(4L)).thenReturn(Optional.of(usuario(4, Rol.Agricultor, true, true)));
            when(sesiones.cerrarTodas(4L)).thenReturn(3);

            assertThat(service.cerrarSesiones(7L, 4L)).isEqualTo(3);
        }

        @Test
        void elEnlaceDeContrasenaSoloVaACuentasActivas() {
            when(cuentas.porId(4L)).thenReturn(Optional.of(usuario(4, Rol.Agricultor, false, true)));
            assertThatThrownBy(() -> service.enviarRestablecimiento(4L)).isInstanceOf(BusinessException.class);

            when(cuentas.porId(5L)).thenReturn(Optional.of(usuario(5, Rol.Agricultor, true, true)));
            service.enviarRestablecimiento(5L);
            verify(recuperar).solicitar("p5@agroruta.test");
        }

        @Test
        void laVerificacionSoloSeReenviaSiFalta() {
            when(cuentas.porId(4L)).thenReturn(Optional.of(usuario(4, Rol.Agricultor, true, true)));
            assertThatThrownBy(() -> service.reenviarVerificacion(4L)).isInstanceOf(BusinessException.class);

            when(cuentas.porId(5L)).thenReturn(Optional.of(usuario(5, Rol.Agricultor, true, false)));
            service.reenviarVerificacion(5L);
            verify(verificacion).reenviar("p5@agroruta.test");
        }
    }

    @Nested
    class Monitoreo {
        private final ListBackupsUseCase copias = mock(ListBackupsUseCase.class);
        private final PreciosReferenciaUseCase precios = mock(PreciosReferenciaUseCase.class);
        private final LimitesDiagnosticoUseCase diagnostico = mock(LimitesDiagnosticoUseCase.class);
        private final WeatherUseCase clima = mock(WeatherUseCase.class);
        private final IntentosLoginUseCase intentos = mock(IntentosLoginUseCase.class);
        private final ServidorPort servidor = mock(ServidorPort.class);
        private final UsoAplicacionPort uso = mock(UsoAplicacionPort.class);
        private final MonitoreoService service =
                new MonitoreoService(copias, precios, diagnostico, clima, intentos, servidor, uso, RELOJ);

        @Test
        void unaParteQueFallaSaleVaciaYLasDemasIgual() {
            when(copias.list()).thenThrow(new IllegalStateException("sin disco"));
            when(precios.estado()).thenThrow(new IllegalStateException("sin red"));
            when(diagnostico.estadoDiagnostico()).thenThrow(new IllegalStateException("x"));
            when(clima.getWeatherByCity(any())).thenThrow(new IllegalStateException("sin clave"));
            when(servidor.servidor()).thenReturn(new EstadoSistema.Servidor("25", Instant.EPOCH, 100, 512));
            when(servidor.correoConfigurado()).thenReturn(true);

            EstadoSistema e = service.estado();

            assertThat(e.copias()).isNull();
            assertThat(e.precios()).isNull();
            assertThat(e.diagnostico()).isNull();
            assertThat(e.servicios().clima()).isFalse();
            assertThat(e.servicios().correo()).isTrue();
            assertThat(e.servidor().versionBaseDatos()).isEqualTo("25");
        }

        @Test
        void elUsoTraeLasOchoSemanasAunqueNadieHayaEntrado() {
            LocalDate lunes = LocalDate.of(2026, 11, 23);
            when(uso.personasPorSemana(any())).thenReturn(List.of(new UsoAplicacion.Semana(lunes, 4)));
            when(uso.registrosPorModulo(any()))
                    .thenReturn(List.of(
                            new UsoAplicacion.Registros("VENTAS", 2), new UsoAplicacion.Registros("JORNALES", 9)));
            when(uso.agricultoresSinActividad(any())).thenReturn(List.of());

            UsoAplicacion u = service.uso();

            assertThat(u.semanas()).hasSize(8);
            assertThat(u.semanas().get(7)).isEqualTo(new UsoAplicacion.Semana(lunes, 4));
            assertThat(u.semanas().get(0).personas()).isZero();
            assertThat(u.registros())
                    .extracting(UsoAplicacion.Registros::modulo)
                    .containsExactly("JORNALES", "VENTAS");
        }
    }
}

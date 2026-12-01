package com.agroruta.crop.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agroruta.crop.application.ports.out.ActividadCultivoRepository;
import com.agroruta.crop.application.ports.out.FincaRepository;
import com.agroruta.crop.application.ports.out.FumigacionRepository;
import com.agroruta.crop.application.ports.out.LoteRepository;
import com.agroruta.crop.application.ports.out.SiembraRepository;
import com.agroruta.crop.domain.ActividadCultivo;
import com.agroruta.crop.domain.AlertaCultivo;
import com.agroruta.crop.domain.Finca;
import com.agroruta.crop.domain.Lote;
import com.agroruta.crop.domain.Siembra;
import com.agroruta.crop.domain.TipoActividad;
import com.agroruta.crop.domain.Variedades;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Las alertas del día se arman con una consulta por tabla, no con varias por cada lote. */
class AlertasCultivoServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 30);

    private final FincaRepository fincas = mock(FincaRepository.class);
    private final LoteRepository lotes = mock(LoteRepository.class);
    private final SiembraRepository siembras = mock(SiembraRepository.class);
    private final ActividadCultivoRepository actividades = mock(ActividadCultivoRepository.class);
    private final FumigacionRepository fumigaciones = mock(FumigacionRepository.class);
    private final ActividadProgramadaService programadas = mock(ActividadProgramadaService.class);

    private AlertasCultivoService service;

    @BeforeEach
    void setUp() {
        service = new AlertasCultivoService(fincas, lotes, siembras, actividades, fumigaciones, programadas);
    }

    @Test
    void usaLaSiembraEnCursoDeCadaLoteYConsultaTodoDeUnaVez() {
        when(fincas.findByAgricultorId(9L))
                .thenReturn(
                        List.of(new Finca(1L, "La Esperanza", "V", 5.0, 9L), new Finca(2L, "El Roble", "V", 3.0, 9L)));
        when(lotes.findByFincaIds(List.of(1L, 2L)))
                .thenReturn(List.of(
                        new Lote(30L, "Lote 3", 1.0, 2L),
                        new Lote(10L, "Lote 1", 1.0, 1L),
                        new Lote(20L, "Lote 2", 1.0, 1L)));

        Siembra enCurso = new Siembra(100L, HOY.minusMonths(2), 50, Variedades.COLOMBIA, 10L);
        Siembra vieja = new Siembra(99L, HOY.minusYears(1), 50, Variedades.COLOMBIA, 10L);
        vieja.finalizar(HOY.minusMonths(6));
        Siembra terminada = new Siembra(200L, HOY.minusYears(1), 50, Variedades.COLOMBIA, 20L);
        terminada.finalizar(HOY.minusMonths(3));
        Siembra otraFinca = new Siembra(300L, HOY.minusMonths(1), 50, Variedades.COLOMBIA, 30L);
        when(siembras.findHistorialByLoteIds(List.of(10L, 20L, 30L)))
                .thenReturn(List.of(otraFinca, enCurso, terminada, vieja));

        when(actividades.findBySiembraIds(List.of(100L, 300L)))
                .thenReturn(List.of(
                        new ActividadCultivo(1L, TipoActividad.PODA, "Poda", HOY, 100L),
                        new ActividadCultivo(2L, TipoActividad.DESHIERBE, "Deshierbe", HOY.plusDays(1), 300L)));
        when(fumigaciones.findBySiembraIds(List.of(100L, 300L))).thenReturn(List.of());
        when(programadas.alertas(any(), any(), any(), any())).thenReturn(List.of());

        List<AlertaCultivo> alertas = service.alertasDelDia(9L, HOY);

        // En el orden de las fincas y sus lotes; el lote 2 no tiene siembra en curso
        assertThat(alertas)
                .extracting(AlertaCultivo::tipo, AlertaCultivo::finca, AlertaCultivo::lote)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(AlertaCultivo.Tipo.LABOR_HOY, "La Esperanza", "Lote 1"),
                        org.assertj.core.groups.Tuple.tuple(AlertaCultivo.Tipo.LABOR_MANANA, "El Roble", "Lote 3"));
        verify(lotes, never()).findByFincaId(anyLong());
        verify(siembras, never()).findActivaByLoteId(anyLong());
        verify(actividades, never()).findBySiembraId(anyLong());
        verify(fumigaciones, never()).findBySiembraId(anyLong());
    }

    @Test
    void sinAgricultorNoConsultaNada() {
        assertThat(service.alertasDelDia(null, HOY)).isEmpty();
        verify(fincas, never()).findByAgricultorId(any());
    }

    @Test
    void agrupaLosRegistrosPorSiembra() {
        var grupos = CostosCalendarioService.porSiembra(
                List.of(
                        new ActividadCultivo(1L, TipoActividad.PODA, "a", HOY, 5L),
                        new ActividadCultivo(2L, TipoActividad.PODA, "b", HOY, 6L),
                        new ActividadCultivo(3L, TipoActividad.PODA, "c", HOY, 5L)),
                ActividadCultivo::getSiembraId);

        assertThat(grupos.get(5L)).extracting(ActividadCultivo::getId).containsExactly(1L, 3L);
        assertThat(grupos.get(6L)).extracting(ActividadCultivo::getId).containsExactly(2L);
    }
}

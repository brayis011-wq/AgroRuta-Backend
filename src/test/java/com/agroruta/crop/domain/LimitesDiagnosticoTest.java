package com.agroruta.crop.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.agroruta.crop.application.DiagnosticoPlagaServicePrueba;
import com.agroruta.crop.application.ports.out.AjustesDiagnosticoRepository;
import com.agroruta.crop.application.ports.out.DiagnosticoPlagaRepository;
import com.agroruta.shared.exception.DatoInvalidoException;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LimitesDiagnosticoTest {

    @Test
    void noAceptaNegativosNiMasPorPersonaQueElTotal() {
        assertThatThrownBy(() -> new LimitesDiagnostico(-1, 10)).isInstanceOf(DatoInvalidoException.class);
        assertThatThrownBy(() -> new LimitesDiagnostico(20, 10)).isInstanceOf(DatoInvalidoException.class);
        assertThatThrownBy(() -> new LimitesDiagnostico(1, 5001)).isInstanceOf(DatoInvalidoException.class);
        assertThat(new LimitesDiagnostico(0, 0).totalDia()).isZero();
    }

    @Test
    void rigenLosDelAdministradorYSiNoLosDelServidor() {
        DiagnosticoPlagaRepository repo = mock(DiagnosticoPlagaRepository.class);
        AjustesDiagnosticoRepository ajustes = mock(AjustesDiagnosticoRepository.class);
        when(repo.usoTotal(any())).thenReturn(7);
        when(repo.usoDe(anyLong(), any())).thenReturn(0);
        var service = DiagnosticoPlagaServicePrueba.con(repo, 15, 300, ajustes);

        when(ajustes.guardados()).thenReturn(Optional.empty());
        var servidor = service.estadoDiagnostico();
        assertThat(servidor.limites()).isEqualTo(new LimitesDiagnostico(15, 300));
        assertThat(servidor.personalizados()).isFalse();
        assertThat(servidor.usadosHoy()).isEqualTo(7);

        when(ajustes.guardados()).thenReturn(Optional.of(new LimitesDiagnostico(3, 50)));
        assertThat(service.estadoDiagnostico().limites().porPersona()).isEqualTo(3);
        assertThat(service.deSiembra(1L, 9L).restantesHoy()).isEqualTo(3);

        service.cambiarLimites(5, 100);
        verify(ajustes).guardar(new LimitesDiagnostico(5, 100));
    }
}

package com.agroruta.shared.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.agroruta.crop.domain.EstadoCultivo;
import com.agroruta.shared.exception.DatoInvalidoException;
import com.agroruta.user.domain.Rol;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("EnumParser")
class EnumParserTest {

    @Test
    @DisplayName("acepta el valor sin importar mayúsculas ni espacios")
    void aceptaValorFlexible() {
        assertThat(EnumParser.parse(EstadoCultivo.class, " crecimiento ", "etapa"))
                .isEqualTo(EstadoCultivo.CRECIMIENTO);
    }

    @Test
    @DisplayName("también sirve para enums escritos como Trabajador, no solo en mayúsculas")
    void aceptaEnumConMayusculaInicial() {
        assertThat(EnumParser.parse(Rol.class, "Trabajador", "rol")).isEqualTo(Rol.Trabajador);
        assertThat(EnumParser.parse(Rol.class, "AGRICULTOR", "rol")).isEqualTo(Rol.Agricultor);
    }

    @Test
    @DisplayName("rechaza un valor desconocido listando las opciones, sin nombres de clases")
    void rechazaValorDesconocido() {
        assertThatThrownBy(() -> EnumParser.parse(EstadoCultivo.class, "ROJA", "etapa"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessageContaining("Valor no válido para etapa: 'ROJA'")
                .hasMessageContaining("GERMINACION, CRECIMIENTO, PRODUCCION, COSECHA, FINALIZADO")
                .hasMessageNotContaining("com.agroruta");
    }

    @Test
    @DisplayName("rechaza un valor vacío")
    void rechazaVacio() {
        assertThatThrownBy(() -> EnumParser.parse(EstadoCultivo.class, " ", "etapa"))
                .isInstanceOf(DatoInvalidoException.class)
                .hasMessage("Falta el valor de etapa.");
    }
}

package com.agroruta.shared.prueba;

import com.agroruta.shared.util.ZonaHoraria;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

/**
 * El reloj de las pruebas: la hora real en Colombia, como el de RelojConfig. Es una clase propia (no
 * final) para que Mockito la pueda usar con {@code @Spy} y pasarla a las clases con {@code @InjectMocks}.
 */
public class RelojDePrueba extends Clock {

    private final ZoneId zona;

    public RelojDePrueba() {
        this(ZonaHoraria.COLOMBIA);
    }

    private RelojDePrueba(ZoneId zona) {
        this.zona = zona;
    }

    /** Atajo para pasarlo a un constructor */
    public static Clock colombia() {
        return new RelojDePrueba();
    }

    @Override
    public ZoneId getZone() {
        return zona;
    }

    @Override
    public Clock withZone(ZoneId otraZona) {
        return new RelojDePrueba(otraZona);
    }

    @Override
    public Instant instant() {
        return Instant.now();
    }
}

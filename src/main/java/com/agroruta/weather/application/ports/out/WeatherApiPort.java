// com/agroruta/weather/application/ports/out/WeatherApiPort.java
package com.agroruta.weather.application.ports.out;

import com.agroruta.weather.domain.FranjaClima;
import com.agroruta.weather.domain.Pronostico;
import com.agroruta.weather.domain.Weather;
import java.util.List;

public interface WeatherApiPort {
    Weather fetchWeatherByCity(String city);

    Weather fetchWeatherByCoordinates(double lat, double lon);

    Pronostico fetchPronostico24h(double lat, double lon);

    /** Las próximas 48 horas en franjas de tres horas (hora de Colombia) */
    List<FranjaClima> fetchFranjas48h(double lat, double lon);
}

package com.agroruta.admin.application;

import com.agroruta.admin.application.ports.in.MonitoreoUseCase;
import com.agroruta.admin.application.ports.out.ServidorPort;
import com.agroruta.admin.application.ports.out.UsoAplicacionPort;
import com.agroruta.admin.domain.EstadoSistema;
import com.agroruta.admin.domain.UsoAplicacion;
import com.agroruta.backup.application.ports.in.ListBackupsUseCase;
import com.agroruta.backup.domain.Backup;
import com.agroruta.crop.application.ports.in.LimitesDiagnosticoUseCase;
import com.agroruta.finance.application.ports.in.PreciosReferenciaUseCase;
import com.agroruta.user.application.ports.in.IntentosLoginUseCase;
import com.agroruta.weather.application.ports.in.WeatherUseCase;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Reúne el estado del sistema y el uso de la aplicación. Cada parte se consulta por separado: si una falla,
 * esa parte sale vacía y las demás se muestran igual.
 */
@Service
public class MonitoreoService implements MonitoreoUseCase {

    private static final Logger log = LoggerFactory.getLogger(MonitoreoService.class);

    static final int SEMANAS = 8;
    static final int DIAS_REGISTROS = 30;
    static final int DIAS_INACTIVIDAD = 30;
    /** Ciudad de prueba para saber si el servicio del clima responde (la respuesta queda guardada unos minutos) */
    static final String CIUDAD_PRUEBA = "Bogotá";

    private final ListBackupsUseCase copias;
    private final PreciosReferenciaUseCase precios;
    private final LimitesDiagnosticoUseCase diagnostico;
    private final WeatherUseCase clima;
    private final IntentosLoginUseCase intentos;
    private final ServidorPort servidor;
    private final UsoAplicacionPort uso;
    private final Clock reloj;

    public MonitoreoService(
            ListBackupsUseCase copias,
            PreciosReferenciaUseCase precios,
            LimitesDiagnosticoUseCase diagnostico,
            WeatherUseCase clima,
            IntentosLoginUseCase intentos,
            ServidorPort servidor,
            UsoAplicacionPort uso,
            Clock reloj) {
        this.copias = copias;
        this.precios = precios;
        this.diagnostico = diagnostico;
        this.clima = clima;
        this.intentos = intentos;
        this.servidor = servidor;
        this.uso = uso;
        this.reloj = reloj;
    }

    @Override
    public EstadoSistema estado() {
        return new EstadoSistema(
                parte("copias", this::copias),
                parte("precios", () -> {
                    var p = precios.estado();
                    return new EstadoSistema.Precios(
                            p.hayPrecios(),
                            p.ultimaSemana(),
                            p.actualizadoEn(),
                            p.actualizando(),
                            p.ultimoIntento(),
                            p.ultimoError());
                }),
                new EstadoSistema.Servicios(
                        Boolean.TRUE.equals(parte("correo", servidor::correoConfigurado)), climaResponde()),
                parte("diagnóstico", () -> {
                    var d = diagnostico.estadoDiagnostico();
                    return new EstadoSistema.Diagnostico(
                            d.disponible(),
                            d.limites().porPersona(),
                            d.limites().totalDia(),
                            d.usadosHoy(),
                            d.personalizados());
                }),
                parte("servidor", servidor::servidor),
                intentos.bloqueados().size());
    }

    @Override
    public UsoAplicacion uso() {
        LocalDate hoy = LocalDate.now(reloj);
        LocalDate primerLunes =
                hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(SEMANAS - 1L);
        Map<LocalDate, Integer> porSemana = uso.personasPorSemana(primerLunes).stream()
                .collect(Collectors.toMap(UsoAplicacion.Semana::inicio, UsoAplicacion.Semana::personas, Integer::sum));
        // Todas las semanas, aunque nadie haya entrado, para que la gráfica no salte
        List<UsoAplicacion.Semana> semanas = new ArrayList<>();
        for (int i = 0; i < SEMANAS; i++) {
            LocalDate lunes = primerLunes.plusWeeks(i);
            semanas.add(new UsoAplicacion.Semana(lunes, porSemana.getOrDefault(lunes, 0)));
        }
        List<UsoAplicacion.Registros> registros = uso.registrosPorModulo(hoy.minusDays(DIAS_REGISTROS)).stream()
                .sorted(Comparator.comparingLong(UsoAplicacion.Registros::cantidad)
                        .reversed())
                .toList();
        return new UsoAplicacion(
                semanas, registros, uso.agricultoresSinActividad(hoy.minusDays(DIAS_INACTIVIDAD)), DIAS_INACTIVIDAD);
    }

    private EstadoSistema.Copias copias() {
        List<Backup> lista = copias.list();
        return lista.stream()
                .max(Comparator.comparing(Backup::createdAt))
                .map(b -> new EstadoSistema.Copias(lista.size(), b.name(), b.createdAt(), b.sizeBytes()))
                .orElse(new EstadoSistema.Copias(0, null, null, 0));
    }

    private boolean climaResponde() {
        try {
            return clima.getWeatherByCity(CIUDAD_PRUEBA) != null;
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static <T> T parte(String nombre, Supplier<T> consulta) {
        try {
            return consulta.get();
        } catch (RuntimeException e) {
            log.warn("Estado del sistema: no se pudo consultar {}: {}", nombre, e.getMessage());
            return null;
        }
    }
}

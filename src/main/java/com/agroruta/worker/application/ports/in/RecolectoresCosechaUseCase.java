package com.agroruta.worker.application.ports.in;

import com.agroruta.worker.domain.EstadoNomina;
import com.agroruta.worker.domain.Jornal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Los jornales de quienes recogieron una cosecha (los pide el módulo de cultivos). */
public interface RecolectoresCosechaUseCase {

    /**
     * Quién recogió y cómo se le paga: porKilo = kilos × valorKilo; si no, valorDia (null = el del cargo)
     * y kilos son los que recogió (opcionales, no cambian el pago).
     */
    record Recoleccion(
            Long trabajadorId, boolean porKilo, BigDecimal kilos, BigDecimal valorKilo, BigDecimal valorDia) {}

    /**
     * Deja los jornales de la cosecha como vienen en la lista: los que están en una nómina aprobada o pagada
     * deben venir igual (no se pueden cambiar ni quitar); los demás se vuelven a crear.
     */
    List<Jornal> guardarRecolectores(Long cosechaId, Long cultivoId, LocalDate fecha, List<Recoleccion> recolectores);

    List<Jornal> jornalesDeCosechas(Collection<Long> cosechaIds);

    /** Estado de la nómina de cada jornal que está en una (los que no, no aparecen) */
    Map<Long, EstadoNomina> estadosDeNomina(Collection<Long> jornalIds);

    /** Al borrar la cosecha: borra sus jornales sin nómina (o en pendiente) y desliga los demás */
    void quitarRecolectores(Long cosechaId);
}

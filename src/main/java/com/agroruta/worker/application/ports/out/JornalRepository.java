package com.agroruta.worker.application.ports.out;

import com.agroruta.shared.util.Pagina;
import com.agroruta.worker.domain.EstadoNomina;
import com.agroruta.worker.domain.Jornal;
import com.agroruta.worker.domain.RendimientoTrabajador;
import com.agroruta.worker.domain.ResumenJornales;
import com.agroruta.worker.domain.ResumenJornalesInicio;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface JornalRepository {

    Jornal guardar(Jornal jornal);

    Optional<Jornal> buscarPorId(Long id);

    List<Jornal> buscarPorTrabajador(Long trabajadorId);

    List<Jornal> buscarPorTrabajadorYPeriodo(Long trabajadorId, LocalDate inicio, LocalDate fin);

    List<Jornal> buscarPorCultivo(Long cultivoId);

    List<Jornal> buscarPorCultivoYPeriodo(Long cultivoId, LocalDate inicio, LocalDate fin);

    List<Jornal> buscarNoLiquidadosPorTrabajador(Long trabajadorId);

    List<Jornal> buscarNoLiquidadosPorTrabajadorYPeriodo(Long trabajadorId, LocalDate inicio, LocalDate fin);

    /** Jornales sin liquidar del periodo que no están en ninguna nómina */
    List<Jornal> buscarDisponiblesParaNomina(Long trabajadorId, LocalDate inicio, LocalDate fin);

    /** Lo mismo para varios trabajadores en una sola consulta (nómina de todo el equipo) */
    List<Jornal> buscarDisponiblesParaNominaDe(Collection<Long> trabajadorIds, LocalDate inicio, LocalDate fin);

    void eliminar(Long id);

    /** Kilos y pagos por trabajador entre dos fechas (solo jornales con kilos). agricultorId null: todos */
    List<RendimientoTrabajador> rendimiento(Long agricultorId, LocalDate inicio, LocalDate fin);

    /** Los jornales de los recolectores de esas cosechas */
    List<Jornal> buscarPorCosechas(Collection<Long> cosechaIds);

    /** Jornales de todos los trabajadores del agricultor entre dos fechas; agricultorId null: los de todos */
    List<Jornal> buscarDelEquipo(Long agricultorId, LocalDate inicio, LocalDate fin);

    /** De los jornales dados, los que ya están en alguna nómina */
    Set<Long> idsEnNomina(Collection<Long> ids);

    /** De los jornales dados que están en una nómina, el estado de esa nómina */
    Map<Long, EstadoNomina> estadosDeNomina(Collection<Long> ids);

    /** Jornales del trabajador, más recientes primero. inicio y fin son opcionales. */
    Pagina<Jornal> paginaPorTrabajador(Long trabajadorId, LocalDate inicio, LocalDate fin, int pagina, int tamano);

    /** Jornales del equipo del agricultor (o de un trabajador si viene), más recientes primero. agricultorId null: todos. */
    Pagina<Jornal> paginaDelEquipo(
            Long agricultorId, Long trabajadorId, LocalDate inicio, LocalDate fin, int pagina, int tamano);

    /** Totales con los mismos filtros */
    ResumenJornales resumenDelEquipo(Long agricultorId, Long trabajadorId, LocalDate inicio, LocalDate fin);

    /** Totales de los jornales del trabajador en el mismo rango de fechas. */
    ResumenJornales resumenPorTrabajador(Long trabajadorId, LocalDate inicio, LocalDate fin);

    /**
     * Jornales de este mes (hasta hoy) y del mes anterior, y quiénes tienen jornal hoy, de los trabajadores
     * activos del agricultor. Con agricultorId null (Administrador) cuenta los de todos.
     */
    ResumenJornalesInicio resumenInicio(Long agricultorId, LocalDate hoy);
}

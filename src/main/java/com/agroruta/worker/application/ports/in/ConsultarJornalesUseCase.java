package com.agroruta.worker.application.ports.in;

import com.agroruta.shared.util.Pagina;
import com.agroruta.worker.domain.CultivoInfo;
import com.agroruta.worker.domain.Jornal;
import com.agroruta.worker.domain.PlanillaSemanal;
import com.agroruta.worker.domain.RendimientoTrabajador;
import com.agroruta.worker.domain.ResumenJornales;
import com.agroruta.worker.domain.ResumenJornalesInicio;
import java.time.LocalDate;
import java.util.List;

/** Ver jornales: la planilla, las listas, los resúmenes y el rendimiento. */
public interface ConsultarJornalesUseCase {

    /** La cuadrícula de jornales del equipo entre dos fechas (máximo 16 días). agricultorId null: todos. */
    PlanillaSemanal planilla(Long agricultorId, LocalDate inicio, LocalDate fin);

    /** Rendimiento de cada trabajador entre dos fechas (por defecto, los últimos 90 días) */
    List<RendimientoTrabajador> rendimiento(Long agricultorId, LocalDate inicio, LocalDate fin);

    Jornal buscarPorId(Long id);

    List<Jornal> listarPorTrabajador(Long trabajadorId);

    List<Jornal> listarPorTrabajadorYPeriodo(Long trabajadorId, LocalDate inicio, LocalDate fin);

    List<Jornal> listarPorCultivo(Long cultivoId);

    List<Jornal> listarPorCultivoYPeriodo(Long cultivoId, LocalDate inicio, LocalDate fin);

    /** Cultivos activos del agricultor, para elegir en qué cultivo se trabajó. */
    List<CultivoInfo> cultivosDisponibles(Long agricultorId);

    Pagina<Jornal> paginaPorTrabajador(Long trabajadorId, LocalDate inicio, LocalDate fin, int pagina, int tamano);

    ResumenJornales resumenPorTrabajador(Long trabajadorId, LocalDate inicio, LocalDate fin);

    /** Jornales de todo el equipo (o de un trabajador), por páginas. agricultorId null: todos (Administrador). */
    Pagina<Jornal> paginaDelEquipo(
            Long agricultorId, Long trabajadorId, LocalDate inicio, LocalDate fin, int pagina, int tamano);

    ResumenJornales resumenDelEquipo(Long agricultorId, Long trabajadorId, LocalDate inicio, LocalDate fin);

    /** Conteos de jornales para el Inicio; hoy null = la fecha de Colombia. */
    ResumenJornalesInicio resumenInicio(Long agricultorId, LocalDate hoy);
}

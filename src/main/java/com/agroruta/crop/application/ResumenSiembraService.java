package com.agroruta.crop.application;

import com.agroruta.crop.application.ports.in.ResumenSiembraUseCase;
import com.agroruta.crop.application.ports.in.SiembraUseCase;
import com.agroruta.crop.application.ports.out.CosechaRepository;
import com.agroruta.crop.application.ports.out.FumigacionRepository;
import com.agroruta.crop.application.ports.out.LoteRepository;
import com.agroruta.crop.application.ports.out.SiembraRepository;
import com.agroruta.crop.domain.*;
import com.agroruta.shared.util.ZonaHoraria;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import org.springframework.stereotype.Service;

/** Arma el resumen de una siembra: rendimiento, cosechas por semana, carencia y reentrada. */
@Service
public class ResumenSiembraService implements ResumenSiembraUseCase {

    /** Las fechas de la app son de Colombia */
    static final ZoneId ZONA = ZonaHoraria.COLOMBIA;

    private final SiembraUseCase siembraUseCase;
    private final SiembraRepository siembraRepository;
    private final LoteRepository loteRepository;
    private final CosechaRepository cosechaRepository;
    private final FumigacionRepository fumigacionRepository;
    private final Clock reloj;

    public ResumenSiembraService(
            SiembraUseCase siembraUseCase,
            SiembraRepository siembraRepository,
            LoteRepository loteRepository,
            CosechaRepository cosechaRepository,
            FumigacionRepository fumigacionRepository,
            Clock reloj) {
        this.reloj = reloj;
        this.siembraUseCase = siembraUseCase;
        this.siembraRepository = siembraRepository;
        this.loteRepository = loteRepository;
        this.cosechaRepository = cosechaRepository;
        this.fumigacionRepository = fumigacionRepository;
    }

    public ResumenSiembra resumen(Long siembraId) {
        Siembra siembra = siembraUseCase.buscarSiembraPorId(siembraId);
        Double area =
                loteRepository.findById(siembra.getLoteId()).map(Lote::getArea).orElse(null);
        return CalculadoraResumenSiembra.calcular(
                siembra,
                area,
                cosechaRepository.findBySiembraId(siembraId),
                fumigacionRepository.findBySiembraId(siembraId),
                siembraRepository.findHistorialByLoteId(siembra.getLoteId()),
                cosechaRepository::totalKgBySiembraId,
                LocalDate.now(reloj));
    }
}

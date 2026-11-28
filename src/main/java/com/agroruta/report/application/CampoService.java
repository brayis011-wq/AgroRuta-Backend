package com.agroruta.report.application;

import com.agroruta.report.application.ports.in.CampoUseCase;
import com.agroruta.report.application.ports.out.CampoQueryPort;
import com.agroruta.report.domain.CuadernoCampo;
import com.agroruta.report.domain.GastosGenerales;
import com.agroruta.report.domain.Periodo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CampoService implements CampoUseCase {

    private final CampoQueryPort campo;

    public CampoService(CampoQueryPort campo) {
        this.campo = campo;
    }

    @Override
    public CuadernoCampo cuaderno(Long agricultorId, Long fincaId, Periodo periodo) {
        return new CuadernoCampo(
                campo.aplicaciones(agricultorId, fincaId, periodo),
                fincaId == null ? null : campo.nombreFinca(fincaId));
    }

    @Override
    public GastosGenerales gastosGenerales(Long agricultorId, Periodo periodo) {
        return campo.gastosGenerales(agricultorId, periodo);
    }
}

package com.agroruta.crop.application.ports.out;

import com.agroruta.crop.domain.LimitesDiagnostico;
import java.util.Optional;

/** Los límites del diagnóstico que guardó el administrador (vacío = se usan los del servidor). */
public interface AjustesDiagnosticoRepository {

    Optional<LimitesDiagnostico> guardados();

    void guardar(LimitesDiagnostico limites);
}

package com.agroruta.admin.application;

import com.agroruta.admin.application.ports.in.AnunciosUseCase;
import com.agroruta.admin.application.ports.out.CuentasAdminPort;
import com.agroruta.notification.application.ports.in.BandejaAvisosUseCase;
import com.agroruta.notification.domain.AvisoBandeja;
import com.agroruta.shared.exception.DatoInvalidoException;
import com.agroruta.user.domain.Rol;
import com.agroruta.user.domain.Usuario;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AnunciosService implements AnunciosUseCase {

    static final int MAX_TITULO = 120;
    static final int MAX_MENSAJE = 400;

    private final CuentasAdminPort cuentas;
    private final BandejaAvisosUseCase bandeja;
    private final Clock reloj;

    public AnunciosService(CuentasAdminPort cuentas, BandejaAvisosUseCase bandeja, Clock reloj) {
        this.cuentas = cuentas;
        this.bandeja = bandeja;
        this.reloj = reloj;
    }

    @Override
    public int anunciar(String titulo, String mensaje, Rol paraRol) {
        String t = limpio(titulo, MAX_TITULO, "El título");
        String m = limpio(mensaje, MAX_MENSAJE, "El mensaje");
        // Una etiqueta por anuncio: si se manda dos veces, son dos avisos
        String etiqueta = "anuncio-" + reloj.millis();
        List<Usuario> destino = cuentas.todas().stream()
                .filter(Usuario::isActivo)
                .filter(u -> paraRol == null || u.getRol() == paraRol)
                .toList();
        for (Usuario u : destino) {
            bandeja.avisar(
                    new AvisoBandeja.Nuevo(u.getId(), AvisoBandeja.Tipo.ANUNCIO, t, m, Map.of(), null, etiqueta));
        }
        return destino.size();
    }

    private static String limpio(String texto, int maximo, String nombre) {
        String s = texto == null ? "" : texto.trim();
        if (s.isEmpty()) throw new DatoInvalidoException(nombre + " es obligatorio.");
        if (s.length() > maximo) throw new DatoInvalidoException(nombre + " pasa de " + maximo + " caracteres.");
        return s;
    }
}

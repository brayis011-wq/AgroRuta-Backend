package com.agroruta.finance.infrastructure.web.dto;

import com.agroruta.finance.domain.PreferenciaPrecio;
import java.math.BigDecimal;

/** Respuesta de la API con la misma forma que PreferenciaPrecio: así un cambio en el dominio no cambia el JSON. */
public record PreferenciaPrecioResponse(String cultivo, String producto, BigDecimal precioKg) {

    public static PreferenciaPrecioResponse de(PreferenciaPrecio d) {
        return new PreferenciaPrecioResponse(d.cultivo(), d.producto(), d.precioKg());
    }
}

package com.agroruta.shared.bitacora;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Deja constancia en la bitácora del administrador cuando el endpoint termina bien.
 *
 * <p>{@code detalle} es una expresión SpEL: ve los parámetros del método por su nombre (#id, #request...) y
 * lo que respondió el endpoint como #resultado (el cuerpo, sin el ResponseEntity). Si la expresión falla, se
 * guarda la acción sin detalle: la bitácora nunca hace fallar lo que se está registrando.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EnBitacora {

    /** Código de la acción (USUARIO_ROL, COPIA_RESTAURADA...); el frontend lo traduce */
    String accion();

    /** Texto en español de lo que pasó, como expresión SpEL; vacío = sin detalle */
    String detalle() default "";
}

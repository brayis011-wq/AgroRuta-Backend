package com.agroruta.shared.logging;

import com.agroruta.shared.exception.BusinessException;
import com.agroruta.shared.exception.ResourceNotFoundException;
import com.agroruta.shared.exception.SesionInvalidaException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

/**
 * Traza de los casos de uso (paquetes {@code application}): cuánto tardó cada llamada y qué falló.
 *
 * <ul>
 *   <li>No escribe los argumentos: entre ellos van contraseñas, códigos de verificación y datos
 *       personales. Solo cuántos son.
 *   <li>Con el nivel DEBUG apagado (producción) no mide nada: la llamada pasa directo.
 *   <li>Los errores de negocio (dato inválido, no encontrado, sesión vencida) son respuestas
 *       normales: van en DEBUG. El {@code GlobalExceptionHandler} ya los anota al responder; aquí
 *       solo se registran como error los fallos inesperados.
 * </ul>
 */
@Aspect
@Component
public class LoggingAspect {

    @Around("execution(* com.agroruta..application..*(..))")
    public Object logMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        Logger log = LoggerFactory.getLogger(joinPoint.getSignature().getDeclaringType());
        String metodo = joinPoint.getSignature().getName();
        boolean debug = log.isDebugEnabled();
        if (debug) log.debug("▶ {}() con {} argumento(s)", metodo, joinPoint.getArgs().length);

        long inicio = debug ? System.nanoTime() : 0L;
        try {
            Object resultado = joinPoint.proceed();
            if (debug) log.debug("◀ {}() completado en {} ms", metodo, (System.nanoTime() - inicio) / 1_000_000);
            return resultado;
        } catch (BusinessException
                | ResourceNotFoundException
                | SesionInvalidaException
                | AuthenticationException esperado) {
            if (debug)
                log.debug(
                        "✗ {}() respondió {}: {}", metodo, esperado.getClass().getSimpleName(), esperado.getMessage());
            throw esperado;
        } catch (Exception ex) {
            log.error("✗ {}() lanzó {}: {}", metodo, ex.getClass().getSimpleName(), ex.getMessage());
            throw ex; // el GlobalExceptionHandler arma la respuesta
        }
    }
}

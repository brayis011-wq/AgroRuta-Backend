package com.agroruta.admin.infrastructure.web;

import com.agroruta.admin.application.ports.in.BitacoraUseCase;
import com.agroruta.shared.bitacora.EnBitacora;
import com.agroruta.shared.security.CurrentUser;
import java.lang.reflect.Method;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Anota en la bitácora los endpoints marcados con {@link EnBitacora}, solo cuando terminan bien.
 * Si anotar falla, se deja en el log y la respuesta sale igual.
 */
@Aspect
@Component
public class BitacoraAspect {

    private static final Logger log = LoggerFactory.getLogger(BitacoraAspect.class);
    private static final ExpressionParser SPEL = new SpelExpressionParser();
    private static final ParameterNameDiscoverer NOMBRES = new DefaultParameterNameDiscoverer();

    private final BitacoraUseCase bitacora;

    public BitacoraAspect(BitacoraUseCase bitacora) {
        this.bitacora = bitacora;
    }

    @Around("@annotation(enBitacora)")
    public Object anotar(ProceedingJoinPoint punto, EnBitacora enBitacora) throws Throwable {
        Object resultado = punto.proceed();
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            bitacora.registrar(
                    CurrentUser.id(auth),
                    CurrentUser.nombre(auth),
                    enBitacora.accion(),
                    detalle(enBitacora, punto, resultado));
        } catch (RuntimeException e) {
            log.warn("No se pudo anotar {} en la bitácora: {}", enBitacora.accion(), e.getMessage());
        }
        return resultado;
    }

    private static String detalle(EnBitacora anotacion, ProceedingJoinPoint punto, Object resultado) {
        if (anotacion.detalle().isBlank()) return null;
        try {
            Method metodo = ((MethodSignature) punto.getSignature()).getMethod();
            var contexto = new MethodBasedEvaluationContext(null, metodo, punto.getArgs(), NOMBRES);
            contexto.setVariable("resultado", resultado instanceof ResponseEntity<?> r ? r.getBody() : resultado);
            Object valor = SPEL.parseExpression(anotacion.detalle()).getValue(contexto);
            return valor == null ? null : valor.toString();
        } catch (RuntimeException e) {
            log.warn("Detalle de bitácora inválido para {}: {}", anotacion.accion(), e.getMessage());
            return null;
        }
    }
}

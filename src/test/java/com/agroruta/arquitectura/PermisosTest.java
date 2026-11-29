package com.agroruta.arquitectura;

import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Regla única de permisos: si un endpoint recibe en la URL el id de un dato de la finca, el controlador lo
 * revisa con {@code @PreAuthorize("@ownership...")}. Las excepciones van abajo, cada una con su razón.
 */
class PermisosTest {

    /** Rutas que SecurityConfig ya deja solo al Administrador */
    private static final Set<String> SOLO_ADMINISTRADOR = Set.of("/api/admin", "/api/backups");

    private static final Map<String, String> EXCEPCIONES = Map.of(
            "InventarioController.movimientos",
                    "insumoId es del catálogo común; el caso de uso trae solo lo del usuario",
            "InventarioController.minimo", "insumoId es del catálogo común; el mínimo se guarda para el usuario",
            "JornalController.porCultivo", "solo devuelve los jornales de los trabajadores del usuario",
            "BandejaAvisosController.marcarLeido", "bandeja personal: el caso de uso filtra por el usuario",
            "AuthController.cerrarSesion", "sesión propia: el caso de uso revisa que sea del usuario",
            "ComprobantePagoController.verificar", "público a propósito: lo protege el token firmado del QR");

    @Test
    void cadaIdDeLaUrlSeRevisaConOwnership() {
        Set<String> sinRevisar = new TreeSet<>();
        var clases = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.agroruta");
        for (JavaClass clase : clases) {
            if (!clase.isAnnotatedWith(RestController.class)) continue;
            Class<?> controlador = clase.reflect();
            if (soloAdministrador(controlador) || controlador.isAnnotationPresent(PreAuthorize.class)) continue;
            for (Method metodo : controlador.getDeclaredMethods()) {
                if (!AnnotatedElementUtils.hasAnnotation(metodo, RequestMapping.class)) continue;
                boolean conId = Arrays.stream(metodo.getParameters()).anyMatch(PermisosTest::esIdDeLaUrl);
                String nombre = controlador.getSimpleName() + "." + metodo.getName();
                if (conId && !metodo.isAnnotationPresent(PreAuthorize.class) && !EXCEPCIONES.containsKey(nombre)) {
                    sinRevisar.add(nombre);
                }
            }
        }
        assertThat(sinRevisar)
                .as("Endpoints con id en la URL sin @PreAuthorize(\"@ownership...\"): agrégalo o explica la excepción")
                .isEmpty();
    }

    private static boolean esIdDeLaUrl(Parameter p) {
        return p.isAnnotationPresent(PathVariable.class) && p.getType() == Long.class;
    }

    private static boolean soloAdministrador(Class<?> controlador) {
        RequestMapping ruta = controlador.getAnnotation(RequestMapping.class);
        if (ruta == null) return false;
        return Arrays.stream(ruta.value())
                .anyMatch(r -> SOLO_ADMINISTRADOR.stream().anyMatch(r::startsWith));
    }
}

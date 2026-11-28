package com.agroruta.arquitectura;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reglas de la arquitectura hexagonal de AgroRuta. Cada módulo (crop, worker, finance...) tiene
 * domain, application (con ports/in y ports/out) e infrastructure. Si una regla falla, el mensaje
 * dice qué clase la rompe; la idea es arreglar el código, no aflojar la regla.
 */
class ArquitecturaTest {

    private static final String BASE = "com.agroruta";

    /** Módulos de negocio; shared es lo común y no cuenta como módulo. */
    private static final List<String> MODULOS = List.of(
            "admin",
            "agriculturalinput",
            "backup",
            "configuration",
            "crop",
            "finance",
            "inventory",
            "notification",
            "portal",
            "report",
            "user",
            "weather",
            "worker");

    private static JavaClasses clases;

    @BeforeAll
    static void importar() {
        clases = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages(BASE);
    }

    @Test
    void elDominioNoDependeDeFrameworksNiDeOtrasCapas() {
        noClasses()
                .that()
                .resideInAPackage("..domain..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..",
                        "jakarta.persistence..",
                        "jakarta.servlet..",
                        "com.fasterxml..",
                        "..application..",
                        "..infrastructure..")
                .because("el dominio es Java puro: reglas de negocio sin base de datos ni web")
                .check(clases);
    }

    @Test
    void laAplicacionNoConoceLaInfraestructura() {
        noClasses()
                .that()
                .resideInAPackage("..application..")
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "..infrastructure..",
                        "org.springframework.web..",
                        "org.springframework.http..",
                        "org.springframework.data..",
                        "org.springframework.jdbc..",
                        "jakarta.persistence..",
                        "jakarta.servlet..")
                .because("la aplicación habla con el exterior solo por sus puertos de salida")
                .check(clases);
    }

    @Test
    void losControladoresNoUsanPuertosDeSalida() {
        noClasses()
                .that()
                .resideInAPackage("..infrastructure.web..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage("..application.ports.out..")
                .because("la web entra por los casos de uso (ports.in), no directo a la base de datos")
                .check(clases);
    }

    @Test
    void losControladoresDependenDeCasosDeUsoNoDeServiciosConcretos() {
        noClasses()
                .that()
                .resideInAPackage("..infrastructure.web..")
                .should()
                .dependOnClassesThat()
                .resideInAPackage(BASE + ".*.application")
                .because("un controlador conoce la interfaz del caso de uso, no su implementación")
                .check(clases);
    }

    /**
     * De otro módulo se puede usar su dominio y sus casos de uso. Sus puertos de salida solo desde
     * infraestructura (un adaptador que lo implementa o que lo llama), y nunca su infraestructura
     * ni sus servicios concretos.
     */
    @Test
    void losModulosSeHablanPorSusPuertos() {
        List<ArchRule> reglas = new ArrayList<>();
        for (String modulo : MODULOS) {
            String propio = BASE + "." + modulo + "..";
            reglas.add(noClasses()
                    .that()
                    .resideOutsideOfPackage(propio)
                    .should()
                    .dependOnClassesThat()
                    .resideInAnyPackage(BASE + "." + modulo + ".infrastructure..", BASE + "." + modulo + ".application")
                    .as("Nadie fuera de " + modulo + " usa su infraestructura ni sus servicios concretos"));
            reglas.add(noClasses()
                    .that()
                    .resideOutsideOfPackage(propio)
                    .and()
                    .resideInAPackage("..application..")
                    .should()
                    .dependOnClassesThat()
                    .resideInAPackage(BASE + "." + modulo + ".application.ports.out..")
                    .as("La aplicación de otro módulo no usa los puertos de salida de " + modulo));
        }
        List<String> fallos = new ArrayList<>();
        for (ArchRule regla : reglas) {
            var resultado = regla.evaluate(clases);
            if (resultado.hasViolation())
                fallos.add(resultado.getFailureReport().toString());
        }
        assertThat(fallos)
                .as("Dependencias entre módulos que no pasan por los puertos")
                .isEmpty();
    }

    @Test
    void elDominioNoTieneSettersPublicos() {
        methods()
                .that()
                .areDeclaredInClassesThat()
                .resideInAPackage("..domain..")
                .and()
                .haveNameMatching("set[A-Z].*")
                .should()
                .notHaveModifier(JavaModifier.PUBLIC)
                .because("el estado del dominio cambia con métodos que cuidan sus reglas, no con setters")
                .allowEmptyShould(true)
                .check(clases);
    }

    @Test
    void laHoraSaleDelRelojInyectado() {
        List<Class<?>> tiposDeTiempo = List.of(
                LocalDate.class,
                LocalDateTime.class,
                LocalTime.class,
                Instant.class,
                ZonedDateTime.class,
                OffsetDateTime.class,
                YearMonth.class);
        for (Class<?> tipo : tiposDeTiempo) {
            noClasses()
                    .should()
                    .callMethod(tipo, "now")
                    .orShould()
                    .callMethod(tipo, "now", ZoneId.class)
                    .because("la hora sale del Clock de RelojConfig, así las pruebas la pueden fijar")
                    .check(clases);
        }
    }

    @Test
    void losControladoresNoDevuelvenObjetosDelDominio() {
        Set<String> fallos = new TreeSet<>();
        for (JavaClass clase : clases) {
            if (!clase.isAnnotatedWith(RestController.class)) continue;
            for (Method metodo : clase.reflect().getDeclaredMethods()) {
                if (!java.lang.reflect.Modifier.isPublic(metodo.getModifiers())) continue;
                List<Class<?>> usados = new ArrayList<>();
                tiposDentro(metodo.getGenericReturnType(), usados);
                for (Class<?> usado : usados) {
                    String paquete = usado.getPackageName();
                    if (paquete.startsWith(BASE) && paquete.contains(".domain")) {
                        fallos.add(
                                clase.getSimpleName() + "." + metodo.getName() + " devuelve " + usado.getSimpleName());
                    }
                }
            }
        }
        assertThat(fallos)
                .as("La API responde con DTOs de infrastructure.web.dto; así un cambio en el dominio no"
                        + " cambia lo que recibe el frontend")
                .isEmpty();
    }

    private static void tiposDentro(Type tipo, List<Class<?>> acumulado) {
        if (tipo instanceof Class<?> clase) {
            if (clase.isArray()) tiposDentro(clase.getComponentType(), acumulado);
            else acumulado.add(clase);
        } else if (tipo instanceof ParameterizedType parametrizado) {
            tiposDentro(parametrizado.getRawType(), acumulado);
            for (Type argumento : parametrizado.getActualTypeArguments()) tiposDentro(argumento, acumulado);
        } else if (tipo instanceof WildcardType comodin) {
            for (Type limite : comodin.getUpperBounds()) tiposDentro(limite, acumulado);
        }
    }
}

# 5. Evidencia de buenas prácticas aplicadas

Cada práctica indica **dónde** está y **cómo** se comprueba, para que se pueda auditar sin creer en la palabra.
Las rutas son relativas a `backend/` o `frontend/`.

## 5.1 Arquitectura y diseño

| Práctica | Evidencia | Verificación |
|---|---|---|
| Arquitectura hexagonal (puertos y adaptadores) por módulo | `src/main/java/com/agroruta/<módulo>/{domain,application,infrastructure}`; `application/ports/in` y `ports/out` | `ArquitecturaTest` (ArchUnit) falla si una capa usa la que no debe |
| Dominio rico sin dependencias de framework | `Siembra.avanzarEtapa()`, `Nomina.aprobar()`, `CalendarioCultivo`, `CalculadoraCostosSiembra`; sin setters públicos (`reconstituir()`) | pruebas de dominio puras (sin Spring) |
| Principios SOLID: responsabilidad única e inversión de dependencias | servicios por caso de uso (`JornalService`, `ConsultaJornalesService`, `RecolectoresCosechaService`); los servicios dependen de interfaces (`*Repository`, `*Port`) | ArchUnit + revisión |
| Inyección de dependencias por constructor | es la norma del proyecto; en esta revisión se quitaron 8 inyecciones opcionales por *setter* en 6 servicios (quedan 3 clases, ver doc. 06) | `grep -rn "Autowired(required" src/main` |
| DTOs separados de las entidades | `infrastructure/web/dto/*` (records) | ningún controlador devuelve una entidad JPA |
| Módulos desacoplados por eventos | `shared/evento` (`PagoRegistrado`, `CuentaBloqueada`…) + listeners de `notification` | pruebas de los listeners |
| Configuración tipada y externa (12-factor) | `JwtProperties`, `SesionProperties`, `ClimaProperties`; `${VAR:defecto}` en `application.properties` | la misma imagen corre en Docker local y Render |
| Reloj inyectado (`Clock`) | `RelojConfig`; ningún `now()` sin reloj | pruebas con `RelojDePrueba` |
| Frontend por áreas con carga diferida | `app.routes.ts` (`loadComponent`/`loadChildren`), `features/*/data`, `core/*` | presupuestos de tamaño en `angular.json` |
| Detección de cambios `OnPush` y señales | 93 de 98 componentes con `ChangeDetectionStrategy.OnPush` (los 5 restantes son contenedores con `router-outlet`) | `grep -rL OnPush src/app --include=*.ts` |

## 5.2 Seguridad (referencia: OWASP Top 10 y ASVS)

| Riesgo OWASP | Práctica | Evidencia |
|---|---|---|
| A01 Control de acceso roto | Reglas por ruta y rol + una regla única de propiedad por id (`@ownership`) | `SecurityConfig`, `OwnershipChecker`, `PermisosTest` |
| A02 Fallas criptográficas | BCrypt para contraseñas; JWT firmado; TLS a la base; copia diaria cifrada con GPG | `AuthProviderConfig`, `JwtService`, `copia-diaria.yml` |
| A03 Inyección | JPA/JPQL con parámetros, `JdbcTemplate` con `?`; Bean Validation en los DTOs | repositorios, `@Valid` en controladores |
| A04 Diseño inseguro | Bloqueo tras intentos fallidos, 2FA TOTP, enlaces de un solo uso con vencimiento, tope diario de IA | `IntentosLogin`, `SegundoFactorService`, `DiagnosticoPlagaService` |
| A05 Configuración insegura | Swagger apagado en producción; Actuator solo `health` público; CSP, `X-Frame-Options: DENY`, `Referrer-Policy` | `application-prod.properties`, `nginx.conf`, `public/_headers` |
| A07 Fallas de autenticación | JWT de 15 min solo en memoria (no en `localStorage`); sesión en cookie `httpOnly`, `Secure`, `Path=/api/auth`, rotada en cada renovación; cierre de sesiones por dispositivo | `auth.service.ts`, `CookieSesion`, `SesionService` |
| A08 Integridad de datos | Comprobantes con QR firmado; claves de idempotencia (`X-Idempotency-Key`) contra envíos duplicados | `ComprobantePagoController`, `EnvioUnicoInterceptor` |
| A09 Registro y monitoreo | `traceId` por petición; bitácora de acciones del administrador; **sin secretos en los logs** (corregido en esta revisión) | `MdcKeys`, `@EnBitacora`, `OpenWeatherAdapter.sinClave`, `LoggingAspect` |
| CI/CD | Permisos mínimos del `GITHUB_TOKEN`; secretos como variables de entorno; `npm audit` en el CI | `.github/workflows/*.yml` |

## 5.3 Rendimiento

| Práctica | Evidencia |
|---|---|
| Sin consultas N+1 en las pantallas grandes | `default_batch_fetch_size=50`; consultas por lotes `findBySiembraIds`, `findByFincaIds`, `findHistorialByLoteIds`, `buscarDisponiblesParaNominaDe` |
| Índices para las consultas frecuentes | migración `V14__huerfanos_e_indices.sql` (siembra, lote, finca, fecha) |
| Paginación en listas largas | `/workdays/page`, `/payrolls/page`, `/payments/page` (`Pagina`) |
| Transacciones de solo lectura en consultas | `@Transactional(readOnly = true)` en servicios de lectura |
| Pool de conexiones acotado | Hikari 10 conexiones (`application-prod.properties`) |
| Front ligero | carga diferida por ruta, `OnPush`, caché HTTP propia (`cache-interceptor`), imágenes reducidas antes de subir |
| Pruebas de carga | `jmeter/plans/agroruta-{smoke,load,stress}.jmx`, métricas en Prometheus (`monitoring/prometheus.yml`) |

## 5.4 Calidad del código y pruebas

| Práctica | Evidencia | Cifra |
|---|---|---|
| Formato automático | Spotless (Palantir) en backend; Prettier en frontend; ambos se revisan en el CI | 0 archivos sin formato |
| Análisis estático | ESLint + angular-eslint (incluye accesibilidad) con `maxWarnings: 0`; SonarQube configurado | 0 avisos |
| Pruebas unitarias backend | JUnit 5 + Mockito, AssertJ | 1 722 pruebas |
| Pruebas con base real | Testcontainers MySQL (`integracion/*ConBaseRealTest`, `EsquemaYMigracionesTest`) | corren también en GitHub Actions |
| Pruebas de arquitectura y permisos | `ArquitecturaTest`, `PermisosTest` | — |
| Cobertura mínima obligatoria | JaCoCo `check`: líneas ≥ 80 %, ramas ≥ 60 % (el build falla por debajo) 81,7 % / 66,1 % (30-nov-2026) |
| Pruebas frontend | Vitest (componentes, servicios, guardas, interceptores) | 998 pruebas, 124 archivos |
| Pruebas de extremo a extremo | Playwright: `e2e/humo.spec.ts` en el CI, más `reports`, `settings`, `workers` | — |
| Migraciones versionadas y ensayadas | Flyway V1–V25; se ensayan en TiDB local antes de producción | `EsquemaYMigracionesTest` |

## 5.5 Proceso y despliegue

| Práctica | Evidencia |
|---|---|
| Control de versiones con ramas y pull requests | repos `AgroRuta-Backend` y `AgroRuta-Frontend`; una rama por mejora; merge commit |
| Integración continua | `pruebas.yml` en ambos repos: formato, lint, pruebas, cobertura, build, `npm audit`, humo e2e |
| Despliegue continuo | Render despliega `main` del backend; Cloudflare publica el frontend; vistas previas por rama (`wrangler preview`) |
| Orden de despliegue seguro | backend antes que frontend; migraciones compatibles hacia atrás |
| Copias de seguridad fuera del proveedor | copia diaria cifrada en GitHub (30 días) + esquema sin datos para comparar |
| Tareas programadas externas | `alertas-diarias.yml` (resumen y limpieza) |
| Documentación viva | este directorio `docs/`, `FASE-4.md`, comentarios que explican el *porqué* |

## 5.6 Usabilidad, accesibilidad e internacionalización

| Práctica | Evidencia |
|---|---|
| Diseño para celular primero, PWA instalable | `manifest.webmanifest`, iconos *maskable*, barra inferior en móvil |
| Funciona sin conexión | `public/sw.js`, `ColaSinConexionService` (IndexedDB), `PrecargaDatosService` |
| Accesibilidad | roles ARIA en diálogos (`role="dialog"`, `aria-modal`), Escape cierra, velos enfocables, `aria-label` en botones de icono; lint de accesibilidad sin avisos |
| Dos idiomas | `public/i18n/es.json`, `en.json`; formatos `es-CO`; hora de Colombia en servidor y base |
| Modo claro y oscuro | `TemaService` |
| Mensajes de error comprensibles | `GlobalExceptionHandler` con códigos `AGR-xxx` y textos en español sencillo |

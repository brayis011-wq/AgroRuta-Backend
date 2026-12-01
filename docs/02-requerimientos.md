# 2. Requerimientos

Formato inspirado en ISO/IEC/IEEE 29148. Prioridad con MoSCoW (**M** debe, **S** debería, **C** podría).
Cada requerimiento indica dónde está implementado para que se pueda comprobar. Todas las rutas de la API
empiezan por `/api`.

## 2.1 Requerimientos funcionales

### Cuenta y acceso (RF-ACC)

| ID | Requerimiento | Actor | Prio. | Implementación |
|---|---|---|---|---|
| RF-ACC-01 | Registrarse con nombre, correo, cédula y contraseña, eligiendo rol Agricultor o Trabajador. | Visitante | M | `POST /auth/register` · `/auth/register` |
| RF-ACC-02 | Confirmar el correo con un enlace antes del primer ingreso, y pedir que se reenvíe. | Visitante | M | `POST /auth/verify`, `/auth/resend-verification` |
| RF-ACC-03 | Iniciar sesión; la cuenta se bloquea un tiempo tras varios intentos fallidos. | Todos | M | `POST /auth/login`, `IntentosLogin`, `BloqueoLogin` |
| RF-ACC-04 | Mantener la sesión sin pedir la contraseña (renovación con cookie) y cerrarla. | Todos | M | `POST /auth/refresh`, `/auth/logout` |
| RF-ACC-05 | Recuperar la contraseña con un enlace de un solo uso enviado al correo. | Visitante | M | `POST /auth/forgot-password`, `/auth/reset-password` |
| RF-ACC-06 | Activar o quitar la verificación en dos pasos (TOTP). | Todos | S | `/configuration/security/2fa/**` |
| RF-ACC-07 | Ver las sesiones abiertas por dispositivo y cerrar una o todas las demás. | Todos | S | `GET/DELETE /auth/sessions`, `POST /auth/sessions/close-others` |
| RF-ACC-08 | Editar el perfil (datos y foto) y cambiar la contraseña. | Todos | M | `/configuration/profile` |
| RF-ACC-09 | Elegir idioma (es/en), tema (claro/oscuro) y qué avisos llegan por correo. | Todos | S | `LanguageService`, `TemaService`, `/notifications/preferences` |

### Cultivo (RF-CUL)

| ID | Requerimiento | Actor | Prio. | Implementación |
|---|---|---|---|---|
| RF-CUL-01 | Crear, editar y eliminar fincas con ubicación en el mapa. | Agricultor | M | `/farms/**` · `/crops/new-farm`, `/crops/farm/:id` |
| RF-CUL-02 | Crear lotes de una finca, dibujar su contorno, activarlos o eliminarlos. | Agricultor | M | `/plots/**` (`PATCH /{id}/geometry`) |
| RF-CUL-03 | Iniciar una siembra en un lote (cultivo, variedad, fecha, plantas); solo una en curso por lote. | Agricultor | M | `POST /plantings` |
| RF-CUL-04 | Avanzar o retroceder la etapa de la siembra y finalizarla; ver el historial de etapas y temporadas. | Agricultor | M | `PATCH /plantings/{id}/advance-stage`, `/revert-stage`, `/finish` |
| RF-CUL-05 | Registrar actividades (poda, riego, deshierbe…) con insumo, cantidad y costo. | Agricultor | M | `/activities/**` |
| RF-CUL-06 | Registrar fumigaciones con producto, dosis, carencia y reentrada. | Agricultor | M | `/sprayings/**` |
| RF-CUL-07 | Registrar cosechas por calidad (primera, segunda, tercera) y quiénes la recogieron; avisar si se cosecha en carencia. | Agricultor | M | `/harvests/**` |
| RF-CUL-08 | Programar labores que se repiten y ver cuáles tocan hoy, mañana o están atrasadas. | Agricultor | S | `/plantings/{id}/recurring` |
| RF-CUL-09 | Ver el calendario de la siembra o de toda la finca con fechas estimadas según temporadas anteriores. | Agricultor | S | `GET /plantings/{id}/calendar`, `/farms/{id}/calendar` |
| RF-CUL-10 | Definir un presupuesto por temporada y avisar cuando se acerca o se pasa. | Agricultor | S | `/plantings/{id}/budget` |
| RF-CUL-11 | Anotar la lluvia diaria de la finca. | Agricultor | C | `/farms/{id}/rain/**` |
| RF-CUL-12 | Diagnosticar plagas o enfermedades con una foto (IA) con tope diario por persona. | Agricultor | C | `/plantings/{id}/diagnoses` |
| RF-CUL-13 | Ver el resumen de la siembra (hoy, historial, costos) en una ficha. | Agricultor | M | `GET /plantings/{id}/summary` |

### Equipo de trabajo (RF-EQU)

| ID | Requerimiento | Actor | Prio. | Implementación |
|---|---|---|---|---|
| RF-EQU-01 | Registrar trabajadores (cédula, contrato, modalidad de pago), suspenderlos, desactivarlos o reactivarlos. | Agricultor | M | `/workers/**` |
| RF-EQU-02 | Administrar cargos con salario base y labores propias o comunes. | Agricultor | M | `/positions/**`, `/labors/**` |
| RF-EQU-03 | Registrar jornales uno a uno o por planilla semanal, con labores y kilos. | Agricultor | M | `POST /workdays`, `/workdays/batch`, `GET /workdays/sheet` |
| RF-EQU-04 | Generar la nómina de un trabajador o de todo el equipo para un periodo; aprobar, anular, reactivar y corregir. | Agricultor | M | `/payrolls/**` |
| RF-EQU-05 | Registrar pagos (uno o varios) y descargar el comprobante en PDF con QR. | Agricultor | M | `/payments/**`, `GET /payments/{id}/receipt` |
| RF-EQU-06 | Verificar un comprobante escaneando su QR, sin iniciar sesión. | Visitante | S | `GET /public/receipts/{id}` · `/receipt/:id/:code` |
| RF-EQU-07 | Ver el rendimiento por trabajador (jornales, kilos). | Agricultor | S | `GET /workdays/yield` |
| RF-EQU-08 | Aprobar o rechazar el acceso de un trabajador al portal. | Agricultor | M | `PATCH /workers/{id}/access/approve|reject` |
| RF-EQU-09 | Como trabajador, pedir acceso y consultar sus jornales, nóminas y pagos (con comprobante). | Trabajador | M | `/portal/**` |

### Finanzas e inventario (RF-FIN)

| ID | Requerimiento | Actor | Prio. | Implementación |
|---|---|---|---|---|
| RF-FIN-01 | Registrar ventas de lo cosechado (comprador, kilos, precio, método de pago) sin vender más de lo cosechado. | Agricultor | M | `/sales/**`, `GET /sales/harvest-stock` |
| RF-FIN-02 | Registrar abonos a una venta y ver el saldo por cobrar. | Agricultor | M | `POST /sales/{id}/payments` |
| RF-FIN-03 | Registrar gastos de la finca por categoría y ver el resumen. | Agricultor | M | `/farm-expenses/**` |
| RF-FIN-04 | Llevar la bodega: compras, ajustes, movimientos, stock mínimo y costo promedio. | Agricultor | S | `/inventory/**` |
| RF-FIN-05 | Consultar precios de referencia SIPSA y guardar precios propios. | Agricultor | S | `/reference-prices/**` |

### Reportes (RF-REP)

| ID | Requerimiento | Actor | Prio. | Implementación |
|---|---|---|---|---|
| RF-REP-01 | Reportes de nómina, cultivos, costos y rentabilidad por periodo, en pantalla y PDF. | Agricultor / Admin | M | `/reports/payroll`, `/crops`, `/costs`, `/profitability` |
| RF-REP-02 | Cuaderno de campo (trazabilidad) y reporte completo. | Agricultor | S | `/reports/field-book`, `/reports/full` |

### Avisos (RF-AVI)

| ID | Requerimiento | Actor | Prio. | Implementación |
|---|---|---|---|---|
| RF-AVI-01 | Enviar cada mañana un resumen con labores, carencias, reentradas, bodega, presupuesto y clima. | Sistema | S | `POST /jobs/daily-alerts` (GitHub Actions) |
| RF-AVI-02 | Notificaciones push en el navegador o celular. | Todos | S | `/notifications/push/**` |
| RF-AVI-03 | Bandeja de avisos en la app con no leídos. | Todos | S | `/notifications/inbox/**` |
| RF-AVI-04 | Clima actual, pronóstico y consejos por finca. | Agricultor | S | `/weather/**`, `/weather/advice` |

### Administración (RF-ADM)

| ID | Requerimiento | Actor | Prio. | Implementación |
|---|---|---|---|---|
| RF-ADM-01 | Ver el resumen de la plataforma, usuarios y agricultores; activar o desactivar y cambiar el rol. | Admin | M | `/admin/summary`, `/admin/users/**`, `/admin/farmers/**` |
| RF-ADM-02 | Mantener el catálogo de cultivos y variedades y el de insumos agrícolas. | Admin | M | `/crop-catalog/**`, `/agricultural-inputs/**` |
| RF-ADM-03 | Crear, descargar, restaurar y borrar copias de seguridad. | Admin | M | `/backups/**` |
| RF-ADM-04 | Consultar la bitácora de acciones sensibles. | Admin | S | `GET /admin/log` (`@EnBitacora`) |
| RF-ADM-05 | Desbloquear cuentas, cerrar sesiones de un usuario y reenviar enlaces de contraseña o verificación. | Admin | S | `/admin/locked`, `/admin/users/{id}/sessions` |
| RF-ADM-06 | Ver el estado del sistema y el uso de la app; publicar anuncios; ajustar los límites de la IA. | Admin | S | `/admin/system`, `/usage`, `/announcements`, `/diagnosis-limits` |

## 2.2 Requerimientos no funcionales

Clasificados con las características de calidad de ISO/IEC 25010.

| ID | Característica | Requerimiento | Cómo se cumple / verifica |
|---|---|---|---|
| RNF-01 | Seguridad – confidencialidad | Cada usuario solo ve y cambia sus datos; el trabajador solo lo suyo. | Reglas por ruta en `SecurityConfig`; regla única de propiedad (`OwnershipChecker`, `@ownership`); `PermisosTest` recorre todos los endpoints con ids. |
| RNF-02 | Seguridad – autenticidad | Contraseñas con BCrypt; token de acceso JWT de 15 min solo en memoria; sesión renovable en cookie `httpOnly`, `Secure`, `Path=/api/auth`; 2FA TOTP opcional. | `AuthProviderConfig`, `JwtService`, `CookieSesion`, `SegundoFactorService`. |
| RNF-03 | Seguridad – integridad | Validación de entradas (Bean Validation), errores uniformes sin detalles internos, protección contra envíos duplicados, CSP y cabeceras seguras. | `GlobalExceptionHandler`, `EnvioUnicoInterceptor`, `nginx.conf` / Worker. |
| RNF-04 | Seguridad – trazabilidad | Las acciones del administrador quedan en bitácora; logs con `traceId` por petición; los secretos no van a los logs. | `BitacoraAspect`, `MdcKeys`, `LoggingAspect` (sin argumentos), `OpenWeatherAdapter.sinClave`. |
| RNF-05 | Disponibilidad / tolerancia | La app abre y registra sin conexión; lo pendiente se envía al volver la señal. | Service worker propio (`public/sw.js`), cola en IndexedDB (`ColaSinConexionService`), precarga (`PrecargaDatosService`, `PrecargaSinConexion`). Probado con Playwright en Chrome. |
| RNF-06 | Fiabilidad – recuperabilidad | Copia diaria de la base fuera de Render, cifrada (GPG) por 30 días, y copias desde el panel. | `.github/workflows/copia-diaria.yml`, módulo `backup`. |
| RNF-07 | Eficiencia – tiempo de respuesta | Las pantallas de uso diario responden en < 1 s con datos normales; sin consultas N+1. | `default_batch_fetch_size=50`, consultas por lotes (`findBySiembraIds`, `findByFincaIds`…), índices (V14), JMeter (`jmeter/plans`). |
| RNF-08 | Eficiencia – recursos | Pool de 10 conexiones; front con carga diferida por ruta y presupuesto de tamaño (inicial < 1 MB). | `application-prod.properties`, `angular.json` (budgets), rutas `loadComponent`/`loadChildren`. |
| RNF-09 | Usabilidad | Interfaz en español sencillo, pensada para celular; atajos de teclado; buscador global. | Componentes `shared/search`, `layout`; i18n `@ngx-translate`. |
| RNF-10 | Accesibilidad | Navegable con teclado y lector de pantalla (WCAG 2.2 AA como meta). | Reglas `@angular-eslint/template` de accesibilidad con **0 avisos** (el CI falla si aparece uno). |
| RNF-11 | Mantenibilidad – modularidad | Arquitectura hexagonal por módulos; los módulos se hablan por puertos. | `ArquitecturaTest` (ArchUnit). |
| RNF-12 | Mantenibilidad – analizabilidad | Formato y estilo automáticos; cobertura medida. | Spotless (Palantir) y Prettier/ESLint en el CI; JaCoCo; SonarQube configurado. |
| RNF-13 | Mantenibilidad – capacidad de prueba | Pruebas unitarias, de integración con base real y e2e en cada PR. | JUnit 5 + Mockito + Testcontainers; Vitest; Playwright (`e2e/humo.spec.ts`). |
| RNF-14 | Portabilidad | Se ejecuta con Docker Compose en local y en la nube sin cambiar código (configuración por variables de entorno). | `docker-compose.yml`, `Dockerfile`s, `application*.properties` con `${VAR:defecto}`. |
| RNF-15 | Compatibilidad | Funciona en Chrome, Edge, Firefox y Safari recientes, en celular y escritorio; instalable como PWA. | `manifest.webmanifest`, pruebas e2e en Chromium. |
| RNF-16 | Internacionalización | Textos en español e inglés; fechas y dinero en formato `es-CO` y hora de Colombia. | `public/i18n/*.json`, `ZonaHoraria.COLOMBIA`, `ZonaBaseDatosConfig`. |
| RNF-17 | Privacidad | Política de privacidad publicada; datos mínimos; borrado lógico donde hay historial contable. | Ruta `/privacy`; migración V6. |

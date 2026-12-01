# 4. Arquitectura y diagramas

## 4.1 Tecnologías

| Capa | Tecnología | Versión |
|---|---|---|
| Frontend | Angular (componentes standalone, señales, `OnPush`), RxJS, `@ngx-translate`, Leaflet + Leaflet.draw | 21.2 |
| Backend | Java, Spring Boot (Web MVC, Security, Data JPA, Validation, Actuator), Flyway, JJWT, PDFBox, ZXing | Java 21, Boot 4.0.10 |
| Base de datos | TiDB Cloud (compatible con MySQL) en producción; MySQL 8 en Docker local | — |
| Pruebas | JUnit 5, Mockito, ArchUnit, Testcontainers (MySQL); Vitest; Playwright | — |
| Calidad | Spotless (Palantir Java Format), ESLint + angular-eslint, Prettier, JaCoCo, SonarQube | — |
| Infraestructura | Cloudflare Workers (frontend y proxy `/api`), Render (backend en Docker), GitHub Actions (CI y tareas) | — |
| Observabilidad | Logback con `traceId`, Actuator + Prometheus, JMeter para carga | — |
| Servicios externos | OpenWeatherMap, SIPSA-DANE (SOAP), Google Gemini, Gmail API, Web Push (VAPID), Nominatim | — |

## 4.2 Despliegue

```mermaid
flowchart LR
    subgraph Usuario
        N[Navegador / PWA instalada<br/>service worker + IndexedDB]
    end
    subgraph Cloudflare
        W[Worker "app"<br/>sirve Angular y reenvía /api/*]
    end
    subgraph Render
        B[Backend Spring Boot<br/>contenedor Docker]
    end
    subgraph TiDB_Cloud[TiDB Cloud]
        DB[(Base AgroRuta)]
    end
    subgraph GitHub
        GA[GitHub Actions<br/>CI · resumen diario · copia diaria]
    end
    PC[PC del agricultor<br/>tarea programada SIPSA]

    N -- HTTPS mismo dominio --> W
    W -- /api/* --> B
    B -- JDBC TLS --> DB
    GA -- POST /api/jobs/* --> B
    GA -- mysqldump cifrado --> DB
    PC -- sube precios --> B
    B --> OW[OpenWeatherMap]
    B --> GE[Gemini]
    B --> GM[Gmail API]
    B --> WP[Servicio Web Push]
```

Por qué así: el frontend y la API comparten dominio a través del Worker, así la cookie de sesión es de primera
parte y no hace falta abrir CORS en producción. Render gratis se duerme, por eso las tareas diarias las dispara
GitHub Actions y no un `@Scheduled`. El DANE bloquea las IP de la nube, por eso los precios SIPSA se suben desde
el PC.

## 4.3 Arquitectura del backend (hexagonal por módulos)

Cada módulo (`crop`, `worker`, `finance`, `inventory`, `report`, `notification`, `user`, `admin`, `portal`,
`weather`, `backup`, `configuration`, `agriculturalinput`) tiene tres capas:

```mermaid
flowchart TB
    subgraph infrastructure
        WEB[web: controladores REST + DTOs]
        PER[persistence: entidades JPA, repositorios Spring Data, JDBC]
        ADP[adapter: clientes HTTP, PDF, correo, otros módulos]
    end
    subgraph application
        IN[ports/in: casos de uso]
        SVC[servicios @Transactional]
        OUT[ports/out: repositorios y puertos]
    end
    subgraph domain
        DOM[entidades y reglas puras<br/>Siembra, Nomina, CalendarioCultivo…]
    end
    WEB --> IN
    IN -.implementa.- SVC
    SVC --> DOM
    SVC --> OUT
    PER -.implementa.- OUT
    ADP -.implementa.- OUT
```

Reglas comprobadas con ArchUnit (`ArquitecturaTest`): el dominio no depende de Spring ni de la infraestructura;
la aplicación no conoce controladores ni entidades JPA; un módulo usa otro solo por sus puertos. `shared` tiene lo
transversal: seguridad, errores (`GlobalExceptionHandler`), logging, reloj, bitácora y envíos únicos.

## 4.4 Arquitectura del frontend

```mermaid
flowchart TB
    R[app.routes: rutas con carga diferida y guardas por rol] --> F[features/*<br/>pantallas por área]
    F --> FD[features/*/data<br/>servicios de cada área]
    F --> S[shared<br/>buscador, diálogos, componentes comunes]
    FD --> CD[core/data<br/>servicios compartidos]
    CD --> I[core/interceptors<br/>JWT · caché · actividad · logging · URL de la API]
    I --> API[(API /api)]
    F --> CS[core/services<br/>auth, tema, idioma, avisos…]
    F --> OFF[core/offline<br/>cola IndexedDB · precarga]
```

## 4.5 Modelo de datos (principal)

```mermaid
erDiagram
    usuarios ||--o{ fincas : "agricultor_id"
    fincas ||--o{ lotes : ""
    lotes ||--o{ siembras : ""
    variedades_cultivo ||--o{ siembras : ""
    tipos_cultivo ||--o{ variedades_cultivo : ""
    siembras ||--o{ siembra_etapas : ""
    siembras ||--o{ actividades_cultivo : ""
    siembras ||--o{ fumigaciones : ""
    siembras ||--o{ cosechas : ""
    siembras ||--o{ actividades_programadas : ""
    siembras ||--o| presupuestos_siembra : ""
    siembras ||--o{ diagnosticos_plaga : ""
    siembras ||--o{ ventas : ""
    ventas ||--o{ abonos_venta : ""
    fincas ||--o{ gastos_finca : ""
    fincas ||--o{ lluvias : ""
    insumos_agricolas ||--o{ fumigaciones : ""
    insumos_agricolas ||--o{ movimientos_inventario : ""
    usuarios ||--o{ trabajadores : "agricultor_id"
    usuarios |o--o| trabajadores : "usuario_id (portal)"
    cargos ||--o{ trabajadores : ""
    trabajadores ||--o{ jornales : ""
    jornales }o--o{ actividades : "jornal_actividades"
    nominas }o--o{ jornales : "nomina_jornales"
    trabajadores ||--o{ nominas : ""
    nominas ||--o{ pagos : ""
    usuarios ||--o{ sesiones : ""
    usuarios ||--o| segundo_factor : ""
    usuarios ||--o{ avisos_bandeja : ""
    usuarios ||--o{ suscripciones_push : ""
```

Notas: `actividades` son las labores del equipo (tabla de labores); `jornales.cultivo_id` apunta a la siembra y
`jornales.cosecha_id` a la cosecha cuando el jornal es de recolección. Fincas, lotes y siembras usan borrado
lógico (`eliminado_en`) para no perder el historial de costos. El dinero se guarda en `decimal(14,2)` (V24) y
todas las tablas tienen `creado_en`. El esquema lo crean 25 migraciones de Flyway (V1–V25); Hibernate solo valida.

## 4.6 Estados

```mermaid
stateDiagram-v2
    direction LR
    [*] --> GERMINACION: iniciar siembra
    GERMINACION --> CRECIMIENTO: avanzar
    CRECIMIENTO --> PRODUCCION: avanzar
    PRODUCCION --> COSECHA: avanzar
    CRECIMIENTO --> GERMINACION: retroceder
    PRODUCCION --> CRECIMIENTO: retroceder
    COSECHA --> PRODUCCION: retroceder
    GERMINACION --> FINALIZADO: finalizar
    CRECIMIENTO --> FINALIZADO: finalizar
    PRODUCCION --> FINALIZADO: finalizar
    COSECHA --> FINALIZADO: avanzar o finalizar
    FINALIZADO --> COSECHA: retroceder (reabre la temporada)
    FINALIZADO --> [*]
```

```mermaid
stateDiagram-v2
    direction LR
    [*] --> PENDIENTE: generar
    PENDIENTE --> APROBADA: aprobar
    PENDIENTE --> ANULADA: anular
    APROBADA --> ANULADA: anular
    ANULADA --> PENDIENTE: reactivar
    APROBADA --> PAGADA: registrar pago
    PAGADA --> [*]
```

## 4.7 Secuencias

### Inicio de sesión y renovación del token

```mermaid
sequenceDiagram
    actor U as Usuario
    participant F as Angular
    participant W as Worker Cloudflare
    participant B as Backend
    participant D as Base de datos
    U->>F: correo + contraseña (+ código 2FA)
    F->>W: POST /api/auth/login
    W->>B: reenvía
    B->>D: usuario, intentos, sesión nueva
    B-->>F: JWT 15 min (cuerpo) + Set-Cookie sesión httpOnly Path=/api/auth
    Note over F: el JWT vive solo en memoria
    F->>B: GET /api/... Authorization: Bearer JWT
    B-->>F: 401 al vencer el JWT
    F->>B: POST /api/auth/refresh (cookie)
    B->>D: valida y rota la sesión
    B-->>F: JWT nuevo
    F->>B: repite la petición original
```

### Registro sin conexión

```mermaid
sequenceDiagram
    actor A as Agricultor
    participant F as Angular
    participant Q as Cola IndexedDB
    participant B as Backend
    A->>F: registra una fumigación (sin señal)
    F->>B: POST /api/sprayings
    B--xF: sin respuesta (status 0)
    F->>Q: guarda el envío pendiente
    F-->>A: “Guardado en el teléfono, se enviará”
    Note over F,Q: evento online o reintento cada minuto
    Q->>B: POST /api/sprayings (mismo id de envío)
    B-->>Q: 201 (EnvioUnicoInterceptor evita duplicados)
    Q-->>F: enviados++ → se recarga el historial
```

### Nómina del equipo (después de la optimización)

```mermaid
sequenceDiagram
    actor A as Agricultor
    participant N as NominaService
    participant T as TrabajadorRepository
    participant J as JornalRepository
    participant R as NominaRepository
    A->>N: generarParaTodos(periodo)
    N->>T: equipo del agricultor (1 consulta)
    N->>J: jornales sin nómina de todo el equipo (1 consulta, NOT EXISTS)
    loop por trabajador con jornales
        N->>R: guardar nómina PENDIENTE
    end
    N-->>A: nóminas creadas
```

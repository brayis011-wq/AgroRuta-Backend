# 3. Casos de uso

## 3.1 Diagrama general

Los diagramas están en Mermaid: GitHub, VS Code (con la extensión de Mermaid) y la mayoría de visores de
Markdown los dibujan.

```mermaid
flowchart LR
    V([Visitante])
    A([Agricultor])
    T([Trabajador])
    AD([Administrador])
    GH([GitHub Actions])

    subgraph AgroRuta
        CU01[CU-01 Registrarse y confirmar correo]
        CU02[CU-02 Iniciar sesión con 2FA opcional]
        CU03[CU-03 Recuperar contraseña]
        CU04[CU-04 Gestionar fincas y lotes]
        CU05[CU-05 Iniciar y avanzar una siembra]
        CU06[CU-06 Registrar fumigación]
        CU07[CU-07 Registrar cosecha con recolectores]
        CU08[CU-08 Registrar jornales en la planilla]
        CU09[CU-09 Generar y pagar la nómina]
        CU10[CU-10 Verificar comprobante con QR]
        CU11[CU-11 Registrar venta y abonos]
        CU12[CU-12 Consultar reportes y PDF]
        CU13[CU-13 Diagnosticar plaga con foto]
        CU14[CU-14 Trabajar sin conexión]
        CU15[CU-15 Consultar el portal del trabajador]
        CU16[CU-16 Administrar usuarios y catálogos]
        CU17[CU-17 Gestionar copias de seguridad]
        CU18[CU-18 Enviar resumen diario]
    end

    V --- CU01
    V --- CU03
    V --- CU10
    A --- CU02
    A --- CU04
    A --- CU05
    A --- CU06
    A --- CU07
    A --- CU08
    A --- CU09
    A --- CU11
    A --- CU12
    A --- CU13
    A --- CU14
    T --- CU02
    T --- CU15
    AD --- CU02
    AD --- CU12
    AD --- CU16
    AD --- CU17
    GH --- CU18
    CU07 -. incluye .-> CU06
    CU09 -. incluye .-> CU08
```

## 3.2 Especificaciones

Se detallan los casos de mayor valor. Los demás siguen el mismo patrón y están cubiertos por los RF del
documento 02.

### CU-02 Iniciar sesión

| Campo | Detalle |
|---|---|
| Actores | Agricultor, Trabajador, Administrador |
| RF | RF-ACC-03, RF-ACC-04, RF-ACC-06 |
| Precondición | Cuenta registrada, correo confirmado y cuenta activa. |
| Flujo principal | 1. El usuario escribe correo y contraseña. 2. El sistema valida las credenciales (BCrypt). 3. Si tiene 2FA, pide el código de 6 dígitos y lo valida (TOTP). 4. Entrega un token de acceso (15 min) y deja la sesión en una cookie `httpOnly`. 5. Lleva al inicio según el rol (panel, portal o administración). |
| Alternos | 2a. Credenciales erradas: suma un intento; al pasar el límite bloquea la cuenta un tiempo. 2b. Correo sin confirmar: ofrece reenviar el enlace. 3a. Código 2FA errado: no entra. |
| Postcondición | Sesión registrada por dispositivo; el token se renueva solo con `/auth/refresh` hasta que expire la sesión (30 días) o se cierre. |

### CU-05 Iniciar y avanzar una siembra

| Campo | Detalle |
|---|---|
| Actor | Agricultor |
| RF | RF-CUL-03, RF-CUL-04 |
| Precondición | El lote es del agricultor, está activo y no tiene otra siembra en curso. |
| Flujo principal | 1. Elige el lote y “Nueva siembra”. 2. Escoge cultivo, variedad, fecha y número de plantas. 3. El sistema crea la siembra en *Germinación* y anota la etapa. 4. Con el tiempo, el agricultor avanza la etapa (Crecimiento → Producción → Cosecha). 5. Al terminar, la finaliza con fecha de fin. |
| Alternos | 1a. El lote ya tiene siembra en curso: se rechaza con 409. 4a. Se equivocó: retrocede la etapa. |
| Postcondición | El calendario usa la temporada terminada para estimar las siguientes. |

### CU-07 Registrar cosecha con recolectores

| Campo | Detalle |
|---|---|
| Actor | Agricultor |
| RF | RF-CUL-07, RF-EQU-03 |
| Precondición | Siembra en curso. |
| Flujo principal | 1. Registra fecha, kilos, calidad y precio. 2. El sistema revisa la última fumigación: si la cosecha cae dentro de la carencia, avisa y pide confirmar. 3. Opcionalmente indica qué trabajadores recogieron y cuántos kilos cada uno. 4. Se guarda la cosecha y se crean o actualizan los jornales de los recolectores. |
| Alternos | 2a. No confirma: no se guarda. 1a. Bajar los kilos por debajo de lo ya vendido: se rechaza y se pide corregir primero las ventas. |
| Postcondición | Los kilos quedan disponibles para vender (RF-FIN-01) y en los reportes. |

### CU-09 Generar y pagar la nómina

| Campo | Detalle |
|---|---|
| Actor | Agricultor |
| RF | RF-EQU-04, RF-EQU-05 |
| Precondición | Hay jornales sin liquidar en el periodo. |
| Flujo principal | 1. Elige el periodo (p. ej. la quincena) y “Generar para todo el equipo”. 2. El sistema busca en **una consulta** los jornales sin nómina de todos los trabajadores y crea una nómina *Pendiente* por cada trabajador con jornales. 3. El agricultor revisa, quita jornales si hace falta y aprueba. 4. Registra el pago (efectivo, transferencia o cheque). 5. El sistema marca la nómina *Pagada* y genera el comprobante PDF con QR firmado. |
| Alternos | 2a. Nadie tiene jornales: aviso 409. 3a. Anula una nómina: los jornales quedan libres otra vez. 1a. Un jornal nuevo de un día ya cubierto se suma solo a la nómina pendiente. |
| Postcondición | El trabajador ve la nómina y el pago en su portal; el comprobante es verificable (CU-10). |

### CU-10 Verificar comprobante con QR

| Campo | Detalle |
|---|---|
| Actor | Visitante (sin sesión) |
| Flujo | 1. Escanea el QR del comprobante. 2. Se abre `/receipt/:id/:code`. 3. El sistema valida la firma del código y muestra los datos esenciales del pago. |
| Alterno | Código alterado o inexistente: “Comprobante no válido”. |

### CU-14 Trabajar sin conexión

| Campo | Detalle |
|---|---|
| Actor | Agricultor |
| RF / RNF | RNF-05 |
| Flujo principal | 1. Con señal, la app precarga fincas, siembras y catálogos. 2. Sin señal, el agricultor abre la app (el service worker sirve la interfaz) y registra una actividad, fumigación o cosecha. 3. El registro queda en la cola local (IndexedDB) y se muestra como pendiente. 4. Al volver la conexión (o en el reintento de cada minuto) la cola se envía. 5. El historial se vuelve a pedir para mostrarlo ya guardado. |
| Alterno | 4a. El servidor rechaza un registro (dato inválido): queda marcado para corregirlo. |

### CU-18 Enviar resumen diario

| Campo | Detalle |
|---|---|
| Actor | GitHub Actions (programado 5:17 a. m. hora de Colombia) |
| Flujo | 1. Despierta el backend (Render duerme sin visitas). 2. Llama `POST /api/jobs/daily-alerts` con la clave `X-Tarea-Token`. 3. Por cada agricultor arma las alertas del día (con una consulta por tabla) y los consejos del clima. 4. Envía correo, push y deja el aviso en la bandeja según las preferencias. 5. Después limpia sesiones y enlaces vencidos. |
| Alterno | Si ya se mandó hoy, no se repite (salvo `forzar=true`). Si faltan secretos, el flujo falla en rojo y GitHub avisa. |

## 3.3 Matriz de trazabilidad (resumen)

| Objetivo | Casos de uso | Requerimientos |
|---|---|---|
| OE1 Ciclo del cultivo | CU-04, CU-05, CU-06, CU-07 | RF-CUL-01…13 |
| OE2 Mano de obra | CU-08, CU-09, CU-10, CU-15 | RF-EQU-01…09 |
| OE3 Costos y rentabilidad | CU-11, CU-12 | RF-FIN-*, RF-REP-* |
| OE4 Sin conexión | CU-14 | RNF-05 |
| OE5 Seguridad | CU-01, CU-02, CU-03 | RF-ACC-*, RNF-01…04 |
| OE6 Avisos | CU-18 | RF-AVI-* |
| OE7 Datos externos | CU-13, CU-18 | RF-CUL-12, RF-AVI-04, RF-FIN-05 |
| OE8 Calidad | — | RNF-11…13 |

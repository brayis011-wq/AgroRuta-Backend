# 1. Visión, objetivos y alcance

## 1.1 Problema

Los pequeños y medianos agricultores colombianos llevan la finca en cuadernos, chats y hojas de cálculo sueltas:
qué se sembró y cuándo, qué se fumigó (y cuándo se puede volver a entrar o cosechar), cuántos jornales trabajó
cada persona, cuánto se le debe, qué se vendió y si la temporada dejó ganancia. Esa información se pierde, no se
puede sumar y no sirve para decidir la siguiente siembra. Además el campo tiene mala señal, así que una
aplicación que solo funciona con internet no se usa.

## 1.2 Solución: AgroRuta

AgroRuta es una aplicación web progresiva (PWA) para administrar la finca de punta a punta:

- **Cultivo**: fincas (con mapa), lotes, siembras por etapas, actividades, fumigaciones con periodo de carencia y
  reentrada, cosechas por calidad, calendario, labores programadas, presupuesto por temporada, registro de lluvia
  y diagnóstico de plagas con foto (IA).
- **Equipo**: trabajadores, cargos, labores, jornales (planilla semanal), nóminas, pagos con comprobante PDF y QR
  verificable, rendimiento por trabajador y un portal propio para que cada trabajador vea lo suyo.
- **Finanzas**: ventas con abonos y saldo, gastos de la finca, bodega de insumos con costo promedio y stock
  mínimo, y precios de referencia del DANE (SIPSA).
- **Reportes**: nómina, cultivos, costos, rentabilidad, cuaderno de campo y reporte completo en PDF.
- **Avisos**: resumen diario por correo, notificaciones push, bandeja en la app y consejos según el clima.
- **Administración**: usuarios y roles, agricultores, catálogo de cultivos e insumos, bitácora, estado del
  sistema, uso, anuncios, copias de seguridad y límites de la IA.

## 1.3 Objetivo general

Desarrollar e implantar una aplicación web progresiva, segura y usable sin conexión, que permita a los
agricultores registrar y consultar la operación completa de su finca (cultivo, mano de obra, insumos y dinero)
y convertir esos registros en información para decidir, apoyada en datos públicos (clima y precios de
mercado) e inteligencia artificial.

## 1.4 Objetivos específicos

| # | Objetivo específico | Cómo se cumple (evidencia) |
|---|---|---|
| OE1 | Modelar el ciclo del cultivo (finca → lote → siembra → etapas → cosecha) y sus labores | Módulo `crop` del backend; pantallas `/crops/**`; RF-CUL-* |
| OE2 | Llevar la mano de obra: jornales, nóminas y pagos con soporte verificable | Módulo `worker`; comprobante PDF con QR firmado (`/api/public/receipts/{id}`); RF-EQU-* |
| OE3 | Calcular costos, ingresos y rentabilidad por temporada | `CalculadoraCostosSiembra`, reportes de costos y rentabilidad; RF-FIN-*, RF-REP-* |
| OE4 | Permitir el trabajo en campo sin señal | Service worker, cola de envíos sin conexión y precarga de datos (`core/offline`); RNF-05 |
| OE5 | Proteger los datos de cada agricultor | JWT de 15 min en memoria, sesión renovable en cookie httpOnly, 2FA, reglas de propiedad por id; RNF-01 |
| OE6 | Avisar a tiempo lo que hay que hacer en la finca | Resumen diario, push y bandeja; alertas de carencia, reentrada, labores y bodega; RF-AVI-* |
| OE7 | Apoyar las decisiones con datos externos | OpenWeather (pronóstico y consejos), SIPSA-DANE (precios), Gemini (plagas) |
| OE8 | Asegurar la calidad con pruebas automáticas y despliegue continuo | 1 700+ pruebas backend, ~1 000 frontend, e2e con Playwright, CI en GitHub Actions; doc. 05 |

## 1.5 Alcance

**Incluido**: todo lo listado en 1.2; uso en celular, tableta y computador; español e inglés; modo claro y
oscuro; despliegue en la nube con copias diarias.

**Fuera de alcance**: contabilidad formal (facturación electrónica DIAN, PUC), nómina con prestaciones legales
completas (seguridad social, primas), comercio entre usuarios, aplicación nativa de tienda.

## 1.6 Actores

| Actor | Descripción |
|---|---|
| **Agricultor** | Dueño o encargado de la finca. Gestiona cultivos, equipo, finanzas y reportes de sus fincas. |
| **Trabajador** | Persona del equipo de un agricultor. Con acceso aprobado entra al portal y ve sus jornales, nóminas y pagos. |
| **Administrador** | Opera la plataforma: usuarios, catálogos, copias, bitácora, estado del sistema, anuncios y límites. |
| Visitante | Sin sesión: se registra, recupera la contraseña, lee la política de privacidad o verifica un comprobante con QR. |
| Sistemas externos | GitHub Actions (tareas diarias), OpenWeather, SIPSA-DANE, Gemini, Gmail API, servicio de push del navegador. |

## 1.7 Glosario

| Término | Significado |
|---|---|
| Finca / Lote | Predio del agricultor y cada parte delimitada de él (con geometría en el mapa). |
| Siembra | Temporada de un cultivo en un lote. Pasa por las etapas Germinación → Crecimiento → Producción → Cosecha → Finalizado. |
| Carencia | Días que deben pasar entre una fumigación y la cosecha. |
| Reentrada | Horas tras una fumigación durante las que no se debe entrar al lote. |
| Jornal | Día trabajado por un trabajador, con sus labores y, si aplica, kilos recogidos. |
| Nómina | Liquidación de los jornales de un trabajador en un periodo (Pendiente → Aprobada → Pagada, o Anulada). |
| SIPSA | Sistema de Información de Precios y Abastecimiento del Sector Agropecuario (DANE). |
| PWA | Aplicación web que se instala y funciona sin conexión gracias a un service worker. |

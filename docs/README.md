# Documentación de AgroRuta

Aplicación web progresiva para administrar la finca: cultivo, equipo de trabajo, insumos, ventas, reportes y
avisos, con modo sin conexión. Producción: https://app.agroruta.workers.dev

| # | Documento | Contenido |
|---|---|---|
| 1 | [Visión, objetivos y alcance](01-vision-y-objetivos.md) | Problema, objetivo general, objetivos específicos con su evidencia, alcance, actores y glosario |
| 2 | [Requerimientos](02-requerimientos.md) | 48 requerimientos funcionales por módulo (con su endpoint o pantalla) y 17 no funcionales (ISO/IEC 25010) con cómo se verifican |
| 3 | [Casos de uso](03-casos-de-uso.md) | Diagrama general, especificación de los casos principales y matriz de trazabilidad objetivos → casos → requerimientos |
| 4 | [Arquitectura y diagramas](04-arquitectura-y-diagramas.md) | Tecnologías, despliegue, arquitectura hexagonal, frontend, modelo de datos, estados y secuencias |
| 5 | [Evidencia de buenas prácticas](05-buenas-practicas.md) | Diseño, seguridad (OWASP), rendimiento, calidad y pruebas, proceso, accesibilidad, cada una con dónde comprobarla |
| 6 | [Revisión del 30-nov-2026](06-revision-2026-11-30.md) | Hallazgos de inconsistencias, optimización y buenas prácticas, qué se corrigió, cómo se verificó y qué queda pendiente |
| 7 | [Referencias](07-referencias.md) | Normas, guías de seguridad y accesibilidad, documentación técnica y fuentes de datos |

## Cifras al 30 de noviembre de 2026

| Indicador | Valor |
|---|---|
| Módulos del backend | 13 (+ `shared`) |
| Endpoints REST | 235 en 40 controladores |
| Migraciones de base de datos | 25 (Flyway V1–V25) |
| Pruebas backend | 1 722 (unitarias, arquitectura, permisos y con base real) · cobertura 81,7 % líneas / 66,1 % ramas |
| Pruebas frontend | 998 en 124 archivos + e2e con Playwright |
| Avisos de lint / formato | 0 / 0 |

## Cómo ver los diagramas

Los diagramas están escritos en [Mermaid](https://mermaid.js.org/) dentro del Markdown: se ven directamente en
GitHub, en VS Code (extensión *Markdown Preview Mermaid Support*) o pegándolos en https://mermaid.live para
exportarlos a PNG o SVG.

## Cómo correr el proyecto

```powershell
docker compose up -d --build db backend frontend
```

Desde la carpeta raíz del proyecto (la que tiene `backend/` y `frontend/`). Frontend en http://localhost, API en http://localhost:8080 (Swagger en `/swagger-ui.html` fuera de producción).
Variables de entorno en `.env` (ver `docker-compose.yml`).

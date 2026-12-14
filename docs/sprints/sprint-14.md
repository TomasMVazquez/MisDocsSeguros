# Sprint 14 · 2026-12-14

- Estado: EN CURSO. HU-31 aprobada por Toms (2026-12-14); spec y mockup de HU-33 pendientes de aprobación; HU-34 (marca de agua) para el sprint 15, sin librería (rasterizar con `PdfRenderer`, decisión de Toms).
- Objetivo: escanear varias páginas en un solo PDF (INI-4) y dejar refinada INI-5 (compartir con marca de agua).
- Capacidad: 4 h por semana · Compromiso propuesto: 8 puntos (HU-31 3, HU-33 5).
- Velocidad de referencia: sprints 1 a 13 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3, 6 y 8 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.7) | Tarea | `chore-revisar-framework-8` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.7) |
| 2 | HU-31 · Escanear varias páginas en un mismo PDF (incluye medir el PDF de 10 páginas) | 3 | `HU-31-varias-paginas` | En paralelo con HU-33 | Aprobada; en PR #73 |
| 2 | HU-33 · Compartir documentos tal cual, con modo selección (INI-5) | 5 | `HU-33-compartir-documentos` | En paralelo con HU-31 | Spec en borrador |
| | **Total** | **8** | | | |

## Alcance extra durante el sprint
(Se anota aquí en el momento, con puntos o «sin puntos» y el motivo: acción de la retro del sprint 13.)

## Zona YELLOW prevista
- HU-31: ninguna. HU-33: ampliar `app/src/main/res/xml/camera_paths.xml` con `cache/share/` (recurso XML del `FileProvider`, sin permisos ni componentes nuevos); pide aprobación explícita de Toms en su spec.
- HU-34 (sprint 15): ninguna dependencia nueva (se descartó PdfBox-Android).
- Compilación local de Toms antes de fusionar cada historia.

## Decisiones de Toms
- Marca de agua en PDF: rasterizar con `PdfRenderer`, sin librería (2026-12-14). Se pierde el texto seleccionable en los PDF importados con marca; la marca se coloca arrastrándola sobre la previsualización.
- Escáner propio; varias páginas solo añadiendo (reordenar y borrar, fase 2).
- Pendiente: HU-31 pasa siempre por «Páginas» y pide confirmación al descartar; preguntas de INI-5.

## Pruebas
- Cloud: JVM puro. Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y prueba manual conjunta al final.

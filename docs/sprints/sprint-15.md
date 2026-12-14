# Sprint 15 · 2026-12-14

- Estado: EN PLANIFICACIÓN. Specs y mockups de HU-34 y HU-35 pendientes de aprobación de Toms.
- Objetivo: compartir con marca de agua de texto (INI-5) y corregir el punto de entrada del compartir varios.
- Capacidad: 4 h por semana · Compromiso propuesto: 7 puntos (HU-34 5, HU-35 2) + la barra del visor si Toms confirma (1).
- Velocidad de referencia: sprints 1 a 14 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3, 6, 8 y 8 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.7) | Tarea | `chore-revisar-framework-9` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.7) |
| 2 | HU-34 · Compartir con marca de agua de texto | 5 | `HU-34-marca-de-agua` | En paralelo con HU-35 | Spec en borrador |
| 2 | HU-35 · Compartir varios desde el menú de la biblioteca | 2 | `HU-35-compartir-varios-menu` | En paralelo con HU-34 | Spec en borrador |
| 3 | Barra superior del visor legible sobre la imagen | 1 (propuesto) | `chore-barra-visor` | Tras confirmar la pantalla | Pregunta abierta |
| | **Total** | **7 u 8** | | | |

## Alcance extra durante el sprint
(Se anota aquí en el momento, con puntos o «sin puntos» y el motivo.)

## Zona YELLOW prevista
- Ninguna: sin dependencias nuevas (PdfRenderer y PdfDocument son de la plataforma), sin permisos ni manifiesto, sin Room.
- Compilación local de Toms antes de fusionar cada historia.

## Decisiones de Toms
- Marca de agua: texto libre, fecha opcional, posición arrastrando sobre la previsualización, igual en todas las páginas, sin recordar el texto; PDF rasterizado sin librería (2026-12-14).
- El compartir varios va en el menú ⋮ de la biblioteca; el «Compartir» de cada tarjeta comparte solo esa tarjeta (2026-12-14).

## Pruebas
- Cloud: JVM puro. Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y prueba manual conjunta al final.

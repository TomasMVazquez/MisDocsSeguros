# Sprint 15 · 2026-12-14

- Estado: EN PLANIFICACIÓN. Specs y mockups de HU-34 y HU-35 pendientes de aprobación de Toms; HU-36 y chore de barras por decidir.
- Objetivo: compartir con marca de agua de texto (INI-5) y corregir el punto de entrada del compartir varios.
- Capacidad: 4 h por semana · Compromiso propuesto: 8 puntos (HU-34 6, HU-35 2). Quedan fuera por tamaño: HU-36 (2) y chore de barras (2), propuestos para el sprint 16.
- Velocidad de referencia: sprints 1 a 14 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3, 6, 8 y 8 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.7) | Tarea | `chore-revisar-framework-9` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.7) |
| 2 | HU-34 · Marca de agua de texto en uno o varios documentos (tamaño ajustable) | 6 | `HU-34-marca-de-agua` | En paralelo con HU-35 | Spec en borrador |
| 2 | HU-35 · Compartir varios desde el menú de la biblioteca | 2 | `HU-35-compartir-varios-menu` | En paralelo con HU-34 | Spec en borrador |
| | **Total** | **8** | | | |

## Propuesto para el sprint 16 (no comprometido)
- HU-36 · Capa de seguridad opcional sobre todo el documento (decisión de Toms, 2026-12-14) y giro/opacidad del texto (2 puntos propuestos).
- Chore · Barras superiores unificadas: una `AppTopBar` en `:core:ui` para las 11 pantallas con barra normal (biblioteca, selección, búsqueda, categorías, ajustes, datos, recorte, escaneo, páginas, selección de imágenes, error del visor) y refuerzo de la barra del visor (sombra en título e iconos); a confirmar con una captura de lo que se ve transparente (2 puntos propuestos).

## Alcance extra durante el sprint
(Se anota aquí en el momento, con puntos o «sin puntos» y el motivo.)

## Zona YELLOW prevista
- Ninguna: sin dependencias nuevas (PdfRenderer y PdfDocument son de la plataforma), sin permisos ni manifiesto, sin Room.
- Compilación local de Toms antes de fusionar cada historia.

## Decisiones de Toms
- Marca de agua: texto libre, fecha opcional, posición arrastrando, tamaño ajustable, igual en todas las páginas y en todos los documentos que se comparten, sin recordar el texto; PDF rasterizado sin librería (2026-12-14).
- Capa de seguridad opcional sobre el documento: sí, como opción del usuario (2026-12-14); va en HU-36.
- El compartir varios va en el menú ⋮ de la biblioteca; el «Compartir» de cada tarjeta comparte solo esa tarjeta (2026-12-14).

## Pruebas
- Cloud: JVM puro. Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y prueba manual conjunta al final.

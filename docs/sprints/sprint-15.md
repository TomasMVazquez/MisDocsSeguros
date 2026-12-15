# Sprint 15 · 2026-12-14

- Estado: EN CURSO. Specs y mockups de HU-34, HU-35, HU-36 y el chore de barras aprobados por Toms (2026-12-14); 13 puntos aceptados.
- Objetivo: compartir con marca de agua de texto (INI-5) y corregir el punto de entrada del compartir varios.
- Capacidad: 4 h por semana · Compromiso: **13 puntos** por decisión de Toms (todo junto): HU-34 6, HU-36 3, HU-35 2, chore de barras 2. Supera en 4 su máximo (9); riesgo alto de no cerrar.
- Si no cabe, el orden de recorte propuesto es: 1) capa de seguridad (la mitad de HU-36, 1 punto), 2) el resto de HU-36, 3) unificar las otras barras del chore. Se decide a mitad de sprint según avance.
- Velocidad de referencia: sprints 1 a 14 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3, 6, 8 y 8 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.7) | Tarea | `chore-revisar-framework-9` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.7) |
| 2 | HU-34 · Marca de agua de texto en uno o varios documentos (tamaño ajustable) | 6 | `HU-34-marca-de-agua` | En paralelo con HU-35 y el chore | Aprobada |
| 2 | HU-35 · Compartir varios desde el menú de la biblioteca | 2 | `HU-35-compartir-varios-menu` | En paralelo | Aprobada |
| 2 | Chore · Barras superiores legibles y unificadas | 2 | `chore-barras-superiores` | En paralelo | Aprobada |
| 3 | HU-36 · Giro, color y opacidad de la marca y capa de seguridad opcional | 3 | `HU-36-estilo-marca` | Tras integrar HU-34 (misma pantalla) | Aprobada |
| | **Total** | **13** | | | |

## Alcance extra durante el sprint
(Se anota aquí en el momento, con puntos o «sin puntos» y el motivo.)
- 2026-12-15 · Defectos de la prueba manual sobre `9a4a49f` (Toms), sin puntos (arreglos de lo ya entregado, Tier S): DEF-15 al preparar el archivo para compartir se puede seguir tocando (debe bloquear todo); DEF-16 tras compartir con marca de agua se queda en la pantalla de la marca (debe volver atrás); DEF-17 tras compartir no se vuelve a la app (debe volver; causa por investigar). Casos 1, 18 y 27 PASAN. Rama única propuesta: `DEF-15-flujo-compartir` → `sprint/15`.
- HU-34 (2026-12-14, sin puntos): iconos nuevos `ic_watermark`, `ic_chevron_left` e `ic_chevron_right` y el token `watermarkPreviewMaxHeight` en `:core:ui`, necesarios para la hoja y la pantalla de marca.
- HU-36 (2026-12-14, sin puntos): token `colorSwatch` en `:core:ui` para los círculos de color. Decisión mía a confirmar: el blanco lleva el fondo gris oscuro de HU-34 y los otros cuatro colores un fondo claro, para que se lean sobre cualquier documento.

## Zona YELLOW prevista
- Ninguna: sin dependencias nuevas (PdfRenderer y PdfDocument son de la plataforma), sin permisos ni manifiesto, sin Room.
- Compilación local de Toms antes de fusionar cada historia.

## Decisiones de Toms
- Marca de agua: texto libre, fecha opcional, posición arrastrando, tamaño ajustable, igual en todas las páginas y en todos los documentos que se comparten, sin recordar el texto; PDF rasterizado sin librería (2026-12-14).
- Capa de seguridad opcional sobre el documento, y giro, color y opacidad de la marca: sí, en este sprint (HU-36, 2026-12-14).
- Alcance de 13 puntos aceptado por Toms (2026-12-14, «Todo junto»).
- El compartir varios va en el menú ⋮ de la biblioteca; el «Compartir» de cada tarjeta comparte solo esa tarjeta (2026-12-14).

## Pruebas
- Cloud: JVM puro. Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y prueba manual conjunta al final.

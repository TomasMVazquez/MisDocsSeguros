# Sprint 13 · 2026-12-14

- Estado: PLANIFICACIÓN. Specs y mockups pendientes de aprobación de Toms.
- Objetivo: escanear un documento con la cámara y guardarlo como PDF, y juntar imágenes de la biblioteca en un PDF (INI-4, EP-9 y EP-10), con escáner propio y sin librerías.
- Capacidad: 4 h por semana · Compromiso propuesto: 8 puntos (HU-30 5, HU-32 3) más la tarea del framework.
- Velocidad de referencia: sprints 1 a 12 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3 y 6 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.7) | Tarea | `chore-revisar-framework-7` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.7) |
| 2 | HU-32 · Juntar imágenes de la biblioteca en un PDF (trae el `PdfComposer`) | 3 | `HU-32-imagenes-a-pdf` | En paralelo con HU-30 | Spec en borrador |
| 2 | HU-30 · Escanear una página y guardarla como PDF | 5 | `HU-30-escanear-documento` | En paralelo con HU-32; usa el `PdfComposer` al fusionarse HU-32 | Spec en borrador |
| | **Total** | **8** | | | |

HU-31 (varias páginas, 3 puntos) va en el sprint 14, después de HU-30.

## Zona YELLOW prevista
- Ninguna: sin dependencias, manifiesto, Gradle ni Room (`PdfDocument`, `Matrix` y `Bitmap` son de la plataforma; cámara y `FileProvider` ya existen).
- Compilación local de Toms antes de fusionar cada historia (gestos, píxeles, PDF real).

## Decisiones de Toms (2026-12-14)
- Escáner propio, sin ML Kit ni Play services.
- Varias páginas solo añadiendo en el MVP; reordenar y borrar, fase 2 con el código preparado.
- HU-32: varias imágenes en un PDF, páginas A4, las originales se conservan.
- «Escanear» en la hoja «Añadir» como «Hacer foto» (oculta sin cámara).
- Pendiente de confirmar: privacidad (PDF y foto en claro en caché hasta guardar), imágenes enteras con bordes blancos.

## Pruebas
- Cloud: JVM puro (`QuadMath`, `PdfPageLayout`, `SelectionOrder`, casos de uso, ViewModels, Konsist).
- Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y prueba manual conjunta al final.

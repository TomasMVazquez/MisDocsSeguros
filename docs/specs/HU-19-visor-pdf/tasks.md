# Implementation Tasks: HU-19 · Ver un PDF con sus páginas

- **Spec**: `docs/specs/HU-19-visor-pdf/spec.md` (APPROVED, Toms 2026-12-09)
- **Orden**: TDD `RED → GREEN → REFACTOR`, pruebas `given …, when …, then …`.
- **Dónde se confirma RED/GREEN**: en la nube con `kotlinc` + JUnit y stubs (`ViewModel`, `Immutable`, `StringRes`, `UiText` JVM y `R.string` generado). Composables, `DocumentViewerState` y `PdfPageRenderer` en la compilación local conjunta de `sprint/06`.

## Pre-Flight
- [x] `spec.md` APPROVED.
- [x] Sin YELLOW (sin dependencias, esquema, manifiesto ni Gradle).

## Slice 1: contrato, ViewModel y cálculo de páginas
- [x] Esqueleto: `ViewerContent.Pdf`, acciones nuevas (`OnContentTap`, `OnContentLoadFailed`, `OnPdfOpened`, `OnCurrentPageChanged`, `OnPageZoomChanged`), `PageMath.kt` con `TODO("TDD RED")`.
- [x] RED: pruebas del visor, de la biblioteca y de `PageMath` (15 de 50 fallan por la razón esperada).
- [x] GREEN + REFACTOR (50/50).

## Slice 2: interfaz
- [x] Biblioteca: se quita `DocumentCardUi.isViewable`; toda tarjeta se puede tocar.
- [x] `PdfPageRenderer` (`image/`), `DocumentViewerState`, `PdfPages`/`PdfPage`/`PageIndicator`, `Modifier.zoomable` común con `ZoomableImage`, textos en/es.

## Correcciones de la revisión (`review.md`)
- [x] B1 RED → GREEN (`pdfCallOrNull`), M3.
- [x] M10 (parar el deslizamiento al ampliar) y M11 (comentario).
- [x] B2 (umbral de arrastre), B3 opción A (zoom de la lista, aprobado por Toms el 2026-12-09), M1 y M2 (`Mutex`, cierre no cancelable), M4 (desaparece con B3 A), M5 (spec), M6, M7, M8, M9.

## Cierre
- [x] Revisión de contexto limpio (`review.md`, 2 rondas), QA (a) en `docs/pruebas/HU-19.md`, `PROJECT_STATE.md`.

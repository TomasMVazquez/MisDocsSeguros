# Implementation Tasks: HU-18 · Ver una imagen a pantalla completa

- **Spec**: `docs/specs/HU-18-visor-imagen/spec.md` (APPROVED, Toms 2026-12-08)
- **Orden**: de abajo arriba (Slice 1 → 2 → 3 → 4), TDD `RED → GREEN → REFACTOR`, pruebas `given …, when …, then …`.
- **Dónde se confirma RED/GREEN**: en la nube con `kotlinc` + JUnit para `:feature:library:domain`, `FileStorage` y el repositorio (JVM puro con dobles), y `ZoomMath`; los ViewModels (necesitan `androidx.lifecycle` y `R`) en la compilación local de Toms (AGENTS.md regla 2).

## Pre-Flight
- [x] `spec.md` APPROVED.
- [x] Sin YELLOW (sin dependencias, esquema, manifiesto ni Gradle).

## Slice 1: `:feature:library:domain`
- [x] Esqueleto: `DocumentFile`, `DocumentRepository.openDocument`, `DocumentFileLocator`, `OpenDocumentUseCase` y `ResolveDocumentPathUseCase` con `TODO("TDD RED")`; dobles en `src/test`.
- [x] RED: pruebas de los 2 UseCases (commit aparte).
- [x] GREEN + REFACTOR.

## Slice 2: `:core:data` + `:feature:library:data`
- [x] Esqueleto: `FileStorage.pathOf`/`readablePath`, `DocumentDao.findById`, `RoomDocumentRepository.openDocument`, `FileStorageDocumentLocator` con `TODO("TDD RED")`.
- [x] RED: pruebas de `FileStorage` y del repositorio (commit aparte).
- [x] GREEN + REFACTOR; `libraryDataModule`.

## Slice 3: `:core:ui` + `:feature:library:presentation`
- [x] Esqueleto: contrato del visor, `DocumentViewerViewModel`, `ZoomMath`, cambios del contrato de la biblioteca, con `TODO("TDD RED")`.
- [x] RED: pruebas del visor, de la biblioteca y de `ZoomMath` (commit aparte).
- [x] GREEN: ViewModels, `ZoomMath`, `MaterialTheme.viewerColors`, `DocumentViewerRoute`/`Screen` con zoom, tarjeta tocable con la ruta resuelta (M3), textos en/es, `DocumentViewerKey` y entradas, `libraryPresentationModule`.

## Slice 4: `:app`
- [x] Navegación: `libraryEntries(onOpenDocument)` → `DocumentViewerKey`.
- [ ] Compilación local de Toms (se hace sobre `sprint/05`, junto con las pruebas manuales del sprint): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` (confirma RED/GREEN de los ViewModels).
- [x] `PROJECT_STATE.md` actualizado.

## Correcciones de la revisión (`review.md`)
- [x] B1 RED: pruebas de `ZoomMath` con imagen con bandas negras (5 de 13 fallan).
- [x] B1 GREEN: límites con el tamaño de la imagen ajustada (13/13).
- [x] M1, M2, M4, M6, M7 (RED → GREEN), M8, M9, M10.
- [x] M3 al backlog (Toms, 2026-12-08, en `PROJECT_STATE.md`).
- [x] M5: integrado `sprint/05` (HU-11); la tarjeta de un PDF no se puede tocar hasta HU-19 (RED → GREEN).

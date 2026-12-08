# Implementation Tasks: HU-18 · Ver una imagen a pantalla completa

- **Spec**: `docs/specs/HU-18-visor-imagen/spec.md` (APPROVED, Toms 2026-12-08)
- **Orden**: de abajo arriba (Slice 1 → 2 → 3 → 4), TDD `RED → GREEN → REFACTOR`, pruebas `given …, when …, then …`.
- **Dónde se confirma RED/GREEN**: en la nube con `kotlinc` + JUnit para `:feature:library:domain`, `FileStorage` y el repositorio (JVM puro con dobles), y `ZoomMath`; los ViewModels (necesitan `androidx.lifecycle` y `R`) en la compilación local de Toms (AGENTS.md regla 2).

## Pre-Flight
- [x] `spec.md` APPROVED.
- [x] Sin YELLOW (sin dependencias, esquema, manifiesto ni Gradle).

## Slice 1: `:feature:library:domain`
- [ ] Esqueleto: `DocumentFile`, `DocumentRepository.openDocument`, `DocumentFileLocator`, `OpenDocumentUseCase` y `ResolveDocumentPathUseCase` con `TODO("TDD RED")`; dobles en `src/test`.
- [ ] RED: pruebas de los 2 UseCases (commit aparte).
- [ ] GREEN + REFACTOR.

## Slice 2: `:core:data` + `:feature:library:data`
- [ ] Esqueleto: `FileStorage.pathOf`/`readablePath`, `DocumentDao.findById`, `RoomDocumentRepository.openDocument`, `FileStorageDocumentLocator` con `TODO("TDD RED")`.
- [ ] RED: pruebas de `FileStorage` y del repositorio (commit aparte).
- [ ] GREEN + REFACTOR; `libraryDataModule`.

## Slice 3: `:core:ui` + `:feature:library:presentation`
- [ ] Esqueleto: contrato del visor, `DocumentViewerViewModel`, `ZoomMath`, cambios del contrato de la biblioteca, con `TODO("TDD RED")`.
- [ ] RED: pruebas del visor, de la biblioteca y de `ZoomMath` (commit aparte).
- [ ] GREEN: ViewModels, `ZoomMath`, `MaterialTheme.viewerColors`, `DocumentViewerRoute`/`Screen` con zoom, tarjeta tocable con la ruta resuelta (M3), textos en/es, `DocumentViewerKey` y entradas, `libraryPresentationModule`.

## Slice 4: `:app`
- [ ] Navegación: `libraryEntries(onOpenDocument)` → `DocumentViewerKey`.
- [ ] Compilación local de Toms: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` (confirma RED/GREEN de los ViewModels).
- [ ] `PROJECT_STATE.md` actualizado.

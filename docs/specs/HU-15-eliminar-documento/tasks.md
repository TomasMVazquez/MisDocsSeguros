# Implementation Tasks: HU-15 · Eliminar un documento

- **Spec**: `docs/specs/HU-15-eliminar-documento/spec.md` (APPROVED, Toms 2026-12-09)
- **Orden**: de abajo arriba (Slice 1 → 2 → 3), TDD `RED → GREEN → REFACTOR`, pruebas `given …, when …, then …`.
- **Dónde se confirma RED/GREEN**: en la nube con `kotlinc` + JUnit (dominio, repositorio con DAO falso y carpeta temporal, y `LibraryViewModel` con stubs de `androidx.lifecycle`). Los Composables, en la compilación local conjunta de `sprint/06`.

## Pre-Flight
- [x] `spec.md` APPROVED.
- [x] Sin YELLOW (sin dependencias, esquema, manifiesto ni Gradle; solo una consulta nueva en `DocumentDao`).

## Slice 1: `:feature:library:domain`
- [x] Esqueleto: `DocumentRepository.deleteDocument`, `DeleteDocumentUseCase` con `TODO("TDD RED")`; dobles en `src/test`.
- [x] RED: 2 pruebas del UseCase (commit 6691e2f).
- [x] GREEN.

## Slice 2: `:feature:library:data`
- [x] Esqueleto: `DocumentDao.deleteById`, `RoomDocumentRepository.deleteDocument` con `TODO("TDD RED")`.
- [x] RED: 6 pruebas del repositorio (commit 6691e2f).
- [x] GREEN: archivo (y `.part`) primero, fila después; sin fila es éxito.

## Slice 3: `:feature:library:presentation`
- [x] Esqueleto: `menuDocumentId`, `pendingDeletion`, `isDeleting`, `PendingDeletionUi`, 5 acciones nuevas con `TODO("TDD RED")`.
- [x] RED: 7 pruebas de `LibraryViewModel` (commit 6691e2f). 15/15 nuevas fallaban por `TODO`, 88 existentes en verde.
- [x] GREEN: `LibraryViewModel` (103/103 en la nube), `DocumentCard` con ⋮ y pulsación larga, `DocumentMenu`, `DeleteDocumentDialog`, textos en/es, iconos, `libraryPresentationModule`.

## Verificación
- [ ] Compilación local conjunta en `sprint/06`: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`.
- [x] `PROJECT_STATE.md` actualizado.

# Implementation Tasks: HU-14 · Renombrar un documento o cambiarlo de categoría

- **Spec**: `docs/specs/HU-14-editar-documento/spec.md` (APPROVED, Toms 2026-12-09)
- **Orden**: de abajo arriba (Slice 1 → 2 → 3), TDD `RED → GREEN → REFACTOR`, pruebas `given …, when …, then …`.
- **Dónde se confirma RED/GREEN**: en la nube con `kotlinc` + JUnit (dominio, repositorio con DAO falso y carpeta temporal, y `LibraryViewModel`/`EditDocumentViewModel` con stubs de `androidx.lifecycle`). Los Composables, en la compilación local conjunta de `sprint/07`.

## Pre-Flight
- [x] `spec.md` APPROVED.
- [x] Sin YELLOW (sin dependencias, esquema, manifiesto ni Gradle; solo una consulta nueva en `DocumentDao`).

## Slice 1: `:feature:library:domain`
- [x] Esqueleto: `DocumentRepository.updateDocument`, `UpdateDocumentError`, `UpdateDocumentUseCase` con `TODO("TDD RED")`.
- [x] RED: 4 pruebas del UseCase (commit e87a21a).
- [x] GREEN.

## Slice 2: `:feature:library:data`
- [x] Esqueleto: `DocumentDao.updateNameAndCategory`, `RoomDocumentRepository.updateDocument` con `TODO("TDD RED")`.
- [x] RED: 3 pruebas del repositorio (commit e87a21a).
- [x] GREEN: una sola consulta `UPDATE`; 0 filas → `NOT_FOUND`; el archivo no se toca.

## Slice 3: `:feature:library:presentation`
- [x] Esqueleto: `OnEditDocumentClick`, `NavigateToEditDocument`, `DocumentDetailsUiState.isEditing`, `EditDocumentViewModel` con `TODO("TDD RED")`.
- [x] RED: 9 pruebas de `EditDocumentViewModel` y 1 de `LibraryViewModel` (commit 94b2062). 10/10 fallaban por `TODO`, 44 existentes en verde.
- [x] GREEN: `EditDocumentViewModel` y `LibraryViewModel` (54/54 en la nube).
- [x] UI: `DocumentMenu` con «Editar» (recibe `onAction`), `EditDocumentScreen`/`EditDocumentState`, `EditDocumentKey`, `libraryEntries`, `AppNavigationHost`, `ic_edit`, textos en/es, `libraryPresentationModule`.
- [x] Compose/androidx nuevo contrastado con su código fuente: la vista previa usa `file://<ruta>` (Coil 3.7.0: `StringMapper` → `Uri` → `FileUriFetcher`, tipo MIME por extensión, así que también PDF).

## Verificación
- [ ] Compilación local conjunta en `sprint/07`: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`.
- [x] `PROJECT_STATE.md` actualizado.

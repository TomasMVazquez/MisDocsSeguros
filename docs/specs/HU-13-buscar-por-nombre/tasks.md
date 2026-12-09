# Implementation Tasks: HU-13 · Buscar un documento por nombre

- **Spec**: `docs/specs/HU-13-buscar-por-nombre/spec.md` (APPROVED, Toms 2026-12-09)
- **Dónde se confirma RED/GREEN**: en la nube con `kotlinc` + JUnit + Turbine y stubs de `androidx.lifecycle` (ViewModels); los Composables en la compilación local conjunta de `sprint/07`.

## Pre-Flight
- [x] `spec.md` APPROVED.
- [x] Sin YELLOW (sin dependencias, esquema, manifiesto ni Gradle).

## Slice 1: regla de búsqueda (`:feature:library:domain`)
- [ ] Contrato `SearchDocumentsByNameUseCase` (`TODO("TDD RED")`) + `SearchDocumentsByNameUseCaseTest`.
- [ ] RED confirmado → GREEN.

## Slice 2: estado y ViewModel (`:feature:library:presentation`)
- [ ] Contratos: `searchQuery`, `canSearch`, `noSearchResults`, `OnSearchOpen`/`OnSearchQueryChange`/`OnSearchClose`; textos en + es.
- [ ] RED en `LibraryViewModelTest` → GREEN (búsqueda en `SavedStateHandle`, combinada con la categoría).

## Slice 3: Composables
- [ ] `ic_search`, `LibraryTopBar`, `SearchField`, `SearchEmptyState`, `LibraryContent` (FAB oculto, `BackHandler`), registro Koin del caso de uso.
- [ ] APIs de Compose contrastadas con el código de androidx.

## Verificación
- [ ] Nube: dominio, presentación, Konsist.
- [ ] Revisión (contexto limpio) y QA (a) en `docs/pruebas/HU-13.md`.
- [ ] Compilación local de Toms en `sprint/07` (conjunta): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`.

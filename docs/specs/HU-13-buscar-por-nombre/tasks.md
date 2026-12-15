# Implementation Tasks: HU-13 · Buscar un documento por nombre

- **Spec**: `docs/specs/HU-13-buscar-por-nombre/spec.md` (APPROVED, Toms 2026-12-09)
- **Dónde se confirma RED/GREEN**: en la nube con `kotlinc` + JUnit + Turbine y stubs de `androidx.lifecycle` (ViewModels); los Composables en la compilación local conjunta de `sprint/07`.

## Pre-Flight
- [x] `spec.md` APPROVED.
- [x] Sin YELLOW (sin dependencias, esquema, manifiesto ni Gradle).

## Slice 1: regla de búsqueda (`:feature:library:domain`)
- [x] Contrato `SearchDocumentsByNameUseCase` (`TODO("TDD RED")`) + `SearchDocumentsByNameUseCaseTest`.
- [x] RED (9/9 fallan) → GREEN (9/9).

## Slice 2: estado y ViewModel (`:feature:library:presentation`)
- [x] Contratos: `searchQuery`, `canSearch`, `noSearchResults`, `OnSearchOpen`/`OnSearchQueryChange`/`OnSearchClose`; textos en + es.
- [x] RED (10 de 13 fallan) → GREEN (45/45) (búsqueda en `SavedStateHandle`, combinada con la categoría).

## Slice 3: Composables
- [x] `ic_search`, `LibraryTopBar`, `SearchField`, `SearchEmptyState`, `LibraryContent` (FAB oculto, `BackHandler`), registro Koin del caso de uso.
- [x] APIs de Compose contrastadas con el código de androidx.

## Verificación
- [x] Nube: dominio, presentación, Konsist.
- [x] Revisión (contexto limpio): sin bloqueantes, 4 mejoras corregidas.
- [x] QA (a) en `docs/pruebas/HU-13.md`.
- [ ] Compilación local de Toms en `sprint/07` (conjunta): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`.

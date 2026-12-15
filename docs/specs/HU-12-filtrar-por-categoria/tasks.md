# Implementation Tasks: HU-12 · Filtrar la biblioteca por categoría

- **Spec**: `docs/specs/HU-12-filtrar-por-categoria/spec.md` (APPROVED, Toms 2026-12-09)
- **Dónde se confirma RED/GREEN**: en la nube con `kotlinc` + JUnit + Turbine y stubs de `androidx.lifecycle` (ViewModels); los Composables en la compilación local conjunta de `sprint/06`.

## Pre-Flight
- [x] `spec.md` APPROVED.
- [x] Sin YELLOW (sin dependencias, esquema, manifiesto ni Gradle).

## Slice 1: estado y ViewModels (`:feature:library:presentation`)
- [x] Contratos: `CategoryFilterUi`, `LibraryUiState.filters`/`emptyCategoryLabel`, `OnCategoryFilterClick`, `categoryId` en `NavigateToDocumentDetails`, `OnCategorySuggested`; textos en + es.
- [x] RED: 10 pruebas nuevas, 8 fallan por la razón esperada (48cb720).
- [x] GREEN: filtro en `SavedStateHandle`, `toFilters`, categoría sugerida (1ea9672).

## Slice 2: Composables y navegación
- [x] `CategoryFilterRow`, `CategoryEmptyState`, `DocumentList`, `ic_check`; `LibraryContent`; `DocumentDetailsKey.categoryId`; `DocumentDetailsScreen` envía la sugerencia.

## Slice 3: correcciones de la revisión
- [x] M1/M2: RED (b2124ac) → GREEN (8cce6a4). M3: `collectionInfo`.

## Verificación
- [x] Nube: presentación 56/56, Konsist 4/4.
- [ ] Compilación local de Toms en `sprint/06` (conjunta): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`.

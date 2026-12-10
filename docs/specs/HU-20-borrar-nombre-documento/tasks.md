# Implementation Tasks: HU-20 · Borrar de una vez el nombre del documento

- **Spec**: `docs/specs/HU-20-borrar-nombre-documento/spec.md` (APPROVED, Toms 2026-12-10)
- **Dónde se confirma RED/GREEN**: en la nube con `kotlinc` + JUnit (`DocumentDetailsUiState` es Kotlin puro); el Composable y los ViewModel en la compilación local conjunta de `sprint/08`.

## Pre-Flight
- [x] `spec.md` APPROVED.
- [x] Sin YELLOW (sin dependencias, esquema, manifiesto ni Gradle).

## Slice 1: estado (`:feature:library:presentation`)
- [x] Contrato `canClearName` (`TODO("TDD RED")`) + `DocumentDetailsUiStateTest`.
- [x] RED (4/4 fallan) → GREEN (4/4).

## Slice 2: Composable y textos
- [x] `trailingIcon` con `IconButton` + `FocusRequester` en `DocumentDetailsForm`; `document_details_name_clear` en + es.
- [x] APIs de Compose contrastadas con el código de androidx (`OutlinedTextField.trailingIcon`).
- [x] Pruebas de regresión en `DocumentDetailsViewModelTest` y `EditDocumentViewModelTest` (borrar → error y «Guardar» desactivado). No se ejecutan en la nube (necesitan Turbine, lifecycle y fakes): se confirman en la compilación local conjunta.

## Verificación
- [x] Revisión (contexto limpio): sin bloqueantes, 2 mejoras corregidas.
- [x] QA (a) en `docs/pruebas/HU-20.md`.
- [ ] Compilación local de Toms en `sprint/08` (conjunta): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`.

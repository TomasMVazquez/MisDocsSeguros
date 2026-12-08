# Implementation Tasks: HU-6 · App en español e inglés

- **Spec**: `docs/specs/HU-6-idiomas/spec.md`
- **Execution Order**: pruebas de política (`:app`, JVM) → build de `:app` → documentación

---

## Pre-Flight Gate
- [x] `spec.md` aprobado por Toms (2026-12-08).
- [x] YELLOW aprobado: `androidResources.localeFilters = en, es` en `app/build.gradle.kts` (sin cambios en `build-logic/`, archivos raíz ni manifiesto).

## Slice 1: pruebas de política (`app/src/test/.../i18n/`)
- [x] `TranslationsPolicyTest`: cada `<string>`, `<plurals>` y `<string-array>` traducible de `values/` está en `values-es/` y viceversa; las `translatable="false"` no están en `values-es`.
- [x] `HardcodedTextPolicyTest`: sin literales en `Text(…)`, `text =`, `contentDescription =`, `label =`, `placeholder =`, `title =`, `stateDescription =` en `src/main`; se saltan las funciones `@Preview` y las cadenas vacías. Incluye una prueba del propio detector.
- [x] **Verify (nube, sin Gradle)**: las dos clases compiladas con `kotlinc` y ejecutadas con JUnit 4 desde `app/`: 3/3 en verde. Prueba de mutación: una cadena solo en `values/` de `:core:ui` hace fallar `TranslationsPolicyTest`.

## Slice 2: build de `:app`
- [x] `androidResources { localeFilters += setOf("en", "es") }` en `app/build.gradle.kts`.
- [x] **Verify (local, Toms, 2026-12-08)**: `./gradlew testDebugUnitTest lintDebug assembleDebug` en verde en `HU-6-espanol-e-ingles` (AGP 9.5.3 acepta `localeFilters`).

## Slice 3: documentación y cierre
- [x] README: apartado «Idiomas».
- [x] `PROJECT_STATE.md` actualizado.
- [x] **Manual (Toms, 2026-12-08, móvil: «todo ok»)**: abrir la app con el móvil en español, en inglés y en un tercer idioma (por ejemplo francés): el idioma de los textos visibles es el esperado (español, inglés, inglés).
- [x] PR #14 contra `sprint/03`.
- [x] Reviewer (2026-12-08): SIN BLOQUEANTES (`review.md`). Mejoras aplicadas: detector de previews por llaves, `BasicText`/`onClickLabel`, `label` de animaciones excluido, prueba propia de `translationProblems`, docs. **Verify (nube)**: kotlinc + JUnit 4, 4/4 en verde.
- [x] QA (a) en `docs/pruebas/HU-6.md`.
- [x] Fusión en `sprint/03` aprobada por Toms (PR #14, b6768e8, 2026-12-08).

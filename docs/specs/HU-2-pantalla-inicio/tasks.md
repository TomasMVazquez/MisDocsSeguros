# Implementation Tasks: HU-2 · Pantalla de inicio

- **Spec**: `docs/specs/HU-2-pantalla-inicio/spec.md`
- **Execution Order**: `:core:ui` (componente) → `:feature:library:presentation` (pantalla) → `:app` (navegación)

---

## Pre-Flight Gate
- [x] `spec.md` aprobado por Toms (2026-12-08).
- [x] Confirmado por Toms (2026-12-08): sin chips, botón «Añadir documento» ni botón flotante (§1).
- [x] YELLOW aprobado por Toms (2026-12-08): módulo `:feature:library:presentation` en `settings.gradle.kts` (§2).

## Slice 1: `:core:ui` estado vacío
- [x] `designsystem/components/EmptyState.kt` (ilustración decorativa en círculo `primaryContainer` con tinte `primary`, título `titleMedium` como encabezado, mensaje `bodyMedium`), con `@PreviewLightDark` y `@FontScalePreviews`.
- [x] `res/drawable/ic_empty_folder.xml` (carpeta del diseño, color por tinte).
- [x] **Verify (nube)**: `ThemeTokensPolicyTest`, `TranslationsPolicyTest` y `HardcodedTextPolicyTest` con kotlinc + JUnit: 5/5 en verde.

## Slice 2: `:feature:library:presentation`
- [x] Módulo, `build.gradle.kts` (plugin `convention.android.feature.presentation`), `AGENTS.md` de la plantilla de presentación.
- [x] Textos `library_empty_title` / `library_empty_message` en `values` y `values-es`; `app_name` movida de `:app` a `:core:ui`.
- [x] `LibraryKey`, `LibraryScreen` (Scaffold + TopAppBar + EmptyState, desplazable y centrado para horizontal y letra grande) con previews, `libraryEntries()`.

## Slice 3: `:app`
- [x] `AppNavigationHost` arranca en `LibraryKey`; se borran `StartKey.kt` y `StartScreen.kt`; `:app` depende de `:feature:library:presentation`.
- [x] **Verify (nube)**: pruebas de política 5/5 en verde con kotlinc + JUnit (Gradle no disponible en la nube).
- [x] **Verify (local, Toms, 2026-12-08)**: `./gradlew testDebugUnitTest lintDebug assembleDebug` en verde en `HU-2-pantalla-de-inicio`.
- [x] **Manual (Toms, 2026-12-08, móvil: «todo perfecto»)**: claro/oscuro, español/inglés, giro y cambio de modo con la app abierta.

## Slice 4: revisión y QA
- [x] PR #15 contra `sprint/03`.
- [x] Reviewer (2026-12-08): SIN BLOQUEANTES (`review.md`); 4 mejoras de documentación aplicadas.
- [x] QA (a) en `docs/pruebas/HU-2.md`.
- [x] Fusión en `sprint/03` aprobada por Toms (PR #15, e164e55, 2026-12-08).

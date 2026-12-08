# Implementation Tasks: HU-2 · Pantalla de inicio

- **Spec**: `docs/specs/HU-2-pantalla-inicio/spec.md`
- **Execution Order**: `:core:ui` (componente) → `:feature:library:presentation` (pantalla) → `:app` (navegación)

---

## Pre-Flight Gate
- [x] `spec.md` aprobado por Toms (2026-12-08).
- [ ] Confirmado: sin chips, botón «Añadir documento» ni botón flotante (§1).
- [ ] YELLOW confirmado: módulo `:feature:library:presentation` en `settings.gradle.kts` (§2), o alternativa en `:app`.

## Slice 1: `:core:ui` estado vacío
- [x] `designsystem/components/EmptyState.kt` (ilustración decorativa en círculo `primaryContainer` con tinte `primary`, título `titleMedium` como encabezado, mensaje `bodyMedium`), con `@PreviewLightDark` y `@FontScalePreviews`.
- [x] `res/drawable/ic_empty_folder.xml` (carpeta del diseño, color por tinte).
- [x] **Verify (nube)**: `ThemeTokensPolicyTest`, `TranslationsPolicyTest` y `HardcodedTextPolicyTest` con kotlinc + JUnit: 5/5 en verde.

## Slice 2: `:feature:library:presentation`
- [ ] Módulo y `build.gradle.kts` (YELLOW).
- [ ] Textos `library_empty_title` / `library_empty_message` en `values` y `values-es`; `app_name` movida de `:app` a `:core:ui`.
- [ ] `LibraryKey`, `LibraryScreen` (Scaffold + TopAppBar + EmptyState) con previews, `libraryEntries()`.

## Slice 3: `:app`
- [ ] `AppNavigationHost` arranca en `LibraryKey`; se borran `StartKey.kt` y `StartScreen.kt`.
- [ ] **Verify (local, Toms)**: `./gradlew testDebugUnitTest lintDebug assembleDebug`.
- [ ] **Manual (Toms)**: claro/oscuro, español/inglés, giro y cambio de modo con la app abierta.

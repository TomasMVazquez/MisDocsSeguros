# Implementation Tasks: HU-1 · Crear el proyecto con el General Framework IA

- **Spec**: `docs/specs/HU-1-bootstrap/spec.md`
- **Execution Order**: Prompt 1 del framework adaptado (spec §7): Slice 0 → 1 → 2 → 3 → 4 → 5, de dentro hacia fuera.

---

## Pre-Flight Gate
- [x] `spec.md` status is `APPROVED` by developer (Toms, 2026-12-05).
- [x] Paquete `com.applications.toms.misdocsseguros` decidido.
- [ ] Tabla de versiones de `spec.md` §6 aprobada (YELLOW). **Hasta entonces no se toca ningún archivo de Gradle** (criterio 4).

---

## Slice 0: `.gitignore` y Gradle Wrapper
- [ ] Crear `.gitignore` raíz: `**/build/`, `.gradle/`, `.kotlin/`, `.cxx/`, `.externalNativeBuild/`, `captures/`, `local.properties`, `.env`, `.env.*`, `*.jks`, `*.keystore`, `keystore.properties`, `.idea/`, `*.iml`, `.DS_Store`, `Thumbs.db`, `*.log`, `*.apk`, `*.aab`; sin ignorar `AGENTS.md`, `.agents/`, `docs/`, `build-logic/`, `gradle/wrapper/`, `**/schemas/`.
- [ ] Generar Gradle Wrapper con la versión aprobada.
- [ ] **Verify**: `git check-ignore` sobre `local.properties`, `x.jks`, `x.keystore`, `.env`, `keystore.properties`. Commit.

## Slice 1: Build System
- [ ] `gradle/libs.versions.toml` con las versiones aprobadas (sin red ni WorkManager).
- [ ] `settings.gradle.kts` (`includeBuild("build-logic")`, `TYPESAFE_PROJECT_ACCESSORS`) y `build.gradle.kts` raíz.
- [ ] `build-logic/convention` con `convention.kotlin.domain`, `convention.android.library`, `convention.android.compose`, `convention.android.room`, `convention.android.feature.data` (sin Retrofit/OkHttp/WorkManager), `convention.android.feature.presentation`, `convention.android.application`.
- [ ] **Verify**: `./gradlew help`. Commit.

## Slice 2: `:core:domain`
> Rules: `core/domain/AGENTS.md` (copia de `docs/templates/module-rules/domain.AGENTS.md`).
- [ ] `Error`, `Result<D, E>` + helpers, `EmptyResult`, `DataError.Local`, `AppDispatchers`.
- [ ] Tests unitarios de los helpers de `Result`.
- [ ] **Verify**: `./gradlew :core:domain:test`. Commit.

## Slice 3: `:core:data`
> Rules: `core/data/AGENTS.md` (copia de `data.AGENTS.md`).
- [ ] `ErrorReporter` (solo `Log`, sin PII), `safeLocalCall`, `DefaultAppDispatchers`, helper DataStore, `FileStorage`, `coreDataModule`.
- [ ] Tests de `safeLocalCall` (incluido relanzar `CancellationException`) y `FileStorage`.
- [ ] **Verify**: `./gradlew :core:data:testDebugUnitTest`. Commit.

## Slice 4: `:core:ui` y paquete `designsystem`
> Rules: `core/ui/AGENTS.md` (copia de `presentation.AGENTS.md`).
- [ ] `designsystem/{color,typography,theme,components}` con `AppTheme` mínimo, tokens de espaciado y forma.
- [ ] `UiText`, `DataError.toUiText()` con `values/` y `values-es/`, `ObserveAsEvents`, `AccessibilityExtensions.kt`, `@FontScalePreviews`.
- [ ] Tests de `DataError.toUiText()`.
- [ ] **Verify**: `./gradlew :core:ui:testDebugUnitTest`. Commit.

## Slice 5: `:app` raíz de composición
- [ ] `MisDocsSegurosApp` con `startKoin` (sin `workManagerFactory()`), `MainActivity`, `AppNavigationHost` (`NavDisplay` + decoradores) con `StartKey` provisional.
- [ ] Manifiesto sin permisos; `app_name` en recursos.
- [ ] `KoinGraphVerificationTest` con `verify()`.
- [ ] **Verify**: `./gradlew testDebugUnitTest assembleDebug`. Commit.

## Cierre y QA
- [ ] Auditoría Reviewer/QA de 8 puertas (`.agents/skills/multi-agent-workflow/SKILL.md`).
- [ ] Actualizar `docs/context/PROJECT_STATE.md` y marcar `spec.md` como `IMPLEMENTED`.
- [ ] Pedir aprobación para `git push` y abrir el pull request contra `main` citando HU-1.

# Implementation Tasks: HU-8 · Aplicar los ajustes de arquitectura al proyecto

- **Spec**: `docs/specs/HU-8-ajustes-arquitectura/spec.md`
- **Execution Order**: Slice 1 (`:core:security` + D1) → Slice 2 (manifiesto y backup) → Slice 3 (verificación y cierre)

---

## Pre-Flight Gate
- [x] `spec.md` status is `APPROVED` by developer (Toms, 2026-12-07).
- [x] YELLOW: nuevo módulo, `settings.gradle.kts` y `AndroidManifest.xml` aprobados (Toms, 2026-12-07).

---

## Slice 1: `:core:security` y dependencias D1
> Rules: `core/security/AGENTS.md`.
- [x] `include(":core:security")` en `settings.gradle.kts`.
- [x] `core/security/build.gradle.kts` (`convention.android.library`, `api(projects.core.domain)`, Koin), `consumer-rules.pro`, `AGENTS.md`.
- [x] `coreSecurityModule` vacío, añadido a `appModules` (lo cubre `KoinGraphVerificationTest`).
- [x] `:core:data` → `:core:security`; `:app` → `:core:security`.
- [ ] **Verify**: `./gradlew :core:security:assembleDebug :app:testDebugUnitTest`.

## Slice 2: Manifiesto y reglas de backup (ADR-0007)
- [x] `allowBackup="false"`, `dataExtractionRules`, `fullBackupContent` en `app/src/main/AndroidManifest.xml`.
- [x] `res/xml/data_extraction_rules.xml` y `res/xml/backup_rules.xml` excluyendo todos los dominios.
- [x] `ManifestPolicyTest` (sin `INTERNET`, backup desactivado, reglas exclude-all).
- [ ] **Verify**: `./gradlew :app:testDebugUnitTest :app:processDebugMainManifest` y revisar el manifiesto fusionado (sin `INTERNET`).

## Slice 3: Verificación final y cierre
- [x] `grep` de `retrofit|okhttp|workmanager|work-runtime|outbox`: solo comentarios que citan ADR-0002.
- [ ] `./gradlew testDebugUnitTest assembleDebug lintDebug` en verde.
- [x] `docs/context/PROJECT_STATE.md` actualizado.

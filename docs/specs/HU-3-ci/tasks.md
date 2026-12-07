# Implementation Tasks: HU-3 · Integración continua

- **Spec**: `docs/specs/HU-3-ci/spec.md`

## Pre-Flight Gate
- [x] `spec.md` aprobado por Toms el 2026-12-07 (incluye las aprobaciones YELLOW de §2).

## Slice 1: Toolchain
- [x] `foojay-resolver-convention` 1.0.0 en `settings.gradle.kts` y `build-logic/settings.gradle.kts`.
- [x] **Verify**: el plugin se resuelve y el build pasa en CI (PR #5). La descarga del JDK no se ejerció porque el runner ya trae JDK 21.

## Slice 2: Workflow
- [x] `.github/workflows/ci.yml` (tests, lint, assemble debug, informes si falla).
- [x] **Verify**: el workflow pasa en el PR #5 hacia `develop` (tests, lint y assembleDebug, ~4 min).

## Slice 3: Documentación
- [x] README: comando local de verificación y sección de CI.
- [x] `docs/context/PROJECT_STATE.md` actualizado.

## Slice 4: Bloqueo de fusión
- [x] Ruleset «CI obligatoria» activo en `develop` y `main`: PR obligatorio, check `Test, Lint & Assemble Debug`, sin borrado ni force-push, sin excepciones (2026-12-07).
- [x] **Verify**: reglas comprobadas con la API de GitHub (`rules/branches/develop` y `main`).

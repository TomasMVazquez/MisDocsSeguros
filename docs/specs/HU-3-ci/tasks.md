# Implementation Tasks: HU-3 · Integración continua

- **Spec**: `docs/specs/HU-3-ci/spec.md`

## Pre-Flight Gate
- [ ] `spec.md` aprobado por Toms (incluye las aprobaciones YELLOW de §2).

## Slice 1: Toolchain
- [x] `foojay-resolver-convention` 1.0.0 en `settings.gradle.kts` y `build-logic/settings.gradle.kts`.
- [ ] **Verify**: `./gradlew help` sin el aviso de JDK auto-provisionado (equipo de Toms).

## Slice 2: Workflow
- [x] `.github/workflows/ci.yml` (tests, lint, assemble debug, informes si falla).
- [ ] **Verify**: el workflow pasa en el PR hacia `develop`.

## Slice 3: Documentación
- [x] README: comando local de verificación y sección de CI.
- [x] `docs/context/PROJECT_STATE.md` actualizado.

## Slice 4: Bloqueo de fusión
- [ ] Protección de `develop` y `main`: PR obligatorio y check `Test, Lint & Assemble Debug` en verde.
- [ ] **Verify**: un PR de prueba con un test roto no se puede fusionar.

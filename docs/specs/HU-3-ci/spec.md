# Feature Spec: HU-3 · Integración continua

- **Status**: `IMPLEMENTED` (aprobado por Toms el 2026-12-07)
- **Slug**: `HU-3-ci`
- **Target Modules**: ninguno de producción. Toca `.github/workflows/`, `settings.gradle.kts`, `build-logic/settings.gradle.kts`, `README.md`
- **Last Updated**: `2026-12-07`

---

## 1. Problem Statement & Goals

Hoy las pruebas y el lint solo se ejecutan si alguien se acuerda de lanzarlos en local. Queremos que GitHub Actions los ejecute en cada pull request para no fusionar código roto. Además, el JDK 21 del toolchain solo se resuelve si ya está en `~/.gradle/jdks` (deuda de HU-1, `review.md` hallazgo 2).

### Acceptance Criteria (de `docs/historias/INI-1.md`)
- [x] Dado un pull request en GitHub, cuando se abre o se actualiza, entonces GitHub Actions compila, ejecuta las pruebas unitarias y el lint.
- [x] Dado que alguna comprobación falla, cuando intento fusionar, entonces la fusión queda bloqueada (regla de protección de `develop` y `main` que exige el check `Test, Lint & Assemble Debug`).
- [x] Existe un comando local documentado en el README que ejecuta las mismas comprobaciones.

### Explicit Non-Goals (YAGNI)
- `cd-release.yml`, firma, secretos y subida a Play: se harán con la primera publicación (INI-6).
- Tests instrumentados en emulador, detekt/ktlint, cobertura.

---

## 2. YELLOW-Zone Approvals Required

- [x] `.github/workflows/ci.yml` nuevo (según `.agents/skills/android-ci-cd-github-actions/SKILL.md` §4).
- [x] Plugin de settings `org.gradle.toolchains.foojay-resolver-convention` **1.0.0** en `settings.gradle.kts` y `build-logic/settings.gradle.kts`. No cambia `gradle/libs.versions.toml` (un plugin de settings no puede leer el catálogo).
- [x] Protección de ramas `develop` y `main` en GitHub (ajuste del repositorio, lo hace Toms o Claude con su OK).
- Dependencias de la app, módulos, Room, manifiesto: `None`.

---

## 3. Diseño

### `ci.yml`
- Disparadores: `pull_request` y `push` a `develop` y `main`. `concurrency` cancela ejecuciones viejas de la misma rama.
- `permissions: contents: read`. Sin secretos.
- Job `verify` («Test, Lint & Assemble Debug») en `ubuntu-latest`, 25 min máx.:
  1. `actions/checkout@v7`
  2. `actions/setup-java@v6` con Temurin 21
  3. `gradle/actions/setup-gradle@v6` (caché de Gradle; también valida el wrapper). Solo `develop` y `main` escriben la caché.
  4. `./gradlew testDebugUnitTest --continue` (incluye `KoinGraphVerificationTest`)
  5. `./gradlew lintDebug`
  6. `./gradlew assembleDebug`
  7. Si falla: sube los informes de tests y lint como artefacto (7 días).

### Toolchain
- `foojay-resolver-convention` 1.0.0 (compatible con Gradle 9) en los dos `settings`, porque `build-logic` es un build incluido con su propio `jvmToolchain(21)`. Así Gradle descarga el JDK 21 si la máquina no lo tiene y desaparece el aviso que en Gradle 10 será un error.

### Comando local
`./gradlew testDebugUnitTest lintDebug assembleDebug`, documentado en el README.

---

## 4. Verificación

| Comprobación | Dónde |
| --- | --- |
| `./gradlew testDebugUnitTest lintDebug assembleDebug` pasa y no aparece el aviso del toolchain | Equipo de Toms (Android Studio) |
| El workflow pasa en el PR hacia `develop` | GitHub Actions |
| Un PR con un test roto queda bloqueado | GitHub, tras activar la protección |

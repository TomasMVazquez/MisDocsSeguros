# Revisión del General Framework IA · sprint 4

Fecha: 2026-12-08 · Fuente: `C:\Users\tomiv\Documents\Android\General Framework IA` (commit 591cc92, **v1.2.1**).
El proyecto usa el framework **v1.0.2** (bootstrap de HU-1 + `chore/update-ai-framework`, PR #2).

**Decisión de Toms (2026-12-08): «ok a todo»** — se adoptan las 8 propuestas, incluido el formato de pruebas del framework.

## Qué cambió en el framework (v1.1.0 → v1.2.1)

| Versión | Cambio | Archivos del framework |
| --- | --- | --- |
| v1.1.0 | Cobertura obligatoria con Kotlinx Kover: ≥ 80 % en `:domain`, ≥ 70 % global (`koverVerify` en la CI y en el DoD local). Alias `testDebugUnitTest` en los módulos JVM puros. | `build-logic/AGENTS.md`, `android-ci-cd-github-actions`, `android-testing`, `_TASKS_TEMPLATE.md` |
| v1.1.0 | `FRAMEWORK_STATE.md`: registro de versiones del propio framework. | nuevo |
| v1.1.1 | Índice obligatorio de skills en `AGENTS.md` §6 (tabla «si tocas X, lee antes Y»; toda UI carga `android-compose-ui` + `compose-accessibility`). Cada slice de `tasks.md` lista sus skills. | `AGENTS.md`, `_TASKS_TEMPLATE.md`, `multi-agent-workflow` |
| v1.2.0 | TDD obligatorio `RED → GREEN → REFACTOR`: primero stubs que compilan, pruebas que fallan (comprobado con Gradle), código mínimo, refactor. La spec aprobada se exige antes de escribir también las pruebas. | `AGENTS.md`, `spec-driven-development`, `android-testing`, plantillas de módulo, `_SPEC_TEMPLATE.md`, `_TASKS_TEMPLATE.md`, `multi-agent-workflow` (puerta 8 del Reviewer) |
| v1.2.1 | GIVEN-WHEN-THEN con formato propio: nombre `` `given …, when …, then …` `` (en `androidTest`, `given…_when…_then…`) y bloques `// Given`, `// When`, `// Then` en el cuerpo. | `android-testing`, `android-di-koin` y las mismas reglas que v1.2.0 |

Sin cambios: `android-compose-ui`, `android-error-handling`, `android-navigation`, `android-presentation-mvi`, `android-tech-radar`, `compose-accessibility`, `dependency-management`, `local-first-sync`, `TECH_RADAR_PROMPT.md`.

## Propuesta: qué adoptar

| # | Cambio | Propuesta | Por qué |
| --- | --- | --- | --- |
| 1 | Kover 80 % `:domain` / 70 % global | **Adoptar** (zona YELLOW: `libs.versions.toml`, `build-logic`, `ci.yml`) | Es la puerta de calidad nueva del framework. Hoy el código es poco y casi todo UI/políticas (excluidas), así que el umbral global puede fallar al principio: se comprueba con `./gradlew koverVerify` en tu máquina y, si falla, se ajusta en la misma rama. |
| 2 | Índice obligatorio de skills (§6) | **Adoptar** | Encaja con HU-7 (UI + accesibilidad) y evita que un agente se salte una skill. |
| 3 | TDD `RED → GREEN → REFACTOR` | **Adoptar, adaptado** | La nube no ejecuta Gradle: el RED se comprueba en la nube solo con pruebas JVM puras (kotlinc); el resto, en tu compilación local. Las pruebas van en un commit anterior al código. |
| 4 | Formato GIVEN-WHEN-THEN | **Decidir** | Choca con la regla de la retro del sprint 3 (`` `GIVEN … WHEN … THEN …` ``). Propongo pasar al formato del framework (`` `given …, when …, then …` `` + bloques `// Given/When/Then`) para que proyecto y framework coincidan; las pruebas existentes se renombran cuando se toquen. |
| 5 | `docs/adr/_ADR_TEMPLATE.md` | **Adoptar** | El proyecto no la tiene. |
| 6 | `FRAMEWORK_STATE.md` | **No copiar** | Es el registro del framework. En `PROJECT_STATE.md` se anota «Framework: v1.2.1». |
| 7 | `.gitignore` | **Mantener el del proyecto** + añadir `Desktop.ini`, `.vscode/`, `*.swp`, `*~` | El del framework es la semilla de bootstrap y no ignora `build/` ni `.gradle/`. |
| 8 | `README.md`, `android_ai_framework_prompt.md`, plantilla de `PROJECT_STATE.md` | **No aplica** | Son del framework y del bootstrap; el proyecto tiene los suyos. |

Se conservan sin tocar las reglas propias del proyecto: regla de proceso de `ORCHESTRATOR.md`, sprints y ramas (`sprint/NN`, `HU-n-…`, reglas 1a–1c), QA (a) y (b), «comentarios solo para el porqué», y ADR-0002 (sin red, Outbox ni WorkManager), que manda sobre las partes del framework que hablan de Retrofit o sincronización.

## Después de la aprobación

Rama `chore-actualizar-framework-android` desde `sprint/04`: copiar las skills y plantillas aprobadas, adaptar `AGENTS.md` y `docs/dod.md`, y añadir Kover si se aprueba. Luego compilación local tuya (`./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`), PR contra `sprint/04` y revisión.

## Ajuste tras la primera compilación (2026-12-08)

`koverVerify` dio 61,96 % de cobertura global (mínimo 70 %). Se añaden pruebas para `DefaultAppDispatchers` y `LogErrorReporter`, y se excluyen del informe global `MainActivity`, `MisDocsSegurosApp` y `DataStoreFactory`: son puntos de entrada de Android y fábricas de plataforma que solo se pueden ejecutar con pruebas instrumentadas, igual que el framework ya excluye DI, navegación y sistema de diseño.

# Revisión del General Framework IA · sprint 6

Fecha: 2026-12-09 · Fuente: `C:\Users\tomiv\Documents\Android\General Framework IA` (commit 9dcd7d3, **v1.3.4**).
El proyecto usa el framework **v1.2.1** (revisión anterior: `docs/framework/revision-v1.2.1.md`).

**Decisión de Toms (2026-12-09): «aprobado»** a la tabla completa, y «Migrar ahora, antes de las historias» para el punto 6.

## Qué cambió en el framework (v1.2.1 → v1.3.4)

| Versión | Cambio |
| --- | --- |
| v1.3.0 | Se presenta como «playbook» de gobierno (reglas, no un proyecto que compila). **4 arquetipos de datos** por feature: `LOCAL_ONLY`, `ONLINE_TRANSACTIONAL`, `CACHED_READ_ONLY`, `OFFLINE_FIRST_OUTBOX` (ya no es obligatorio el Outbox en todas partes). **Triaje en 3 niveles**: Tier S (≤ 50 líneas en 1–2 módulos, sin spec), Tier M (añadido pequeño en una feature existente, plan de 10 líneas en el chat + «OK»), Tier L (spec completa). TDD solo para código con comportamiento (no para `data class`, `enum`, claves de navegación, módulos Koin ni tokens de tema). **Konsist**: `ArchitectureBoundaryTest` en `:app` que bloquea imports prohibidos entre capas, repositorios inyectados en ViewModels y `Color(0x…)` en features. |
| v1.3.1 | Plugins de datos «opt-in» (`room`, `remote`, `work`) sobre un `feature.data` neutro. «Feature Footprint» (`FULL_STACK` o `UI_ONLY`, sin módulo `:data` vacío) separado del arquetipo. Las peticiones de solo lectura no crean rama. |
| v1.3.2 | `.gitattributes` con `* text=auto eol=lf`. Plugin `convention.android.datastore`. `:core:data` declara librerías de almacenamiento solo con `implementation(...)`. Ramas `<tipo>/HU-<n>-<resumen>` (≤ 4 palabras). |
| v1.3.3 | Tink fuera del plugin de DataStore (solo se añade al cifrar secretos). Merge a `develop` por PR o `--no-ff`. |
| v1.3.4 | **Estructura de paquetes por pantalla** en `:presentation`: `screens/<pantalla>/` con `interactions/` (UiState, UiAction, UiEffect, `On<Pantalla>Navigation`), `mappers/` (`toUiModel()`, `toUiText()`, prohibidos dentro del ViewModel), `components/`, `<Pantalla>Screen.kt` (con estado: ViewModel, efectos, `onNavigation`, `screenState`) y `<Pantalla>Content.kt` (sin estado, con previews). **Un `@Composable` por archivo.** Sustituye al par actual `*Route` + `*Screen`. |

Archivos del framework que cambian: `AGENTS.md`, `build-logic/AGENTS.md`, plantillas `data.AGENTS.md` y `presentation.AGENTS.md`, `_SPEC_TEMPLATE.md`, `_TASKS_TEMPLATE.md` y 10 skills (`android-compose-ui`, `android-di-koin`, `android-error-handling`, `android-navigation`, `android-presentation-mvi`, `android-tech-radar`, `android-testing`, `local-first-sync`, `multi-agent-workflow`, `spec-driven-development`). Sin cambios: `android-ci-cd-github-actions`, `compose-accessibility`, `dependency-management`, `TECH_RADAR_PROMPT.md`.

## Cómo está el proyecto hoy frente a v1.3.4

- Ya cumple: `convention.android.room` es opt-in, `:core:data` usa `implementation(...)` para DataStore, Koin `verify()` en `:app`, merges por PR (equivale a `--no-ff`), `designsystem` en `:core:ui`, sin red ni Outbox (ADR-0002 = `LOCAL_ONLY`).
- No cumple: no hay Konsist; el `debug` no está declarado explícitamente en `:app`; `.gitattributes` no tiene `* text=auto eol=lf` (1 archivo con CRLF); las 3 pantallas (biblioteca, detalles, visor) usan `*Contract.kt` + `*Route`/`*Screen` en un archivo, con varios `@Composable` por archivo y algún mapeo dentro de la capa de pantalla.

## Propuesta: qué adoptar

| # | Cambio | Propuesta | Por qué |
| --- | --- | --- | --- |
| 1 | Skills y plantillas v1.3.4 | **Adoptar** (copiar las 10 skills, plantillas de módulo, `_SPEC_TEMPLATE`, `_TASKS_TEMPLATE`) | Es la base de todo lo demás. |
| 2 | Triaje Tier S / M / L | **Adoptar, adaptado** | Las historias del sprint siguen siendo Tier L (spec aprobada). Los DEF-n de las pruebas manuales pueden ir por Tier S. Tier M se usa para cambios pequeños dentro de una historia ya aprobada. Gradle, manifest y Room siguen en zona YELLOW en cualquier nivel. |
| 3 | Arquetipo de datos y Feature Footprint en cada spec | **Adoptar** | La feature `library` es `FULL_STACK` + `LOCAL_ONLY`, coherente con ADR-0002. Solo añade dos líneas a la spec. |
| 4 | TDD solo en código con comportamiento | **Adoptar** | Evita pruebas de ceremonia sobre `data class` y claves de navegación; la cobertura Kover no cambia. |
| 5 | Konsist (`ArchitectureBoundaryTest` en `:app`) | **Adoptar** (YELLOW: dependencia nueva en `libs.versions.toml`, necesita tu compilación local) | Convierte en prueba automática reglas que hoy solo revisa el Reviewer (capas, repositorio en ViewModel, colores literales). |
| 6 | Estructura `screens/<pantalla>/` + `Screen`/`Content` + un `@Composable` por archivo | **Adoptar y migrar ahora** (decisión de Toms) | Se migran las 3 pantallas ahora, en esta rama y antes de HU-19, HU-12 y HU-15: las tres historias tocan esas pantallas y, si se migrara después, habría conflictos y doble trabajo. Es un refactor sin cambio de comportamiento; las pruebas existentes deben seguir en verde. |
| 7 | Ramas `<tipo>/HU-<n>-…` | **Mantener la regla del proyecto** (`HU-<n>-…`, `DEF-<n>-…`, `chore-…`, desde `sprint/NN`) | La elegiste tú el 2026-12-08 y encaja con el flujo de sprints; el framework parte de `develop`, que aquí no aplica. |
| 8 | `buildTypes` `debug` explícito (`.debug` / `-debug`) | **Adoptar, en un sprint posterior** (YELLOW) | El sufijo `.debug` cambia el id de la app de depuración: se instalaría como otra app en tu móvil y no vería los documentos guardados en la actual. Mejor hacerlo junto con INI-2 (cifrado), cuando se reinstale de todas formas. |
| 9 | `.gitattributes` `* text=auto eol=lf` | **Adoptar** | Un cambio de una línea; normaliza el único archivo con CRLF. |
| 10 | Tink fuera del plugin de DataStore | **No aplica ahora** | Sin cifrado hasta INI-2; se tendrá en cuenta allí. |
| 11 | `FRAMEWORK_STATE.md`, `README.md`, `android_ai_framework_prompt.md` | **No copiar** | Son del framework. En `PROJECT_STATE.md` se anota «Framework: v1.3.4». |

Se conservan las reglas propias del proyecto: `ORCHESTRATOR.md`, sprints y ramas (reglas 1a–1c), QA (a) y (b), pruebas manuales juntas en `sprint/NN`, «comentarios solo para el porqué» y ADR-0002.

## Después de la aprobación

En esta rama (`chore-revisar-framework-actualizado`, desde `sprint/06`): copiar skills y plantillas, adaptar `AGENTS.md`, `ORCHESTRATOR.md` y `docs/dod.md`, `.gitattributes`, Konsist y, si se aprueba el punto 6, la migración de las 3 pantallas. Como hay cambio de Gradle, necesita tu compilación local antes del merge (`./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`). Luego PR contra `sprint/06`, revisión y merge con tu OK; después arrancan HU-19, HU-12 y HU-15 en paralelo.

## Cómo se aplicó (2026-12-09)

- Skills y plantillas v1.3.4 copiadas tal cual (no tenían cambios locales), tanto en `docs/templates/module-rules/` como en los `AGENTS.md` de los módulos. Como los skills hablan de ramas desde `develop`, la nueva regla 1d de `AGENTS.md` deja claro que mandan las reglas 1a–1c. `AGENTS.md` adapta el triaje Tier S/M/L a las ramas de la regla 1c y deja Gradle, manifest, dependencias y Room en zona YELLOW en todos los niveles. `build-logic/AGENTS.md` toma la versión del framework y conserva la nota del proyecto sobre los filtros de Kover.
- `.gitattributes` con `* text=auto eol=lf`; se normalizó `docs/pruebas/HU-1.md`, el único archivo con CRLF.
- Konsist 0.18.1 (última estable; 1.0.0 sigue en beta) como `testImplementation` de `:app` desde `convention.android.application`. `ArchitectureBoundaryTest` con las 4 reglas del framework; probado en la nube con kotlinc: 4/4 en verde, y en rojo al introducir una violación.
- Migración de las pantallas: `screens/library`, `screens/details` y `screens/viewer`. Los efectos del ViewModel no cambian; cada `<Pantalla>Screen` los traduce a su `On<Pantalla>Navigation` y `libraryEntries()` los conecta con la app, así que `:app` no cambia. Biblioteca y detalles agrupan snackbar y scope en `LibraryState` y `DocumentDetailsState`.
- Verificación en la nube: las 44 pruebas de presentación (ViewModels, que también cubren los mappers, y zoom) pasan compiladas con stubs JVM. La compilación de Compose y Gradle solo se comprueba en el build local de Toms.
- Revisión del Reviewer (sin bloqueantes): se actualizaron las plantillas de módulo, se añadió la regla 1d, los componentes y mappers pasan a `internal`, y se anota en `build-logic/AGENTS.md` que el `debug` explícito sigue pendiente. `LibraryState` y `DocumentDetailsState` quedan sin prueba propia: son pocas líneas que necesitan Compose (`SnackbarHostState`) y no se pueden probar en la nube; si `koverVerify` bajara del 70 %, se añade su prueba. `ORCHESTRATOR.md` y `docs/dod.md` no necesitan cambios: la DoD ya exige `testDebugUnitTest`, que incluye `ArchitectureBoundaryTest`.

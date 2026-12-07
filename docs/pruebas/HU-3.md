# Pruebas de HU-3: Integración continua

- Historia: docs/historias/INI-1.md (HU-3) · PR #5 (rama chore/hu-3-ci, head 2f8aa17, fusionado en develop con 1f77d48)
- Ejecutado por: QA, 2026-12-07
- Evidencias: docs/specs/HU-3-ci/spec.md y tasks.md, revisión de .github/workflows/ci.yml, settings.gradle.kts, build-logic/settings.gradle.kts y README.md en origin/sprint/02; check runs de GitHub «Test, Lint & Assemble Debug» en 2f8aa17 (PR #5), 1f77d48 (push a develop), 8750b91 (PR #6) y 7db8898 (PR #11), todos `success`; reglas de rama leídas con la API de GitHub (`rules/branches/develop` y `main`)
- Re-ejecución: 2026-12-07 sobre `sprint/02` (247419a): ci.yml, README y reglas de develop/main revisados de nuevo con la API de GitHub; mismos resultados. Registro retroactivo: HU-3 se fusionó en develop antes de fijar el QA (a) en AGENTS.md (regla 1b).

| Caso | Criterio | Pasos | Resultado esperado | Resultado obtenido |
| --- | --- | --- | --- | --- |
| TC-1 | 1 · CI en cada PR | Revisar ci.yml y los check runs de los PR #5, #6 y #11 | Al abrir o actualizar un PR, GitHub Actions compila, ejecuta las pruebas unitarias y el lint | PASA (ci.yml: `pull_request` y `push` a develop/main; job «Test, Lint & Assemble Debug» con `testDebugUnitTest --continue`, `lintDebug` y `assembleDebug`. Verde en PR #5 (~4 min), PR #6 y PR #11, donde los 3 pasos terminan en `success`. Por decisión de Toms no corre en los PR de historia hacia sprint/NN, ver Defectos) |
| TC-2 | 2 · Fusión bloqueada si falla | `gh api repos/.../rules/branches/develop` y `.../main` | develop y main exigen PR y el check en verde para fusionar | PASA (ambas ramas: reglas `pull_request`, `required_status_checks` con el contexto «Test, Lint & Assemble Debug», `deletion` y `non_fast_forward`. No se ha probado con un PR con un test roto, ver Defectos) |
| TC-3 | 3 · Comando local documentado | Revisar README.md, sección «Integración continua» | El README documenta un comando local con las mismas comprobaciones que la CI | PASA (README.md: `./gradlew testDebugUnitTest lintDebug assembleDebug`, mismo conjunto que ci.yml; también en el comentario de cabecera de ci.yml) |

Comprobaciones adicionales (checklist §4 del SKILL.md, las que aplican):

- Toolchain: `org.gradle.toolchains.foojay-resolver-convention` 1.0.0 en settings.gradle.kts y build-logic/settings.gradle.kts, como pide la spec. Sin cambios en gradle/libs.versions.toml.
- Seguridad del workflow: `permissions: contents: read`, sin secretos; caché de Gradle de solo lectura fuera de develop/main; `concurrency` cancela ejecuciones viejas; informes subidos solo si falla (7 días).

## Defectos

Ninguno crítico, alto ni medio. Observaciones de prioridad baja, ninguna bloqueante:

- Bajo · Alcance del disparador: ci.yml solo corre en PR hacia develop y main, así que los PR de historia hacia sprint/NN (por ejemplo #9 y #10) se fusionan sin CI. Es una decisión explícita de Toms (docs/sprints/sprint-02.md, «Ramas del sprint»), pero el README dice «En cada pull request» sin matizarlo. Conviene aclararlo en el README o en el criterio.
- Bajo · El bloqueo de fusión solo se comprobó en la configuración del ruleset (API). La comprobación «Un PR con un test roto queda bloqueado» de la spec §4 no se ha ejecutado.
- Bajo · La descarga del JDK 21 por foojay no se ha ejercido en CI porque el runner ya trae JDK 21 (lo anota tasks.md, Slice 1).

## Resultado

HU-3 APROBADA en QA: 3/3 casos pasan (0 pendientes, 0 fallos).

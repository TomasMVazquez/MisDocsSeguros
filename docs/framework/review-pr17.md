# Revisión · PR #17 (framework v1.2.1)

- Fecha: 2026-12-08 · Reviewer en contexto limpio (subagente) · Diff `sprint/04...chore-actualizar-framework-android`
- Veredicto: **sin bloqueantes**. Recomendación: pasar a QA.

| # | Tipo | Hallazgo | Resolución |
| --- | --- | --- | --- |
| 1 | MEJORA | `AGENTS.md` §3 no tenía el cambio de v1.2.1 en Implementer (TDD) y Reviewer (disciplina TDD) | Corregido en este PR |
| 2 | MEJORA | La zona GREEN seguía con `git switch -c <type>/<slug>`, que contradice la regla 1c | Corregido: ramas según la regla 1c |
| 3 | MEJORA | `build-logic/AGENTS.md` decía que el plugin de librería aplica filtros de Kover; los filtros solo están en `:app` | Corregido el texto |
| 4 | MEJORA | Las exclusiones de Kover viven solo en el plugin de la app; los informes por módulo miden otra cosa | Pendiente: extraer `configureKoverExclusions()` cuando haya módulos de feature con lógica (PROJECT_STATE §5) |
| 5 | MEJORA | `LogErrorReporterTest` no tiene aserción: es una prueba de humo y no comprueba que no se registra el mensaje (PII) | Pendiente: extraer el formato del log a una función pura y probarlo (PROJECT_STATE §5) |
| 6 | MEJORA | El DoD de `domain.AGENTS.md` pedía `:test`, que no ejecuta `koverVerify` | Corregido: `:core:domain:koverVerify` (plantilla y módulo) |
| 7 | MEJORA | Import de Kover fuera de orden en `KotlinDomainConventionPlugin.kt` | Corregido |
| 8 | MEJORA | En módulos Android, `koverVerify` cubre todas las variantes y también lanza `testReleaseUnitTest` | Aceptado así; se anota en PROJECT_STATE §5 |

Puertas del Reviewer (framework, 9): todas PASA (3 y 6 no aplican). Regla de comentarios «solo el porqué»: PASA. Compilación local de Toms (`testDebugUnitTest koverVerify lintDebug assembleDebug`): PASA.

## QA

Es una tarea técnica, sin `docs/pruebas/` propio (`sprint-04.md`). Criterios de «hecho» de la tarjeta de Trello:

| Criterio | Resultado |
| --- | --- |
| Hay una lista de diferencias | PASA: `docs/framework/revision-v1.2.1.md` |
| Toms aprueba qué se adopta | PASA: «ok a todo», 2026-12-08 |
| Cambios aplicados en `chore-actualizar-framework-android` respetando las reglas propias del proyecto | PASA (revisión, sin bloqueantes) |
| Compilación local en verde | PASA: BUILD SUCCESSFUL en la máquina de Toms (2026-12-08), incluido `koverVerify` |

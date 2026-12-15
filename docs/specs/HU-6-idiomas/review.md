# Revisión: PR #14 · HU-6

- Veredicto: SIN BLOQUEANTES
- Revisado por: Reviewer (subagente de contexto limpio), 2026-12-08, sobre `HU-6-espanol-e-ingles` (e848338 → 6659cfb) contra `sprint/03`
- Contra: `docs/specs/HU-6-idiomas/spec.md` (aprobada el 2026-12-08), `docs/historias/INI-1.md` (HU-6), `AGENTS.md`, `.agents/skills/multi-agent-workflow/SKILL.md` §4
- Evidencia: `./gradlew testDebugUnitTest lintDebug assembleDebug` en verde en local (Toms, 2026-12-08); app probada en el móvil en es, en y fr (Toms, «todo ok»); pruebas nuevas compiladas con `kotlinc` y en verde.
- Puertas del framework: 1 Fidelidad a la spec (YAGNI): OK · 2 Onion: OK (sin código de producción) · 3 UseCases: OK (no aplica) · 4 Local-first: OK (no aplica) · 5 Errores / `UiText`: OK · 6 Compose, tema y accesibilidad: OK · 7 Koin: OK (sin cambios) · 8 Calidad de pruebas: OK · 9 Seguridad y manifiesto: OK
- Zona YELLOW: `localeFilters` en `app/build.gradle.kts`, aprobado con la spec (§2) y aceptado por AGP 9.5.3 en la compilación de Toms. Sin cambios en `build-logic/`, archivos raíz, `libs.versions.toml` ni manifiesto.

## Hallazgos

| Tipo (BLOQUEANTE / MEJORA) | Archivo:línea | Problema | Propuesta | Seguimiento |
| --- | --- | --- | --- | --- |
| MEJORA | `HardcodedTextPolicyTest.kt` (detección de previews) | `@Preview` sobre `annotation class` o `@Preview @Composable fun` en una línea podían hacer que la siguiente función real se tratara como preview (falso negativo). | Apagar la marca al declarar otra cosa y mirar `fun` en la línea de la anotación. | HECHO |
| MEJORA | `HardcodedTextPolicyTest.kt` (fin de la preview) | El fin se detectaba con `}` en la columna 0: fallaba con cuerpos de expresión y previews sangradas. | Contar llaves desde la línea del `fun`. | HECHO (cuenta llaves; cuerpos `=` en una o varias líneas) |
| MEJORA | `HardcodedTextPolicyTest.kt` (`label =`) | Falso positivo previsible con `label` de las APIs de animación (nombre de depuración). | Excluir `animate…AsState`, `updateTransition`, `Crossfade`, `AnimatedContent`. | HECHO (anotado en la spec) |
| MEJORA | `HardcodedTextPolicyTest.kt` (patrones) | Faltaban `BasicText("…")` y `onClickLabel = "…"`; los literales en otra línea no se detectan. | Añadirlos y anotar el límite en el KDoc. | HECHO |
| MEJORA | `TranslationsPolicyTest.kt` | La comparación no tenía prueba propia con datos de ejemplo. | Función pura probada con mapas de ejemplo. | HECHO (`translationProblems`) |
| MEJORA | Las tres pruebas de política | Recorrido del proyecto (`File("..")`) repetido en tres pruebas. | Helper común `projectRoot()`. | NO HECHO: se deja para cuando haya una cuarta prueba (regla de tres); comportamiento igual al de `ThemeTokensPolicyTest`. |
| MEJORA | `AGENTS.md` (Fast-Path) | Seguía diciendo `fix/<slug>`; la regla 1c no nombraba el trabajo técnico sin historia. | Alinear con la regla 1c. | HECHO (`DEF-<n>-<resumen>`, `chore-<resumen>`) |
| MEJORA | `docs/prompts/plantillas.md` (Defecto) | Seguía con `fix/DEF-<n>-<slug>`. | `DEF-<n>-<resumen>`. | HECHO (los skills del framework quedan cubiertos por la precedencia de `AGENTS.md`) |
| MEJORA | `spec.md` | Aclaración del criterio 3 aún como propuesta; casilla YELLOW sin marcar; descripción de `TranslationsPolicyTest` desfasada. | Actualizar la spec. | HECHO |
| MEJORA | `PROJECT_STATE.md` | Idiomas dentro del paréntesis de `designsystem`; `:app` sin las pruebas de política. | Separarlo y añadirlas. | HECHO |
| MEJORA | QA (a) | Criterio 2 probado solo con un idioma en la lista. | Añadir casos con «inglés, español» y «francés, español». | Anotado en `docs/pruebas/HU-6.md` como comprobación opcional. |
| MEJORA | commit 3349f87 | Cambio de proceso (nombres de rama) dentro del PR de la historia. | Aceptarlo y anotarlo; en adelante, rama `chore` aparte. | HECHO (anotado en `sprint-03.md`) |

- Recomendación: pasar a QA (a).

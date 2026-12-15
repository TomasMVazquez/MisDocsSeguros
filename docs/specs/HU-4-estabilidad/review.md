# Revisión · PR #20 (HU-4 · Medir la estabilidad sin SDK de terceros)

- Fecha: 2026-12-08 · Reviewer en contexto limpio (subagente) · Diff `sprint/04...HU-4-medir-estabilidad`
- Veredicto: **sin bloqueantes**. Recomendación: pasar a QA.

| # | Tipo | Hallazgo | Resolución |
| --- | --- | --- | --- |
| 1 | MEJORA | Faltaban SDK habituales (mediación de AdMob, UMP, AppMetrica, Flurry, CleverTap, OneSignal, ACRA, InMobi, Vungle, Chartboost, Pangle) y casos de prueba para `firebase-bom` o `play-services-ads-lite` | Añadidos a la lista y a las pruebas |
| 2 | MEJORA | No revisaba los plugins de `build-logic`; un comentario que nombrara un SDK daba falso positivo | Incluidos los `.kt` de `build-logic`; se ignoran las líneas de comentario (`#`, `//`), con caso de prueba |
| 3 | MEJORA | El README prometía datos «en cuanto se instala» | Corregido: llegan con retraso y necesitan un mínimo de usuarios |
| 4 | MEJORA | Estado del sprint, PROJECT_STATE, spec y pruebas sin el PR #20 ni la compilación en verde | Corregido |
| 5 | MEJORA | El bloque «Estado» del README no mencionaba HU-4 | Corregido |

Puertas: 1 fidelidad PASA (criterio 2 pendiente hasta INI-6 por decisión de Toms) · 2–7 no aplican · 8 TDD (RED d212a36 → GREEN e4bb59b), given/when/then y Kover PASA · 9 seguridad PASA.

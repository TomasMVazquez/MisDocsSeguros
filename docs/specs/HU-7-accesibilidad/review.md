# Revisión · PR #19 (HU-7 · Accesibilidad base)

- Fecha: 2026-12-08 · Reviewer en contexto limpio (subagente) · Diff `sprint/04...HU-7-accesibilidad-base`
- Veredicto: **sin bloqueantes**. Recomendación: pasar a QA.

| # | Tipo | Hallazgo | Resolución |
| --- | --- | --- | --- |
| 1 | MEJORA | Al agrupar el estado vacío, todo el bloque queda como encabezado (se anuncia «título, mensaje, encabezado») | Aceptado para un estado vacío; TC-3 lo dice así |
| 2 | MEJORA | El detector no veía la API antigua `LocalMinimumInteractiveComponentEnforcement provides false`; marcaría también `LocalMinimumInteractiveComponentSize provides 48.dp` (sube el mínimo) | Añadida la API antigua con su caso de prueba; el falso positivo se salva con `// a11y:` |
| 3 | MEJORA | Detector línea a línea: marca también comentarios y no ve constantes (`maxLines = MAX_LINES`) ni el corte interno de componentes como `TopAppBar` | Límite conocido; la QA manual cubre la barra superior |
| 4 | MEJORA | `docs/pruebas/HU-7.md` y `tasks.md` decían que faltaba la compilación local | Corregido |

Puertas: 1 fidelidad PASA (cambios 1–3; el 4 no hace falta: título completo a letra máxima) · 2 capas PASA · 3–5 y 7 no aplican · 6 Compose y accesibilidad PASA · 8 TDD (RED 4d064a3 → GREEN 13fafe5 → Compose afdfa1c), formato given/when/then y Kover PASA · 9 seguridad PASA.

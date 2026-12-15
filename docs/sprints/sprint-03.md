# Sprint 03 · 2026-12-08 → 2026-12-14

- Estado: CERRADO el 2026-12-08 (PR #16 `sprint/03 → develop` fusionado, 57b9402). Empezó un día antes de lo previsto (14 dic) porque el sprint 2 se cerró antes; las fechas del plan se desplazan (regla «no hay trabajo entre sprints», ver `sprint-02.md`).
- Objetivo del sprint: la app se muestra en el idioma del móvil (español o inglés, con inglés por defecto) y al abrirla se ve la pantalla de inicio aprobada con el estado vacío de la biblioteca.
- Capacidad: 4 h por semana · Compromiso: HU-6 (2), HU-2 (2) = 4 puntos
- Velocidad de referencia: sprint 1 = 3 puntos, sprint 2 = 8 puntos (5 el mismo día de inicio). Se mantiene el compromiso de 4 puntos del plan.
- Rama del sprint: `sprint/03`, creada desde `develop` (4e79662) el 2026-12-08.

## Historias comprometidas

Orden de trabajo: HU-6 → HU-2. HU-6 va primero para que los textos nuevos de HU-2 nazcan ya en español e inglés y con las comprobaciones de idioma activas.

| Historia | Puntos | Estado |
| --- | --- | --- |
| HU-6 · App en español e inglés | 2 | HECHA: PR #14 fusionado en `sprint/03` el 2026-12-08 (revisión sin bloqueantes, QA (a) 4/4) |
| HU-2 · Pantalla de inicio | 2 | HECHA: PR #15 fusionado en `sprint/03` el 2026-12-08 (revisión sin bloqueantes, QA (a) 2/2) |
| **Total** | **4** | |

- Flujo por historia (`AGENTS.md`, regla 1b): rama desde `sprint/03` → `spec.md` aprobado por Toms → slices → compilación local en verde (`./gradlew testDebugUnitTest lintDebug assembleDebug`, Toms) → PR contra `sprint/03` → Reviewer → QA (a) en `docs/pruebas/HU-n.md` → fusión aprobada por Toms.
- Cambios en Gradle o en el manifiesto (zona YELLOW) se señalan en el `spec.md` y se aprueban con él.
- Sprints 3 y 4 coinciden con las fiestas: si la capacidad baja, HU-2 pasa al sprint 4 sin cambiar el orden.
- Cambio de proceso (Toms, 2026-12-08): las ramas de historia se llaman `HU-n-<resumen de 4 palabras como máximo>` (regla 1c de `AGENTS.md`). Se registró dentro del PR de HU-6 (#14); los próximos cambios de proceso van en una rama `chore-…` aparte.
- Apuntar las horas reales dedicadas para recalibrar la velocidad.

## Plan de los siguientes sprints (orientativo)

| Sprint | Fechas | Historias | Puntos |
| --- | --- | --- | --- |
| Sprint 4 | 15–21 dic | HU-7 Accesibilidad base, HU-4 Medir la estabilidad | 3 |

## Tablero (Trello «MisDocsSeguros»)

HU-6 y HU-2 encabezan «Listo (DOR)» en el orden de trabajo, con el comentario «Sprint 3». Con el PR abierto pasan a «En revisión (PR)»; al fusionar, a «Hecho».

## Estado

2026-12-08: planning hecha, rama `sprint/03` creada. Empieza HU-6 (Desarrollador): `spec.md` en `docs/specs/HU-6-idiomas/` a la espera de la aprobación de Toms. Sin bloqueos.
2026-12-08: HU-6 hecha (PR #14 en `sprint/03`). Empieza HU-2 en la rama `HU-2-pantalla-de-inicio`: `spec.md` a la espera de la aprobación de Toms.
2026-12-08: spec de HU-2 aprobada (sin chips ni botones; módulo `:feature:library:presentation`), compilación local y prueba en el móvil OK; PR #15 revisado sin bloqueantes y QA (a) aprobado. Falta la fusión en `sprint/03` y después el QA del sprint.
2026-12-08: HU-2 fusionada (PR #15). Alcance del sprint completo; PR `sprint/03 → develop` (#16) abierto para la CI del QA del sprint.
2026-12-08: QA del sprint aprobado, retro hecha y PR #16 fusionado en `develop` (57b9402). Sprint 3 CERRADO.

## Cierre

- Review (2026-12-08): hechas según el DOD HU-6 (PR #14) y HU-2 (PR #15), ambas con revisión sin bloqueantes, QA (a) aprobado, compilación local y prueba en el móvil de Toms. No terminado: nada.
- Objetivo del sprint: cumplido (la app sigue el idioma del móvil y abre en la biblioteca vacía del diseño).
- Velocidad: 4 puntos, hechos el mismo día de inicio · Horas reales: sin apuntar.

## QA del sprint (momento b)

Regresión ligera sobre `sprint/03` (e164e55), 2026-12-08:

| Comprobación | Resultado |
| --- | --- |
| Cada historia tiene su `docs/pruebas/HU-n.md` | PASA (HU-6 4/4, HU-2 2/2) |
| CI «Test, Lint & Assemble Debug» en el PR #16 (`sprint/03 → develop`) | PASA (`success` en e164e55, 13:54 UTC): compila el módulo nuevo `:feature:library:presentation` y ejecuta las pruebas de política de HU-6 (`TranslationsPolicyTest`, `HardcodedTextPolicyTest`) sobre los textos de HU-2 |
| Casos clave repetidos: HU-6 TC-4 (sin textos a mano, traducciones completas) y HU-2 TC-1 (arranca en la biblioteca vacía) | PASA (pruebas de política en la CI; HU-2 en el móvil de Toms en español e inglés, que también cubre HU-6 TC-1/TC-2 con textos traducibles visibles) |
| Regresión de sprints anteriores: `ThemeTokensPolicyTest`, `ManifestPolicyTest`, `ColorSchemesTest`, `KoinGraphVerificationTest` | PASA (en la misma CI) |

Defectos: ninguno (sin DEF-n). Opcional no ejecutado: HU-6 con varios idiomas en la lista del móvil («inglés, español» / «francés, español»). Resultado: APROBADO el 2026-12-08.

## Retrospectiva

2026-12-08 con Toms.

- Bien: la gestión de ramas y los nombres nuevos (`HU-n-<resumen>`); el orquestador habla con Toms y es quien gestiona los subagentes.
- Mejorar: (1) los nombres de las pruebas no siguen GIVEN-WHEN-THEN; (2) demasiados comentarios en el código: deben explicar el porqué cuando el código no es autoexplicativo (ejemplo: el KDoc de `EmptyState.kt`, innecesario con la preview); (3) `LibraryScreen` no sigue del todo la estructura de paquetes acordada.
- Acciones:
  1. GIVEN-WHEN-THEN y «comentarios solo para el porqué» como reglas en `AGENTS.md` (sección 4), `docs/dod.md`, `docs/prompts/desarrollador.md` y `reviewer.md` (hecho en el cierre). Las pruebas existentes se renombran cuando se toquen.
  2. Quitados los comentarios innecesarios de `EmptyState.kt` (hecho en el cierre).
  3. Estructura de `:feature:library:presentation`: `LibraryKey` y `libraryEntries()` deben ir en el subpaquete `navigation` (como indica el framework); el par `LibraryRoute`/`LibraryViewModel` + `LibraryScreen(state, onAction)` llega con la primera historia de INI-3, cuando la pantalla tenga datos. Se planifica en la planning del sprint 4.

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD (2026-12-08)
- [x] QA de cada historia registrado: `docs/pruebas/HU-6.md` y `HU-2.md`
- [x] QA del sprint sobre sprint/03 (regresión ligera con CI en verde): aprobado el 2026-12-08
- [x] PR sprint/03 → develop aprobado y fusionado (PR #16, 2026-12-08, 57b9402)
- [x] Retrospectiva registrada (2026-12-08)
- [x] Trello y PROJECT_STATE.md al día (2026-12-08)

# Sprint 04 · 2026-12-08 → 2026-12-14

- Estado: CERRADO el 2026-12-08 (PR #21 fusionado en `develop`, 0ae8988). Empezó el mismo día en que se cerró el sprint 3 (regla «no hay trabajo entre sprints», ver `sprint-02.md`); el plan lo situaba del 15 al 21 dic.
- Objetivo del sprint: el proyecto está al día con el General Framework IA, la biblioteca sigue la estructura de paquetes acordada, la app es usable con letra grande y TalkBack, y el README explica cómo medir la estabilidad sin SDK de terceros.
- Capacidad: 4 h por semana + horas extra de Toms · Compromiso: 6 puntos (Toms, 2026-12-08: «agrega al sprint la revisión. Haré horas extras»)
- Velocidad de referencia: sprint 1 = 3, sprint 2 = 8, sprint 3 = 4 puntos (los sprints 2 y 3 se terminaron el día de inicio). Semanas de fiestas: si la capacidad baja, HU-4 pasa al sprint 5.
- Rama del sprint: `sprint/04`, creada desde `develop` (57b9402) el 2026-12-08.

## Historias y tareas comprometidas

Orden de trabajo: revisión del framework → paquete `navigation` → HU-7 → HU-4. La revisión va primero para que las demás se hagan con las plantillas y skills actualizadas; el cambio de paquete va antes de HU-7 porque las dos tocan `:feature:library:presentation`.

| Trabajo | Puntos | Rama | Estado |
| --- | --- | --- | --- |
| Tarea · Revisar y actualizar el General Framework IA | 2 | `chore-actualizar-framework-android` | HECHA: PR #17 fusionado en `sprint/04` el 2026-12-08 (revisión sin bloqueantes, QA 4/4 en `docs/framework/review-pr17.md`) |
| Tarea · Navegación de la biblioteca en el paquete `navigation` | 1 | `chore-paquete-navegacion-biblioteca` | HECHA: PR #18 fusionado en `sprint/04` el 2026-12-08 (revisión sin bloqueantes, QA 3/3) |
| HU-7 · Accesibilidad base | 2 | `HU-7-accesibilidad-base` | HECHA: PR #19 fusionado en `sprint/04` el 2026-12-08 (revisión sin bloqueantes, QA (a) 4/4) |
| HU-4 · Medir la estabilidad sin enviar datos a terceros | 1 | `HU-4-medir-estabilidad` | HECHA: PR #20 fusionado en `sprint/04` el 2026-12-08 (revisión sin bloqueantes, QA (a) 2/3; TC-2 pendiente hasta INI-6 por decisión de Toms) |
| **Total** | **6** | | |

- Flujo por historia (`AGENTS.md`, regla 1b): rama desde `sprint/04` → `spec.md` aprobado por Toms → slices → compilación local en verde (`./gradlew testDebugUnitTest lintDebug assembleDebug`, Toms) → PR contra `sprint/04` → Reviewer → QA (a) en `docs/pruebas/HU-n.md` → fusión aprobada por Toms. Las tareas técnicas siguen el mismo flujo sin `docs/pruebas/` propio (sus criterios de «hecho» están en la tarjeta de Trello).
- Revisión del framework: la carpeta está en el ordenador de Toms (`C:\Users\tomiv\Documents\Android\General Framework IA`) y se lee con el acceso a carpetas del ordenador enlazado. Primero una lista de diferencias; Toms aprueba qué se adopta. Cambios en Gradle o `build-logic` son zona YELLOW.
- HU-4: el segundo criterio (ver la tasa de crashes en Android vitals) solo se puede comprobar tras la primera subida a prueba interna (INI-6); en este sprint se cumplen los otros dos y ese caso queda PENDIENTE en `docs/pruebas/HU-4.md`.
- Reglas de la retro del sprint 3: nombres de pruebas GIVEN-WHEN-THEN; comentarios solo para el porqué no evidente.
- Apuntar las horas reales dedicadas para recalibrar la velocidad.

## Tablero (Trello «MisDocsSeguros»)

Las cuatro tarjetas encabezan «Listo (DOR)» en el orden de trabajo, con el comentario «Sprint 4». Con el PR abierto pasan a «En revisión (PR)»; al fusionar, a «Hecho».

## Estado

2026-12-08: planning hecha con Toms (6 puntos, incluida la revisión del framework), rama `sprint/04` creada. Empieza la revisión del General Framework IA.
2026-12-08: Toms aprueba las 8 propuestas («ok a todo»). Framework v1.2.1 aplicado; primera compilación con Kover al 61,96 % global, ajustado y en verde. PR #17 revisado sin bloqueantes, a la espera de la fusión en `sprint/04`.
2026-12-08: PR #17 fusionado en `sprint/04` (1224954). Empieza la tarea del paquete `navigation`: `spec.md` a la espera de la aprobación de Toms.
2026-12-08: spec aprobada; refactor hecho, compilación local en verde y arranque confirmado por Toms. PR #18 revisado sin bloqueantes, a la espera de la fusión.
2026-12-08: PR #18 fusionado en `sprint/04` (676652b). Empieza HU-7 en `HU-7-accesibilidad-base`: `spec.md` a la espera de la aprobación de Toms.
2026-12-08: spec de HU-7 aprobada; implementada con TDD (`AccessibilityPolicyTest` RED → GREEN en la nube). Falta la compilación local y la QA manual en el móvil.
2026-12-08: compilación local en verde; PR #19 revisado sin bloqueantes; QA (a) 4/4 en el emulador de Toms (letra máxima en vertical y horizontal, TalkBack). A la espera de la fusión.
2026-12-08: HU-7 fusionada (PR #19, d09dcc6). Empieza HU-4 en `HU-4-medir-estabilidad`: `spec.md` a la espera de la aprobación de Toms.
2026-12-08: spec de HU-4 aprobada; implementada con TDD (`ThirdPartySdkPolicyTest` RED → GREEN en la nube) y README «Estabilidad». Falta la compilación local.
2026-12-08: compilación local en verde; PR #20 revisado sin bloqueantes (mejoras aplicadas: más SDK vigilados, `build-logic` incluido, README más preciso). A la espera de la fusión.
2026-12-08: HU-4 fusionada (PR #20, 2b6d966). Alcance del sprint completo; PR `sprint/04 → develop` (#21) abierto para la CI del QA del sprint.

2026-12-08: QA del sprint aprobado (CI en verde en el PR #21) y retro hecha con Toms. PR #21 fusionado en `develop` (0ae8988) con la aprobación de Toms. Sprint cerrado.

## Cierre

- Review (2026-12-08): hechas según el DOD la revisión del framework (PR #17), el paquete `navigation` (PR #18), HU-7 (PR #19) y HU-4 (PR #20), todas con revisión sin bloqueantes, QA registrado y compilación local en verde de Toms. HU-4 cuenta como hecha con TC-2 (Android vitals) pendiente hasta INI-6, por decisión de Toms. No terminado: nada.
- Objetivo del sprint: cumplido (framework v1.2.1, biblioteca con la estructura de paquetes acordada, app usable con letra grande y TalkBack, README con la medición de estabilidad).
- Velocidad: 6 puntos, hechos el mismo día de inicio · Horas reales: sin apuntar.

## QA del sprint (momento b)

Regresión ligera sobre `sprint/04` (2b6d966), 2026-12-08:

| Comprobación | Resultado |
| --- | --- |
| Cada historia tiene su registro de QA (a) | PASA (HU-7 4/4 y HU-4 2/3 en `docs/pruebas/`; las tareas técnicas en `docs/framework/review-pr17.md` 4/4 y `docs/specs/chore-paquete-navegacion-biblioteca/review.md` 3/3) |
| CI «Test, Lint & Assemble Debug» en el PR #21 (`sprint/04 → develop`) | PASA (`success` en 2b6d966, 15:31 UTC). Es la primera CI con `koverVerify`: se cumplen el 80 % en `:core:domain` y el 70 % global en `:app` |
| Casos clave repetidos: HU-7 TC-4 (`AccessibilityPolicyTest`) y HU-4 TC-1 (`ThirdPartySdkPolicyTest`, sin SDK de terceros) | PASA (en la misma CI) |
| Regresión de sprints anteriores: `ThemeTokensPolicyTest`, `ManifestPolicyTest`, `TranslationsPolicyTest`, `HardcodedTextPolicyTest`, `ColorSchemesTest`, `KoinGraphVerificationTest`, y `ResultTest` de `:core:domain`, que antes no se ejecutaba | PASA (en la misma CI) |
| La app arranca en la biblioteca vacía tras mover el paquete `navigation` | PASA (confirmado por Toms en su móvil, 2026-12-08) |

Defectos: ninguno (sin DEF-n). Pendiente conocido: HU-4 TC-2 (Android vitals) hasta INI-6. Resultado: APROBADO el 2026-12-08.

## Retrospectiva

2026-12-08 con Toms.

- Bien: en general el sprint salió bastante bien; los 6 puntos, incluida la revisión del framework, se terminaron el día de inicio.
- Mejorar: las historias se hicieron una detrás de otra aunque algunas no tocaban los mismos archivos (por ejemplo, HU-4 no depende de HU-7).
- Acciones:
  1. En la planning, marcar qué historias son independientes (no tocan los mismos archivos o módulos) y pueden ir en paralelo: un hilo por historia, cada una con su rama desde `sprint/NN`. Las que dependen de otra siguen en secuencia. Regla añadida en `ORCHESTRATOR.md` y en `docs/prompts/scrum-master.md` y la plantilla «Sprint» (hecho en el cierre).

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD (2026-12-08)
- [x] QA de cada historia registrado: `docs/pruebas/HU-7.md` y `HU-4.md` (y el de las tareas en sus `review.md`)
- [x] QA del sprint sobre sprint/04 (regresión ligera con CI en verde)
- [x] PR sprint/04 → develop aprobado y fusionado
- [x] Retrospectiva registrada
- [x] Trello y PROJECT_STATE.md al día

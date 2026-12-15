# Sprint 2: MisDocsSeguros

- Estado: CERRADO el 2026-12-07 (empezó ese mismo día, adelantado desde el 14 dic). PR `sprint/02 → develop` (#11) fusionado, QA del sprint y retrospectiva hechos. El siguiente trabajo empieza por la planning del sprint 3.
- Fechas: lunes 2026-12-07 a domingo 2026-12-13
- Duración: 1 semana
- Capacidad: 4 h por semana
- Velocidad planificada: 4 puntos por sprint (supuesto 1 punto ≈ 1 h; velocidad real del sprint 1: 3 puntos)

## Objetivo del sprint

El proyecto tiene CI obligatoria, cumple las decisiones de seguridad y privacidad del sprint 0, usa un único JDK para Gradle en todas partes y respeta el modo claro y oscuro del móvil.

## Historias comprometidas

Orden de trabajo: HU-8 → HU-9 → HU-5.

| Historia | Puntos | Estado |
| --- | --- | --- |
| HU-3 · Integración continua | 3 | HECHA: PR #5 fusionado en develop el 2026-12-07 |
| HU-8 · Aplicar los ajustes de arquitectura al proyecto | 2 | HECHA: PR #6 fusionado en develop el 2026-12-07 |
| HU-9 · JDK del daemon de Gradle definido en el proyecto | 1 | HECHA: PR #10 fusionado en `sprint/02` el 2026-12-07 |
| HU-5 · Tema visual claro y oscuro | 2 | HECHA: PR #9 fusionado en `sprint/02` el 2026-12-07 |
| **Total** | **8** (8 hechos) | |

- HU-3 se hizo entre el cierre del sprint 1 y el inicio de este sprint. Desde hoy rige la regla de abajo: se contabiliza en el sprint 2 y no se repite.
- **Capacidad:** al planificar quedaban 5 puntos pendientes frente a una velocidad de 4; con HU-8 fusionada el mismo día quedan 3. Se mantiene el alcance por decisión de Toms. Si no entra todo, HU-5 (la última) vuelve al backlog y se replanifica en la planning del sprint 3; no se termina entre sprints.
- HU-9 toca archivos raíz de Gradle (zona YELLOW): requiere aprobación antes de implementar.
- Apuntar las horas reales dedicadas (acción de la retro del sprint 1) para recalibrar la velocidad.

## Regla: no hay trabajo entre sprints

Decisión de Toms, 2026-12-07:

- Toda tarea pertenece a un sprint. No se trabaja fuera de un sprint.
- Al cerrar un sprint (review y retrospectiva), si se vuelve a trabajar en el proyecto, primero se inicia el siguiente sprint (planning con su archivo `sprint-NN.md`, su alcance y fechas) y después se trabaja.
- Si un sprint se cierra antes de su fecha prevista, el siguiente puede empezar en cuanto se retome el trabajo; las fechas del plan se desplazan.
- Lo que aparezca a mitad de sprint (por ejemplo, una historia nueva como HU-9) entra en el sprint en curso solo si Toms lo decide; si no, va al backlog para la siguiente planning.

## Ramas del sprint

Decisión de Toms, 2026-12-07, para acelerar las fusiones:

- Cada sprint tiene su rama `sprint/NN`, creada desde `develop` al iniciar el sprint. La de este sprint es `sprint/02`.
- Cada historia del sprint sale de `sprint/NN` (por ejemplo `chore/hu-9-daemon-jvm`) y, al terminarla, abre su PR contra `sprint/NN`.
- Al cerrar el sprint (después de la review) se abre un único PR `sprint/NN → develop` con todo el sprint.
- `sprint/NN` se mantiene al día fusionando `develop` en ella (sin rebase).
- La CI («Test, Lint & Assemble Debug») no corre en las PR de historias hacia `sprint/NN`: solo en el PR final `sprint/NN → develop` (decisión de Toms, 2026-12-07). La compilación local antes de cada PR de historia y los momentos fijos de QA están en `AGENTS.md` (regla 1b) y `docs/dod.md`.
- En el sprint 2, HU-3 y HU-8 ya se fusionaron directamente en `develop` antes de esta regla; HU-9 y HU-5 siguen el flujo nuevo.

## Plan de los siguientes sprints (orientativo)

| Sprint | Fechas | Historias | Puntos |
| --- | --- | --- | --- |
| Sprint 3 | 14–20 dic | HU-6 Español e inglés, HU-2 Pantalla de inicio | 4 |
| Sprint 4 | 21–27 dic | HU-7 Accesibilidad base, HU-4 Medir la estabilidad | 3 |

Con el sprint 2 adelantado, la base técnica (19 puntos) termina en el sprint 4. Los sprints 3 y 4 coinciden con las fiestas: si la capacidad baja, se mueven historias sin cambiar el orden. Si HU-5 no entra en este sprint, encabeza el sprint 3.

## Ceremonias (adaptadas a 1 semana y 4 h)

- Planning: este documento, al inicio del sprint (5 minutos para confirmarlo).
- Daily: no aplica con una sola persona; el Scrum Master resume el tablero cuando trabajes.
- Refinamiento: preparar las historias del sprint siguiente si hace falta.
- Review y retrospectiva: el último día, 10 minutos en total.

## Tablero (Trello «MisDocsSeguros»)

El tablero no tiene listas de sprint: las historias del sprint encabezan «Listo (DOR)» en el orden de trabajo y cada tarjeta lleva un comentario con el sprint. Estado al cierre: HU-3, HU-8, HU-5 y HU-9 en «Hecho».

## Review (2026-12-07)

| Historia | Puntos | Resultado |
| --- | --- | --- |
| HU-3 · Integración continua | 3 | HECHA: PR #5 en develop |
| HU-8 · Ajustes de arquitectura | 2 | HECHA: PR #6 en develop |
| HU-5 · Tema claro y oscuro | 2 | HECHA: PR #9 en `sprint/02`, verificada en local y a mano por Toms |
| HU-9 · JDK del daemon de Gradle | 1 | HECHA: PR #10 en `sprint/02`, compilación local verificada por Toms |

- Objetivo del sprint: cumplido.
- QA (2026-12-07): HU-3, HU-8 y HU-5 APROBADAS; HU-9 APROBADA (TC-2 y TC-3 confirmados por Toms el 2026-12-07; la descarga del JDK 21 de TC-4 es opcional y no se ejecutó). Sin defectos medios ni altos. Detalle en `docs/pruebas/HU-3.md`, `HU-8.md`, `HU-5.md` y `HU-9.md`.
- Velocidad real: 8 puntos (5 de ellos el mismo día de inicio). Es muy superior a los 4 planificados: revisar en la retrospectiva si 1 punto ≈ 1 h sigue valiendo y si se apuntaron las horas reales.
- Integración: HU-5 y HU-9 llegan a develop con el PR `sprint/02 → develop`, el primero con el flujo de ramas por sprint; la CI corre en ese PR.

## QA del sprint (momento b)

Regresión ligera sobre `sprint/02` (247419a), 2026-12-07:

| Comprobación | Resultado |
| --- | --- |
| Cada historia tiene su `docs/pruebas/HU-n.md` | PASA (HU-3, HU-8, HU-5 y HU-9) |
| CI «Test, Lint & Assemble Debug» en el PR #11 (`sprint/02 → develop`) | PASA (`success` en 247419a, 14:22 UTC) |
| Casos clave repetidos: HU-3 TC-1/TC-2, HU-8 TC-1/TC-3, HU-5 TC-2, HU-9 TC-1/TC-5 | PASA (mismos resultados que en el QA por historia) |
| Pruebas manuales de HU-9 (TC-2 Gradle JDK = *Daemon JVM criteria*, TC-3 un solo daemon con `./gradlew --status`) | PASA (Toms, 2026-12-07: Daemon JVM criteria sin aviso; un solo daemon activo tras `assembleDebug`) |

Defectos: ninguno (sin DEF-n). Resultado: APROBADO el 2026-12-07.

Desviación: el PR #11 se fusionó en develop el 2026-12-07 (14:24 UTC, 9128892) antes de confirmar HU-9 TC-2 y TC-3, es decir, sin el QA (b) completo. Queda anotado para la retrospectiva; el QA (b) se cierra cuando Toms confirme esos dos casos.

## Checklist de cierre

- [x] Review hecha (2026-12-07)
- [x] QA de cada historia registrado: `docs/pruebas/HU-3.md`, `HU-8.md`, `HU-5.md` y `HU-9.md` (HU-9 TC-2 y TC-3 confirmados por Toms)
- [x] QA del sprint sobre `sprint/02` (regresión ligera con CI en verde): aprobado el 2026-12-07
- [x] PR `sprint/02 → develop` aprobado y fusionado (PR #11, 2026-12-07, antes de completar el QA del sprint)
- [x] Retrospectiva registrada (2026-12-07)
- [x] Trello y `PROJECT_STATE.md` al día (2026-12-07)

## Retrospectiva

2026-12-07 con Toms: «todo ok», sin acciones nuevas. Queda anotada la desviación del QA del sprint (PR #11 fusionado antes de confirmar HU-9 TC-2 y TC-3); desde ahora aplican las puertas de QA (a) y (b) de `AGENTS.md` (regla 1b). Sprint 2 CERRADO.

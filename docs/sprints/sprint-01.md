# Sprint 1: MisDocsSeguros

- Estado: CERRADO el 2026-12-05 (antes de la fecha prevista)
- Duración: 1 semana (decisión de Toms, 2026-12-05)
- Fechas propuestas: lunes 2026-12-07 a domingo 2026-12-13
- Capacidad: 4 h por semana
- Supuesto de velocidad (sin histórico): 1 punto ≈ 1 h de tu dedicación (revisar y aprobar el spec, revisar el pull request y probar). Se recalibra en cada retrospectiva.
- Velocidad planificada: 4 puntos por sprint

## Objetivo del sprint

El proyecto MisDocsSeguros existe y compila con el General Framework IA.

## Historias comprometidas

| Historia | Puntos |
| --- | --- |
| HU-1 · Crear el proyecto con el General Framework IA | 3 |
| **Total** | **3** (1 h de margen para calibrar la velocidad del primer sprint) |

Antes de empezar HU-1, el Desarrollador pregunta si se crea el repositorio remoto en tu GitHub.

## Plan de los siguientes sprints (orientativo)

| Sprint | Fechas | Historias | Puntos |
| --- | --- | --- | --- |
| Sprint 2 | 14–20 dic | HU-3 Integración continua | 3 |
| Sprint 3 | 21–27 dic | HU-8 Ajustes de arquitectura, HU-9 JDK del daemon de Gradle, HU-5 Tema claro y oscuro | 5 |
| Sprint 4 | 28 dic–3 ene | HU-6 Español e inglés, HU-2 Pantalla de inicio | 4 |
| Sprint 5 | 4–10 ene | HU-7 Accesibilidad base, HU-4 Medir la estabilidad | 3 |

La base técnica (19 puntos) ocupa unas 5 semanas. HU-9 se añadió al sprint de HU-8 el 2026-12-07 (decisión de Toms): el sprint queda en 5 puntos, 1 por encima de la velocidad planificada; si no entra, HU-5 pasa al sprint siguiente. Los sprints 3 y 4 coinciden con las fiestas: si la capacidad baja, se mueven historias sin cambiar el orden.

## Ceremonias (adaptadas a 1 semana y 4 h)

- Planning: este documento, al inicio del sprint (5 minutos para confirmarlo).
- Daily: no aplica con una sola persona; el Scrum Master resume el tablero cuando trabajes.
- Refinamiento: preparar las historias del sprint siguiente si hace falta.
- Review y retrospectiva: el último día, 10 minutos en total.

## Review (2026-12-05)

| Historia | Puntos | Resultado |
| --- | --- | --- |
| HU-1 · Crear el proyecto con el General Framework IA | 3 | HECHO: PR #1 fusionado en develop, QA 6/6 (docs/pruebas/HU-1.md) |

- Objetivo del sprint: cumplido. El proyecto existe, compila, pasa 19 pruebas y se abre, ejecuta y depura en Android Studio.
- Velocidad real: 3 puntos. Las horas reales no se han medido: en el sprint 2 se apunta el tiempo dedicado para recalibrar la equivalencia de 1 punto ≈ 1 h.
- Deuda abierta: allowBackup hasta HU-8 (no publicar antes), escritura atómica en FileStorage (INI-2/INI-3), foojay-resolver (HU-3), destello en modo oscuro (HU-5), icono (INI-6).

## Retrospectiva (2026-12-05)

**Qué fue bien**
- El recorrido completo funcionó: visión → roadmap → diseño → arquitectura → Trello → desarrollo → revisión → QA → fusión, con trazabilidad de HU-1 a sus pruebas.
- Las puertas detectaron cosas a tiempo: el nombre de la app, una historia demasiado grande para el sprint (HU-1 dividida en HU-1 y HU-8) y el paquete Android.
- Claude Code con el General Framework IA entregó código limpio, con pruebas y auditoría propia.

**Qué mejorar**
- Mucho tiempo en documentación antes de la primera línea de código para un proyecto de 1 persona y 4 h por semana.
- No estaba claro qué se hace en el chat y qué en Claude Code: se perdió tiempo con Git y la instalación.
- Varias reglas nuevas salieron sobre la marcha (paquete, ramas, Android Studio, duración del sprint): bien recogidas, pero conviene tenerlas desde el inicio.

**Acciones**
1. Usar la guía ligera para proyectos personales (creada el 2026-12-05) y la completa solo para proyectos grandes.
2. Hacer todo el desarrollo, Git y compilación en Claude Code; el chat queda para producto, planificación, Trello y revisión de PR.
3. Apuntar las horas reales del sprint 2 para recalibrar la velocidad.

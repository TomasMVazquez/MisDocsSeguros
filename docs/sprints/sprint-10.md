# Sprint 10 · PROPUESTO (2026-12-11)

- Estado: PROPUESTO. Pendiente: «todo ok» de la planning, de los mockups de HU-28 y de la revisión del framework. Rama `sprint/10` creada desde `develop` (8c0090a) localmente; no subida hasta la aprobación.
- Objetivo: cerrar INI-2 (cifrado de la base de datos y bienvenida con el desbloqueo).
- Capacidad: 4 h por semana · Compromiso propuesto: 5 puntos más la tarea del framework (HU-27 3, HU-28 2).
- Velocidad de referencia: sprints 1 a 9 = 3, 8, 4, 6, 9, 7, 9, 6 y 7 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (General Framework IA, desde v1.3.6). Necesita el PC de Toms conectado | Tarea | `chore-revisar-framework-4` | Primero, sola | Pendiente |
| 2 | HU-28 · Bienvenida y activar el desbloqueo, con Ajustes para activarlo más tarde | 2 | `HU-28-bienvenida` | En paralelo con HU-27 | Pendiente (mockup aprobado) |
| 2 | HU-27 · Cifrar la base de datos con SQLCipher | 3 | `HU-27-sqlcipher` | En paralelo con HU-28 | Pendiente (YELLOW, build local de Toms) |
| | **Total** | **5** | | | |

## Zona YELLOW prevista

- HU-27: dependencia nueva de SQLCipher (`net.zetetic:sqlcipher-android`, la librería oficial de Zetetic en Maven Central) y, si hace falta, migración de Room. Cada cambio pide aprobación antes del push.
- HU-27: versión de la librería verificada en Maven Central el 2026-12-11: `net.zetetic:sqlcipher-android` 4.21.0 (la más reciente publicada).
- HU-28: sin cambios de manifiesto ni de Gradle previstos.

## Preguntas abiertas para Toms

- Respondidas por Toms (2026-12-11): mockup de HU-28 aprobado; `net.zetetic:sqlcipher-android` aprobada (YELLOW); el desbloqueo se puede activar más tarde desde Ajustes.
- Confirmada por Toms: la entrada a Ajustes va en el ⋮ de la biblioteca, junto a «Categorías». Mockup nuevo de Ajustes pendiente de aprobación: `docs/design/mockups/HU-28-ajustes.html`.
- Revisión del framework: la última versión publicada es v1.3.6 (`FRAMEWORK_STATE.md`, commit 7886045 en develop del framework), la misma que ya adoptamos. Nada que adoptar.

## Pruebas

- Cloud: lo que sea JVM puro (migración de la clave, lógica de la bienvenida en ViewModels).
- Local (Toms, obligatorio antes del merge de HU-27): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y migración de una base de datos con 10 documentos y 3 categorías.
- Prueba manual conjunta de INI-2 al final del sprint.

## Estado

2026-12-11: sprint 9 cerrado (PR 54 → develop, `8c0090a`). Planning del sprint 10 propuesta.

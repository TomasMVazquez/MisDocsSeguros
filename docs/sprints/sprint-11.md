# Sprint 11 · 2026-12-13

- Estado: PLANIFICACIÓN. Specs y mockup pendientes de aprobación de Toms.
- Objetivo: poder guardar un documento con una foto hecha desde la app (INI-4, EP-9) y dejar todos los textos en un solo sitio (`core:ui`).
- Capacidad: 4 h por semana · Compromiso propuesto: 3 puntos (HU-23, con el permiso de cámara) más el chore de textos (sin puntos) y la tarea del framework.
- Velocidad de referencia: sprints 1 a 10 = 3, 8, 4, 6, 9, 7, 9, 6, 7 y 5 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.6) | Tarea | `chore-revisar-framework-5` | Primero, sola | Hecha: sigue en v1.3.6 (2026-12-10), nada que adoptar |
| 2 | HU-23 · Hacer foto a un documento y guardarla (con permiso de cámara) | 3 | `HU-23-foto-documento` | En paralelo con el chore | Spec aprobada, en curso |
| 2 | Chore · Todos los textos en `core:ui` | — | `chore-textos-core-ui` | En paralelo con HU-23 | Spec en borrador |

## Zona YELLOW prevista
- HU-23: manifiesto (permiso `CAMERA`, `FileProvider`, `uses-feature` de cámara opcional). Compilación local de Toms antes de fusionar.
- Chore: sin Gradle ni manifiesto; compilación local obligatoria antes de fusionar (56 archivos cambian de `R`).

## Decisiones de Toms (2026-12-13)
- «Hacer foto» va en la hoja «Añadir» junto a Galería y Archivos; se oculta sin cámara.
- Nombre sugerido tras la foto: «Foto <fecha>» (a confirmar en la spec).
- Los 133 textos pasan a `core:ui`, también los de la biblioteca.

## Pruebas
- Cloud: JVM puro (casos de uso, ViewModels, Konsist, políticas).
- Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y prueba manual conjunta al final.

- Toms (2026-12-13): el permiso de cámara se pide siempre y va dentro de HU-23, sin historia previa (sube a 3 puntos).

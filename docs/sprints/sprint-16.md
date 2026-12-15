# Sprint 16 · 2026-12-15

- Estado: EN PLANIFICACIÓN. Borrador de INI-6 pendiente de las respuestas de Toms.
- Objetivo: dejar la app lista para subir a la Play Console (INI-6) y cerrar el MVP.
- Capacidad: 4 h por semana · Compromiso propuesto: 10 puntos como máximo (HU-37 2, HU-38 3, HU-39 2, HU-40 3); se afina con las respuestas.
- Velocidad de referencia: sprints 1 a 15 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3, 6, 8, 8 y 13 puntos.
- **Punto de control tras este sprint** (Toms, 2026-12-15): reunión con negocio y POs para validar las pruebas del MVP y decidir qué arreglar o cambiar antes de la fase 2. La prueba cerrada de Google (14 días) puede correr a la vez.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.7) | Tarea | `chore-revisar-framework-10` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.7) |
| 2 | HU-37 · Icono de la app | 2 | `HU-37-icono-app` | En paralelo | Borrador |
| 2 | HU-38 · Compilación de lanzamiento firmada | 3 | `HU-38-build-lanzamiento` | En paralelo | Borrador |
| 2 | HU-39 · Política de privacidad y seguridad de los datos | 2 | `HU-39-politica-privacidad` | En paralelo | Borrador |
| 3 | HU-40 · Ficha de la tienda (es y en) | 3 | `HU-40-ficha-tienda` | Tras HU-37 y HU-38 | Borrador |
| | **Total** | **10** | | | |

Fuera del sprint: HU-41, prueba cerrada y lanzamiento (tarea de Toms en la Play Console, 2 semanas de calendario).

## Alcance extra durante el sprint
(Se anota aquí en el momento, con puntos o «sin puntos» y el motivo.)

## Zona YELLOW prevista
- HU-38: Gradle (buildType `release`, firma, R8) y posiblemente el manifiesto.
- HU-37: recursos del manifiesto (`android:icon`).
- Compilación local de Toms antes de fusionar cada historia; HU-38 se prueba como AAB en un móvil.

## Retro del sprint 15 (acciones vigentes)
- Toda spec que lance una app externa lleva dos criterios fijos: bloqueo total mientras se prepara y a dónde vuelve el usuario. Aquí aplica a HU-39 (abrir la política en el navegador).

## Pruebas
- Cloud: JVM puro. Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`, AAB de lanzamiento en un móvil y prueba manual conjunta al final.

# Sprint 11 · 2026-12-13

- Estado: CERRADO el 2026-12-13 en `sprint/11` (050712e): HU-23 y el chore de textos fusionados, prueba manual conjunta todo PASA (Toms, 2026-12-13). Pendiente: PR `sprint/11` → `develop` (ok de Toms).
- Objetivo: poder guardar un documento con una foto hecha desde la app (INI-4, EP-9) y dejar todos los textos en un solo sitio (`core:ui`).
- Capacidad: 4 h por semana · Compromiso propuesto: 3 puntos (HU-23, con el permiso de cámara) más el chore de textos (sin puntos) y la tarea del framework.
- Velocidad de referencia: sprints 1 a 10 = 3, 8, 4, 6, 9, 7, 9, 6, 7 y 5 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.6) | Tarea | `chore-revisar-framework-5` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.6) |
| 2 | HU-23 · Hacer foto a un documento y guardarla (con permiso de cámara) | 3 | `HU-23-foto-documento` | En paralelo con el chore | Spec aprobada, en curso |
| 2 | Chore · Todos los textos en `core:ui` | — | `chore-textos-core-ui` | En paralelo con HU-23 | Hecho (PR 65) |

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

## Cierre (2026-12-13)

- Entregado: HU-23 · hacer una foto con permiso de cámara (PR 65, 3 puntos) y chore · todos los textos en `core:ui` (PR 64, sin puntos). Total 3 puntos (revisión del framework sin cambios que adoptar).
- Prueba manual conjunta en `050712e` (chore 5 casos, HU-23 12 casos, incluido AC7): todos PASA (Toms, 2026-12-13). Registro: `docs/pruebas/HU-23.md`. Sin defectos.
- Manifiesto: permiso `CAMERA`, `FileProvider` y `uses-feature` de cámara opcional (aprobados por Toms). Room sin cambios (versión 3). Sin dependencias nuevas.
- Decisiones de Toms: el permiso se pide siempre y va dentro de HU-23; los 133 textos viven en `core:ui`; nombre sugerido «Foto <fecha>».
- Nueva historia de backlog (Toms, 2026-12-13): HU-29 · recortar la foto antes de guardarla (INI-4, EP-9), con preguntas abiertas en `docs/historias/INI-4.md`.
- QA (b) del sprint: CI del PR a `develop` (pendiente de abrir).
- Velocidad: 3 puntos. Sprints 1 a 11 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5 y 3.

### Retro

Acordada por Toms el 2026-12-13 («Retro OK»).

Bien:
- Las dos historias fueron en paralelo sin choques, y la prueba manual conjunta salió a la primera, sin defectos.
- El permiso de cámara quedó dentro de HU-23, sin historia aparte.

A mejorar:
- La spec de HU-23 tuvo que rehacerse al decidir que el permiso se pide siempre.
- El chore no tenía puntos, lo que dificulta medir la velocidad.

Acciones acordadas:
1. En la planning, la spec de una historia con cámara, ubicación u otro permiso incluye desde la primera versión el flujo del permiso (pedir, denegado, denegado para siempre).
2. Estimar con puntos también los chores que tocan muchos archivos.

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD
- [x] QA de cada historia registrado (`docs/pruebas/HU-23.md`; el chore se cubre en la prueba conjunta)
- [ ] QA del sprint sobre `sprint/11` (regresión ligera con CI en verde): pendiente del PR a `develop`
- [ ] PR `sprint/11` → `develop` aprobado y fusionado
- [x] Retrospectiva registrada (acordada por Toms, 2026-12-13)
- [ ] Trello y PROJECT_STATE.md al día: PROJECT_STATE hecho; Trello (HU-23, chore, HU-29 en Backlog) lo muevo yo desde el coordinador

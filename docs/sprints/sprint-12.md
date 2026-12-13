# Sprint 12 · 2026-12-13

- Estado: CERRADO el 2026-12-13 en `sprint/12` (6fb7f83): HU-29 y el chore de iconos fusionados, prueba manual conjunta todo PASA (Toms, 2026-12-13). Pendiente: PR `sprint/12` → `develop` (ok de Toms).
- Objetivo: poder recortar la foto de un documento antes de guardarla (INI-4, EP-9) y adoptar el framework v1.3.7 (textos e iconos en `core:ui`).
- Capacidad: 4 h por semana · Compromiso propuesto: 6 puntos (HU-29 5, chore de iconos 1) más la tarea del framework.
- Velocidad de referencia: sprints 1 a 11 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5 y 3 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android: v1.3.7 adoptada (`docs/framework/revision-v1.3.7.md`) | Tarea | `chore-revisar-framework-6` | Primero, sola | Hecha (v1.3.7 adoptada) |
| 2 | HU-29 · Recortar la foto antes de guardarla | 5 | `HU-29-recortar-foto` | En paralelo con el chore | Hecho (PR 68) |
| 2 | Chore · Iconos y textos en `core:ui` según v1.3.7 | 1 | `chore-iconos-core-ui` | En paralelo con HU-29 | Hecho (PR 67) |
| | **Total** | **6** | | | |

## Zona YELLOW prevista
- HU-29: ninguna (sin dependencias, manifiesto, Gradle ni Room). Compilación local de Toms antes de fusionar (gestos y recorte de píxeles).
- Chore: sin Gradle ni manifiesto; compilación local obligatoria antes de fusionar.

## Decisiones de Toms (2026-12-13)
- Recorte solo para fotos de la cámara, marco libre, sin girar, pantalla propia (sin librería). El escaneo a PDF va al sprint 13.
- Framework v1.3.7: adoptar y migrar los iconos (1 punto).
- Pendiente de confirmar: JPEG calidad 95 y que la foto original no se guarda.

## Pruebas
- Cloud: JVM puro (`CropMath`, casos de uso, ViewModels, Konsist, políticas).
- Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y prueba manual conjunta al final.

## Cierre (2026-12-13)

- Entregado: framework v1.3.7 adoptada, chore · iconos y textos en `core:ui` (PR 67, 1 punto) y HU-29 · recortar la foto antes de guardarla (PR 68, 5 puntos). Total 6 puntos.
- Prueba manual conjunta en `6fb7f83` (chore 2 casos, HU-29 12 casos): todos PASA (Toms, 2026-12-13). Registro: `docs/pruebas/HU-29.md`. Sin defectos.
- Sin YELLOW: sin dependencias, manifiesto, Gradle ni Room (versión 3).
- Decisiones de Toms: recorte solo con cámara, marco libre, sin girar, pantalla propia; JPEG calidad 95; la foto original no se guarda; el escaneo a PDF va al sprint 13.
- QA (b) del sprint: CI del PR a `develop` (pendiente de abrir).
- Velocidad: 6 puntos. Sprints 1 a 12 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3 y 6.

### Retro

Acordada por Toms el 2026-12-13 («Retro OK»).

Bien:
- La acción de la retro del sprint 11 se aplicó: HU-29 reutilizó el permiso y el flujo de cámara sin rehacer la spec.
- Dos historias en paralelo otra vez sin choques, y la prueba manual salió a la primera sin defectos.
- El Reviewer en contexto limpio encontró un problema de API 26 (`BitmapRegionDecoder`) y de redondeo en `isFull` antes del merge.

A mejorar:
- Muchas cosas dependen de la compilación local de Toms (gestos, píxeles, EXIF); un fallo se vería solo en su móvil.
- El escaneo (EP-9 y EP-10) sigue sin historias escritas: hay que refinarlo antes de planificar el sprint 13.

Acciones acordadas:
1. Refinar las historias del escaneo a PDF (detección de bordes, varias páginas, librería sin red como YELLOW) antes de la planning del sprint 13.
2. Mantener la revisión a mano de APIs de plataforma por nivel de API (minSdk 26) en cada diff.

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD
- [x] QA de cada historia registrado (`docs/pruebas/HU-29.md`; el chore se cubre en la prueba conjunta)
- [ ] QA del sprint sobre `sprint/12` (regresión ligera con CI en verde): pendiente del PR a `develop`
- [ ] PR `sprint/12` → `develop` aprobado y fusionado
- [x] Retrospectiva registrada (acordada por Toms, 2026-12-13)
- [ ] Trello y PROJECT_STATE.md al día: PROJECT_STATE hecho; Trello lo muevo yo desde el coordinador

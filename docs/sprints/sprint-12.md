# Sprint 12 · 2026-12-13

- Estado: PLANIFICACIÓN. Specs y mockup pendientes de aprobación de Toms.
- Objetivo: poder recortar la foto de un documento antes de guardarla (INI-4, EP-9) y adoptar el framework v1.3.7 (textos e iconos en `core:ui`).
- Capacidad: 4 h por semana · Compromiso propuesto: 6 puntos (HU-29 5, chore de iconos 1) más la tarea del framework.
- Velocidad de referencia: sprints 1 a 11 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5 y 3 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android: v1.3.7 adoptada (`docs/framework/revision-v1.3.7.md`) | Tarea | `chore-revisar-framework-6` | Primero, sola | Hecha (reglas en AGENTS.md, DoD y PROJECT_STATE) |
| 2 | HU-29 · Recortar la foto antes de guardarla | 5 | `HU-29-recortar-foto` | En paralelo con el chore | Spec en borrador |
| 2 | Chore · Iconos y textos en `core:ui` según v1.3.7 | 1 | `chore-iconos-core-ui` | En paralelo con HU-29 | Spec en borrador |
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

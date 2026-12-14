# Sprint 14 · 2026-12-14

- Estado: EN CIERRE. HU-31 (PR #73) y HU-33 (PR #74) fusionadas en `sprint/14` (33280e5); prueba manual conjunta todo PASA (Toms, 2026-12-14). HU-34 (marca de agua) para el sprint 15, sin librería (rasterizar con `PdfRenderer`).
- Objetivo: escanear varias páginas en un solo PDF (INI-4) y dejar refinada INI-5 (compartir con marca de agua).
- Capacidad: 4 h por semana · Compromiso propuesto: 8 puntos (HU-31 3, HU-33 5).
- Velocidad de referencia: sprints 1 a 13 = 3, 8, 4, 6, 9, 7, 9, 6, 7, 5, 3, 6 y 8 puntos.

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android (v1.3.7) | Tarea | `chore-revisar-framework-8` | Primero, sola | Hecha (sin cambios que adoptar: v1.3.7) |
| 2 | HU-31 · Escanear varias páginas en un mismo PDF (incluye medir el PDF de 10 páginas) | 3 | `HU-31-varias-paginas` | En paralelo con HU-33 | Hecha (PR #73) |
| 2 | HU-33 · Compartir documentos tal cual, con modo selección (INI-5) | 5 | `HU-33-compartir-documentos` | En paralelo con HU-31 | Hecha (PR #74) |
| | **Total** | **8** | | | |

## Alcance extra durante el sprint
(Se anota aquí en el momento, con puntos o «sin puntos» y el motivo: acción de la retro del sprint 13.)

## Zona YELLOW prevista
- HU-31: ninguna. HU-33: ampliar `app/src/main/res/xml/camera_paths.xml` con `cache/share/` (recurso XML del `FileProvider`, sin permisos ni componentes nuevos); pide aprobación explícita de Toms en su spec.
- HU-34 (sprint 15): ninguna dependencia nueva (se descartó PdfBox-Android).
- Compilación local de Toms antes de fusionar cada historia.

## Decisiones de Toms
- Marca de agua en PDF: rasterizar con `PdfRenderer`, sin librería (2026-12-14). Se pierde el texto seleccionable en los PDF importados con marca; la marca se coloca arrastrándola sobre la previsualización.
- Escáner propio; varias páginas solo añadiendo (reordenar y borrar, fase 2).
- HU-31 pasa siempre por «Páginas» y pide confirmación al descartar; HU-33 comparte varios desde el ⋮ con modo selección y la copia en claro se borra al volver (2026-12-14).

## Pruebas
- Cloud: JVM puro. Local (Toms): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y prueba manual conjunta al final.

## Cierre

- Entregado: 8 puntos (HU-31 3 y HU-33 5) más la revisión del framework (sin cambios, v1.3.7). Sin extras a mitad de sprint.
- Prueba manual conjunta sobre `sprint/14` 33280e5: todo PASA. Toms no informó del tamaño del PDF de 10 páginas (HU-31 AC12): queda **sin medir**; se trata como menor de 8 MB, sin DEF.

### Retro (propuesta, pendiente de «Retro OK»)

Bien:
- HU-31 y HU-33 en paralelo se integraron sin choques; el Reviewer corrigió HU-33 antes de fusionar (nombres por bytes, barrido tras confirmar el lanzamiento, cancelar al preparar).
- Las decisiones de diseño (rasterizar sin librería, modo selección) se cerraron antes de escribir código.

A mejorar:
- El tamaño del PDF de 10 páginas sigue sin medirse por segundo sprint: una acción sin responsable ni número se pierde.

Acciones propuestas:
1. Una medición que pide un número a Toms se pide en la lista manual con casilla propia y se reclama al recibir «todo ok» si falta.
2. Medir el PDF de 10 páginas en el sprint 15 junto con HU-34 (la marca rasteriza páginas y pesa más), y fijar resolución máxima si pasa de 8 MB.

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD
- [x] QA de cada historia registrado (`docs/pruebas/HU-31.md` y `HU-33.md`)
- [ ] QA del sprint sobre `sprint/14` (regresión ligera con CI en verde): pendiente del PR a `develop`
- [ ] PR `sprint/14` → `develop` aprobado y fusionado
- [ ] Retrospectiva registrada (propuesta; falta «Retro OK»)
- [ ] Trello y PROJECT_STATE.md al día: PROJECT_STATE hecho; Trello lo muevo yo desde el coordinador

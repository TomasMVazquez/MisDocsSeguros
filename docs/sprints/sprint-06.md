# Sprint 06 · 2026-12-09 → 2026-12-15

- Estado: EN CURSO desde el 2026-12-09 (planning y mockups confirmados por Toms: «aprobado todo»). Empieza el día siguiente al cierre del sprint 5.
- Objetivo del sprint: el proyecto sigue la versión nueva del framework, y el usuario puede abrir sus PDF, filtrar la biblioteca por categoría y eliminar un documento.
- Capacidad: 4 h por semana (más horas extra si Toms las suma) · Compromiso propuesto: 7 puntos más la tarea del framework (HU-19 3, HU-12 2, HU-15 2)
- Velocidad de referencia: sprints 1 a 5 = 3, 8, 4, 6 y 9 puntos (media 6). Si la revisión del framework trae mucho que adoptar, HU-15 pasa al sprint 7.
- Rama del sprint: `sprint/06`, creada desde `develop` (e9178a1).

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android actualizado (General Framework IA) y adoptar lo que Toms apruebe | Tarea | `chore-revisar-framework-actualizado` | Primero, sola (pedido por Toms): puede cambiar reglas que usan las historias | En revisión (propuesta `docs/framework/revision-v1.3.4.md` aprobada) |
| 2 | HU-19 · Ver un PDF con sus páginas | 3 | `HU-19-visor-de-pdf` | En paralelo con HU-12 y HU-15 | Pendiente |
| 2 | HU-12 · Filtrar la biblioteca por categoría | 2 | `HU-12-filtrar-por-categoria` | En paralelo con HU-19 y HU-15 | Revisada y con QA (a) automático; PR a `sprint/06` |
| 2 | HU-15 · Eliminar un documento | 2 | `HU-15-eliminar-documento` | En paralelo con HU-19 y HU-12 | Pendiente |
| | **Total** | **7** | | | |

- En secuencia: primero la tarea del framework; después las tres historias.
- En paralelo: HU-19 ∥ HU-12 ∥ HU-15. HU-19 toca el visor. HU-12 y HU-15 tocan las dos la biblioteca (`LibraryScreen`, `LibraryViewModel`, `DocumentCard`): la segunda en fusionarse trae `sprint/06` a su rama y resuelve los choques (`ORCHESTRATOR.md`).
- Fuera de este sprint: HU-13 (va después de HU-12), HU-14 (comparte el menú con HU-15, mejor después), HU-16 y HU-17 (categorías propias, 5 puntos juntas).
- Pruebas (retro del sprint 5): cada historia se fusiona con su revisión y el QA (a) automático. La compilación local y las pruebas manuales se hacen todas juntas en `sprint/06`, con una lista que indica el commit que debe salir en `git log -1`.
- Mockups (Diseñador): `docs/design/mockups/HU-12.html`, `HU-15.html` y `HU-19.html`, aprobados por Toms el 2026-12-09 (incluido el menú ⋮ con solo «Eliminar» hasta HU-14). Las tres historias cumplen el DOR.
- Zona YELLOW prevista: ninguna en las historias. HU-19 usa `PdfRenderer` (ADR-0006) y el zoom de HU-18. La tarea del framework puede traer cambios de Gradle, CI o reglas: se piden en su propuesta.

## Tablero (Trello «MisDocsSeguros»)

Cuando se confirme la planning: las tarjetas de HU-19, HU-12 y HU-15 encabezan «Listo (DOR)» en este orden, con el comentario «Sprint 6». La tarea del framework se crea como tarjeta nueva y va la primera.

## Estado

2026-12-09: Toms abre el sprint 6 y pide que primero vaya una tarea para revisar el framework Android actualizado. Planning y mockups propuestos.
2026-12-09: Toms aprueba todo («aprobado todo»). Rama `sprint/06` subida y tarjetas en Trello. Empieza la revisión del framework (falta el acceso a la carpeta del PC de Toms).
2026-12-09: revisión del framework (v1.2.1 → v1.3.4) propuesta y aprobada por Toms («aprobado»; punto 6: migrar ya las 3 pantallas). Aplicada en `chore-revisar-framework-actualizado`: skills y plantillas, triaje Tier S/M/L, `.gitattributes`, Konsist y pantallas en `screens/`. Lleva cambio de Gradle (Konsist), así que necesita el build local de Toms antes del merge.

## Cierre

Pendiente.

## QA del sprint (momento b)

Pendiente.

## Retrospectiva

Pendiente.

## Checklist de cierre

- [ ] Review hecha con lo terminado según el DOD
- [ ] QA de cada historia registrado (docs/pruebas/HU-n.md)
- [ ] QA del sprint sobre sprint/06 (regresión ligera con CI en verde)
- [ ] PR sprint/06 → develop aprobado y fusionado
- [ ] Retrospectiva registrada
- [ ] Trello y PROJECT_STATE.md al día

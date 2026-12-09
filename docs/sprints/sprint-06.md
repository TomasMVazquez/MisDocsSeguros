# Sprint 06 · 2026-12-09 → 2026-12-15

- Estado: CERRADO el 2026-12-09 (PR #31 `sprint/06 → develop`, revisado por Toms: «Review terminada todo ok»). Planning y mockups confirmados por Toms el 2026-12-09 («aprobado todo»).
- Objetivo del sprint: el proyecto sigue la versión nueva del framework, y el usuario puede abrir sus PDF, filtrar la biblioteca por categoría y eliminar un documento.
- Capacidad: 4 h por semana (más horas extra si Toms las suma) · Compromiso propuesto: 7 puntos más la tarea del framework (HU-19 3, HU-12 2, HU-15 2)
- Velocidad de referencia: sprints 1 a 5 = 3, 8, 4, 6 y 9 puntos (media 6). Si la revisión del framework trae mucho que adoptar, HU-15 pasa al sprint 7.
- Rama del sprint: `sprint/06`, creada desde `develop` (e9178a1).

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android actualizado (General Framework IA) y adoptar lo que Toms apruebe | Tarea | `chore-revisar-framework-actualizado` | Primero, sola (pedido por Toms): puede cambiar reglas que usan las historias | Hecha (PR #26) |
| 2 | HU-19 · Ver un PDF con sus páginas | 3 | `HU-19-visor-de-pdf` | En paralelo con HU-12 y HU-15 | Hecha (PR #29 + DEF-1 PR #30) |
| 2 | HU-12 · Filtrar la biblioteca por categoría | 2 | `HU-12-filtrar-por-categoria` | En paralelo con HU-19 y HU-15 | Hecha (PR #28) |
| 2 | HU-15 · Eliminar un documento | 2 | `HU-15-eliminar-documento` | En paralelo con HU-19 y HU-12 | Hecha (PR #27) |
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
2026-12-09: framework fusionado (PR #26, 2b2965e) tras el build local de Toms. HU-12 (PR #28), HU-19 (PR #29) y HU-15 (PR #27) fusionadas en paralelo; la compilación local conjunta falló por una API de Compose inexistente (DEF-1, PR #30, corregido). Build local de Toms en verde sobre 8a9f9b7 y pruebas manuales conjuntas: «todo ok».

## Cierre

- Review (2026-12-09): hechas según el DOD la tarea del framework (PR #26), HU-12 (PR #28), HU-19 (PR #29, con DEF-1 en PR #30) y HU-15 (PR #27). Todas con revisión en contexto limpio, QA (a) registrado y pruebas manuales de Toms juntas en `sprint/06` (8a9f9b7, «todo ok»). No terminado: nada.
- Objetivo del sprint: cumplido (framework v1.3.4 adoptado, visor de PDF, filtro por categoría y eliminar un documento).
- Velocidad: 7 puntos más la tarea del framework, hechos el día de inicio · Horas reales: sin apuntar.
- Defectos: DEF-1 (la compilación local conjunta falló porque `LazyListState.stopScroll()` no existe; corregido en PR #30). Lección en `docs/pruebas/HU-19.md`: lo que solo compila en local se contrasta con el código fuente de androidx.

## QA del sprint (momento b)

Regresión ligera sobre `sprint/06`, 2026-12-09:

| Comprobación | Resultado |
| --- | --- |
| Cada historia tiene su registro de QA (a) | PASA (HU-12 6/6, HU-15 5/5 con TC-4 automático, HU-19 6/6, en `docs/pruebas/`) |
| Compilación local de Toms sobre 8a9f9b7 (`testDebugUnitTest koverVerify lintDebug assembleDebug`, incluye Konsist y Kover 80/70) | PASA (Toms, 2026-12-09) |
| CI «Test, Lint & Assemble Debug» en el PR #31 (`sprint/06 → develop`) | PASA (`success` en 4151f32, 12:59 UTC), con Konsist y `koverVerify` |
| La app desde `sprint/06`: biblioteca, filtro, importar, visor de imagen y de PDF, eliminar | PASA (Toms en su móvil, 2026-12-09: «todo ok») |

Defectos: DEF-1 (cerrado, PR #30). Resultado: APROBADO el 2026-12-09.

## Retrospectiva

2026-12-09 con Toms («con respecto a la retro concuerdo», más un punto suyo sobre los comentarios).

- Bien: la tarea del framework primero y las tres historias en paralelo, todo el mismo día, con una sola compilación local y una sola prueba manual conjunta en `sprint/06`.
- Mejorar (Toms): sigue habiendo demasiados comentarios en el código. Antes de comentar hay que pensar si el código se explica solo y es correcto, y si lo es, si de verdad hace falta el comentario. No se arregla ahora.
- Mejorar: DEF-1. Se usó una API de Compose que no existe (`LazyListState.stopScroll()`), porque la nube no compila Android y los stubs JVM no ven Compose; la compilación conjunta falló una vez.
- Acciones:
  1. Cada API de Compose o androidx nueva en el proyecto se contrasta con el código fuente de androidx antes de fusionar. Regla añadida en `AGENTS.md` (regla 2) y `docs/dod.md` (hecho en el cierre).
  2. Antes de escribir un comentario, comprobar que el código se entiende solo y es correcto; si no se entiende, reescribirlo hasta que se entienda, y comentar solo el porqué no obvio que quede. El Reviewer marca como MEJORA cada comentario innecesario. Añadido en `AGENTS.md` (sección 4), `docs/dod.md` y `docs/prompts/reviewer.md`. El código existente se limpia cuando se toque, no ahora.

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD (2026-12-09)
- [x] QA de cada historia registrado: `docs/pruebas/HU-12.md`, `HU-15.md` y `HU-19.md`
- [x] QA del sprint sobre sprint/06 (regresión ligera con CI en verde)
- [x] PR sprint/06 → develop aprobado y fusionado (PR #31, Toms: «Review terminada todo ok»)
- [x] Retrospectiva registrada
- [x] Trello y PROJECT_STATE.md al día

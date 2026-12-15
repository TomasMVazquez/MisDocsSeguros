# Sprint 07 · 2026-12-09 → 2026-12-15

- Estado: CERRADO el 2026-12-09 (PR #39 `sprint/07 → develop`, f5464d2, aprobado por Toms: «aprobada la pr»). Planning y mockups confirmados por Toms el 2026-12-09 («todo ok»). Prueba manual conjunta sobre de23a82: «todo ok» (2026-12-09).
- Objetivo del sprint: el proyecto sigue la última versión del framework, y el usuario puede buscar un documento por nombre, editarlo y organizar la biblioteca con categorías propias.
- Capacidad: 4 h por semana (más horas extra si Toms las suma) · Compromiso propuesto: 9 puntos más la tarea del framework (HU-13 2, HU-14 2, HU-16 3, HU-17 2)
- Velocidad de referencia: sprints 1 a 6 = 3, 8, 4, 6, 9 y 7 puntos (media 6,2). Es un compromiso alto: si la revisión del framework trae mucho que adoptar, HU-17 pasa al sprint 8.
- Rama del sprint: `sprint/07`, creada desde `develop` (1b73a5a).

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android actualizado (General Framework IA, desde v1.3.4) y adoptar lo que Toms apruebe | Tarea | `chore-revisar-framework-2` | Primero, sola (pedido por Toms): puede cambiar reglas que usan las historias | Hecha (PR #32) |
| 2 | HU-13 · Buscar un documento por nombre | 2 | `HU-13-buscar-por-nombre` | En paralelo con HU-14 y HU-16 | Hecha (PR #33 + DEF-3 PR #37) |
| 2 | HU-14 · Renombrar un documento o cambiarlo de categoría | 2 | `HU-14-editar-documento` | En paralelo con HU-13 y HU-16 | Hecha (PR #34 + DEF-2 PR #36) |
| 2 | HU-16 · Crear una categoría propia | 3 | `HU-16-crear-categoria-propia` | En paralelo con HU-13 y HU-14 | Hecha (PR #35, con build local por Room 1→2) |
| 3 | HU-17 · Renombrar y eliminar categorías propias | 2 | `HU-17-renombrar-eliminar-categorias` | Después de HU-16 (usa su pantalla «Categorías») | Hecha (PR #38) |
| | **Total** | **9** | | | |

- En secuencia: primero la tarea del framework; después HU-13 ∥ HU-14 ∥ HU-16; HU-17 cuando HU-16 esté fusionada.
- Choques previstos: HU-13, HU-14 y HU-16 tocan la biblioteca (`LibraryScreen`, `LibraryViewModel`, barra superior y menú ⋮ del documento), y HU-14 y HU-16 también «Datos del documento». La segunda y la tercera en fusionarse traen `sprint/07` a su rama y resuelven los choques (`ORCHESTRATOR.md`).
- Zona YELLOW prevista: HU-16 añade el icono a la categoría, y `CategoryEntity` no tiene columna de icono. Hace falta una migración de Room 1 → 2 (más su esquema JSON, que solo sale del build local de Toms). Por eso HU-16 necesita su build local antes del merge (excepción de la retro del sprint 5). El resto, sin cambios de Gradle, manifiesto ni Room previstos.
- Pruebas (retro del sprint 5): cada historia se fusiona con su revisión y el QA (a) automático. La compilación local y las pruebas manuales se hacen todas juntas en `sprint/07`, con una lista que indica el commit que debe salir en `git log -1`.
- Reglas de la retro del sprint 6: cada API nueva de Compose o androidx se contrasta con el código fuente de androidx antes de fusionar, y solo se comenta el porqué no obvio (el Reviewer marca como MEJORA cada comentario innecesario).
- Mockups (Diseñador): `docs/design/mockups/HU-13.html`, `HU-14.html`, `HU-16.html` y `HU-17.html`, aprobados por Toms el 2026-12-09. Las cuatro historias cumplen el DOR.
  - HU-13: lupa en la barra de la biblioteca; el buscador filtra mientras se escribe (sin mayúsculas ni tildes) y se combina con el chip de categoría; mensaje si no hay resultados.
  - HU-14: el menú ⋮ del documento gana «Editar» encima de «Eliminar»; reutiliza «Datos del documento» con el nombre y la categoría actuales; el nombre vacío no se guarda.
  - HU-16: «Categorías» se abre desde un menú ⋮ de la barra de la biblioteca; muestra las predefinidas y «Mis categorías»; el diálogo pide nombre y uno de 12 iconos; un nombre repetido (sin mayúsculas ni tildes) no se crea.
  - HU-17: solo las categorías propias tienen ⋮ con «Renombrar» (mismo diálogo que crear) y «Eliminar», que avisa de cuántos documentos pasan a «Otros».

## Tablero (Trello «MisDocsSeguros»)

Cuando se confirme la planning: la tarea del framework se crea como tarjeta nueva en «En curso», y las tarjetas de HU-13, HU-14, HU-16 y HU-17 encabezan «Listo (DOR)» en este orden, con el comentario «Sprint 7».

## Estado

2026-12-09: Toms abre el sprint 7 y pide de nuevo una primera tarea para revisar el framework Android actualizado. Planning y mockups propuestos.
2026-12-09: Toms aprueba planning y mockups («todo ok»). Rama `sprint/07` subida y tarjetas en Trello. Empieza la revisión del framework.
2026-12-09: revisión del framework (v1.3.4 → v1.3.5) propuesta y aprobada por Toms («Aprobar todo y migrar ahora»). Aplicada en `chore-revisar-framework-2`: límites de firma de los `@Composable`, 5 componentes migrados y regla nueva en Konsist. Sin cambios de Gradle, manifiesto ni Room.
2026-12-09: Toms decide que la «ñ» cuenta como letra propia también en la búsqueda («aprobado»). HU-13 la trataba como «n»: corregido en DEF-3 (`DEF-3-busqueda-con-enie`), que reutiliza la clave de nombres de HU-16.
2026-12-09: framework (PR #32), HU-13 (PR #33), HU-14 (PR #34), DEF-2 (PR #36), HU-16 (PR #35), DEF-3 (PR #37) y HU-17 (PR #38) fusionadas en `sprint/07`. Build local de Toms y pruebas manuales conjuntas sobre de23a82 (`pruebas-manuales-sprint-07.md`): «todo ok».

## Cierre

- Review (2026-12-09): hechas según el DOD la tarea del framework v1.3.5 (PR #32), HU-13 (PR #33, con DEF-3 en PR #37), HU-14 (PR #34, con DEF-2 en PR #36), HU-16 (PR #35) y HU-17 (PR #38). Todas con revisión en contexto limpio, QA (a) registrado y pruebas manuales de Toms juntas en `sprint/07` (de23a82, «todo ok»). No terminado: nada.
- Objetivo del sprint: cumplido (framework v1.3.5, búsqueda por nombre, editar documento, crear, renombrar y eliminar categorías propias).
- Velocidad: 9 puntos más la tarea del framework, hechos el día de inicio · Horas reales: sin apuntar.
- Defectos:
  - DEF-2 (PR #36): smart cast imposible entre módulos en `EditDocumentViewModel`. Solo lo vio la compilación local, porque la nube compila todos los módulos juntos.
  - DEF-3 (PR #37): no es un fallo de código sino una decisión de Toms. La «ñ» cuenta como letra propia también en la búsqueda.

## QA del sprint (momento b)

Regresión ligera sobre `sprint/07`, 2026-12-09:

| Comprobación | Resultado |
| --- | --- |
| Cada historia tiene su registro de QA (a) | PASA (`docs/pruebas/HU-13.md`, `HU-14.md`, `HU-16.md` y `HU-17.md`, todas APROBADAS) |
| Compilación local de Toms sobre de23a82 (`testDebugUnitTest koverVerify lintDebug assembleDebug`, con Konsist y Kover 80/70) | PASA (Toms, 2026-12-09) |
| Migración de Room 1→2 instalando encima de la versión anterior | PASA (Toms, HU-16 TC-7) |
| CI «Test, Lint & Assemble Debug» en el PR #39 (`sprint/07 → develop`) | PASA (`success` en a7dc788, 18:50 UTC), con Konsist y `koverVerify` |
| La app desde `sprint/07`: biblioteca, búsqueda, editar, categorías, visor de imagen y PDF | PASA (Toms en su móvil, 2026-12-09: «todo ok») |

## Retrospectiva

2026-12-09 con Toms («de acuerdo»).

- Bien: otra vez primero el framework y después las historias en paralelo. Las cuatro historias y la v1.3.5 salieron el mismo día, con una sola compilación local y una sola prueba manual conjunta en `sprint/07`.
- Mejorar: DEF-2. Un smart cast sobre una propiedad pública de otro módulo solo falló en la compilación local, porque en la nube se compilan todos los módulos juntos con kotlinc.
- Mejorar: DEF-3. La regla de la «ñ» se decidió con HU-13 ya fusionada, porque la spec la daba por supuesta («se asume deseable»).
- Acciones:
  1. En la nube se compila cada módulo por separado, contra las clases ya compiladas de los módulos de los que depende, como hace Gradle. Anotado en `docs/prompts/desarrollador.md` y `docs/dod.md`.
  2. Si una spec da por hecho un comportamiento visible para el usuario, se pregunta a Toms antes de aprobarla en vez de suponerlo. Anotado en `AGENTS.md` (Tier L) y `docs/dod.md`.
- Mejoras de Toms como usuario, al backlog como candidatas para el sprint 8: HU-20 (una «✕» para borrar el nombre del documento) y HU-21 (renombrar y eliminar todas las categorías, dejando siempre al menos una).

## Checklist de cierre

- [x] Review hecha con lo terminado según el DOD (2026-12-09)
- [x] QA de cada historia registrado: `docs/pruebas/HU-13.md`, `HU-14.md`, `HU-16.md` y `HU-17.md`
- [x] QA del sprint sobre sprint/07 (regresión ligera con CI en verde)
- [x] PR sprint/07 → develop aprobado y fusionado (PR #39, f5464d2)
- [x] Retrospectiva registrada
- [x] Trello y PROJECT_STATE.md al día

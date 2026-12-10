# Sprint 08 · 2026-12-10 → 2026-12-16

- Estado: EN CURSO. Planning, mockups y preguntas 2 a 4 aprobados por Toms el 2026-12-10 («todo ok»); pregunta 1 decidida por él.
- Objetivo del sprint: el proyecto sigue la última versión del framework, y el usuario organiza las categorías a su gusto (renombrar o eliminar cualquiera, y reordenarlas) y borra de una vez el nombre de un documento.
- Capacidad: 4 h por semana (más horas extra si Toms las suma) · Compromiso propuesto: 6 puntos más la tarea del framework (HU-20 1, HU-21 3, HU-22 2)
- Velocidad de referencia: sprints 1 a 7 = 3, 8, 4, 6, 9, 7 y 9 puntos (media 6,6).
- Rama del sprint: `sprint/08`, creada desde `develop` (f5464d2).

## Trabajo comprometido

| Orden | Trabajo | Puntos | Rama | Paralelo | Estado |
| --- | --- | --- | --- | --- | --- |
| 1 | Revisar el framework Android actualizado (General Framework IA, desde v1.3.5) y adoptar lo que Toms apruebe | Tarea | — | Primero, sola (pedido por Toms) | Hecha: el framework sigue en v1.3.5 (2ef384f), ya adoptada en el sprint 7; nada que adoptar |
| 2 | HU-20 · Borrar de una vez el nombre del documento | 1 | `HU-20-borrar-nombre-documento` | En paralelo con HU-21 | Pendiente |
| 2 | HU-21 · Renombrar y eliminar cualquier categoría | 3 | `HU-21-editar-cualquier-categoria` | En paralelo con HU-20 | Pendiente |
| 3 | HU-22 · Reordenar las categorías | 2 | `HU-22-reordenar-categorias` | Después de HU-21 (misma pantalla y una sola lista) | Pendiente |
| | **Total** | **6** | | | |

- En secuencia: primero la tarea del framework; después HU-20 ∥ HU-21; HU-22 cuando HU-21 esté fusionada.
- Choques previstos: HU-20 toca «Datos del documento» y HU-21 la pantalla «Categorías» y el dominio de categorías; apenas se cruzan. HU-22 usa la lista única de HU-21.
- Zona YELLOW prevista: HU-21 puede necesitar una migración de Room 2 → 3 si una predefinida renombrada no cabe en las columnas actuales (`predefined_key`, `name`). Se decide en su spec; si la hay, pide el build local de Toms antes del merge. HU-22 usa la columna `position`, que ya existe.
- Pruebas (retro del sprint 5): cada historia se fusiona con su revisión y el QA (a) automático; la compilación local y las pruebas manuales se hacen juntas en `sprint/08`.
- Retro del sprint 7: en la nube se compila cada módulo por separado, y las specs no dan por supuesto ningún comportamiento visible: se pregunta antes (ver «Preguntas para Toms»).
- Mockups (Diseñador): `docs/design/mockups/HU-20.html`, `HU-21.html` y `HU-22.html`, aprobados por Toms el 2026-12-10.

## Preguntas para Toms (antes de las specs)

1. **HU-21 · Adónde van los documentos al eliminar una categoría.** DECIDIDO por Toms (2026-12-10): pasan a «Otros». «Otros» no se puede eliminar mientras tenga documentos. Si «Otros» ya no existe y se elimina otra categoría con documentos, «Otros» se vuelve a crear automáticamente. Si «Otros» se renombra, sigue siendo la que recibe los documentos (Toms: «aprobado», 2026-12-10).
2. **HU-21 · Una sola lista.** APROBADA (2026-12-10): como ya no hay diferencia de permisos, «Categorías» deja de separar predefinidas y «Mis categorías».
3. **HU-21 · Predefinida renombrada.** APROBADA (2026-12-10): guarda el nombre que pones y deja de traducirse al cambiar el idioma; las no renombradas siguen traduciéndose.
4. **HU-22 · Cómo se mueve.** APROBADA (2026-12-10): asa «≡» para arrastrar, guardado al soltar, y «Subir»/«Bajar» para TalkBack. Alternativa: botones de subir y bajar visibles en cada fila.

## Tablero (Trello «MisDocsSeguros»)

Cuando se confirme la planning: la tarea del framework se crea como tarjeta nueva en «En curso», y las tarjetas de HU-20, HU-21 y HU-22 encabezan «Listo (DOR)» en este orden, con el comentario «Sprint 8».

## Estado

2026-12-10: Toms abre el sprint 8 («comencemos con el sprint 8»), con la tarea del framework primero. Planning, mockups y preguntas propuestos.
2026-12-10: Toms responde a la pregunta 1 (documentos a «Otros», «Otros» con documentos no se borra y se vuelve a crear si hace falta). Mockup de HU-21 actualizado.
2026-12-10: Toms aprueba la planning, los mockups y las propuestas 2 a 4 («todo ok»). Rama `sprint/08` subida y tarjetas en Trello. Empieza la revisión del framework (falta conectar el PC de Toms).
2026-12-10: revisión del framework hecha con el PC de Toms conectado: sigue en v1.3.5 (2ef384f), la misma versión del proyecto. Nada que adoptar; tarjeta en «Hecho». Pueden empezar HU-20 ∥ HU-21.
2026-12-10: prueba manual conjunta en `b8dc97f`: todo PASA. Toms pide la «✕» también en el nombre de categoría (crear y renombrar) y decide hacerla en este sprint: DEF-4 (Tier S), rama `DEF-4-borrar-nombre-categoria`.

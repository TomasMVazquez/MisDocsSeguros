# Revisión · HU-12

- Fecha: 2026-12-09
- Rama: `HU-12-filtrar-por-categoria` → `sprint/06` (cabeza revisada: 0536d10; correcciones hasta 7fbdbe7).
- Reviewer: subagente de contexto limpio, revisión estática del diff `2b2965e..HEAD` (aquí no hay SDK de Android). Pruebas JVM del desarrollador con `kotlinc`: presentación 54/54 y Konsist `ArchitectureBoundaryTest` 4/4.
- Veredicto: **SIN BLOQUEANTES** (3 mejoras, todas corregidas)

## Hallazgos

| Id | Tipo | Hallazgo | Estado |
| --- | --- | --- | --- |
| M1 | Mejora | Si se borra el último documento con un filtro activo, el filtro seguía guardado: el «+» llevaba esa categoría a «Datos del documento» y los chips volvían con un filtro invisible. | Corregido: el filtro vuelve a «Todos» (b2124ac RED, 8cce6a4 GREEN). |
| M2 | Mejora | Un filtro guardado de una categoría que ya no existe (futuras HU-16/17) dejaba la pantalla en blanco. | Corregido igual que M1, con su prueba. |
| M3 | Mejora | La spec pide `collectionInfo`; solo había `selectableGroup`. | Corregido: `collectionInfo` en la fila y `collectionItemInfo` en cada chip. Se confirma con TalkBack en la prueba conjunta. |
| N1 | Nota | `role = RadioButton` exterior sustituye al rol del `FilterChip`; confirmar en el móvil. | Caso manual TC-6. |
| N2 | Nota | `LaunchedEffect` reenvía `OnCategorySuggested` tras girar; inocuo (prueba «Work is kept»). | Sin cambios. |

Revisado también: el código Compose compila a simple vista (`FilterChip` con `leadingIcon`, `FilterChipDefaults.IconSize`, `weight` en `ColumnScope`), `LibraryScreen` no lee `Context` ni `Locale`, un `@Composable` público por archivo en `components/`, RED en commits separados y `given …, when …, then …`.

# Feature Spec: HU-12 · Filtrar la biblioteca por categoría

- **Status**: `IMPLEMENTED` (aprobada por Toms el 2026-12-09; revisión sin bloqueantes y QA (a) automático; compilación local y casos manuales en la prueba conjunta de `sprint/06`)
- **Historia y rama**: HU-12 (épica EP-7, iniciativa INI-3, `docs/historias/INI-3.md`) → `HU-12-filtrar-por-categoria` (sale de `sprint/06` en 2b2965e, PR hacia `sprint/06`). En paralelo con HU-19 y HU-15.
- **Slug**: `HU-12-filtrar-por-categoria`
- **Feature Footprint**: `FULL_STACK` (la feature `library` ya existe); esta historia solo toca `:presentation`
- **Data Archetype**: `LOCAL_ONLY` (ADR-0002)
- **Target Modules**: `:feature:library:presentation` (sin cambios en `:domain`, `:data`, Room ni `:app`)
- **Diseño**: `docs/design/mockups/HU-12.html` (aprobado el 2026-12-09)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-compose-ui`, `compose-accessibility`, `android-testing` (AGENTS.md §6)
- **Last Updated**: `2026-12-09`

---

## 1. Problema y objetivos

Con varios documentos, la biblioteca es una sola lista. HU-12 añade una fila de chips para ver solo los documentos de una categoría.

### Criterios de aceptación *(cada uno siembra pruebas RED)*
- [ ] AC1: Con documentos, al abrir la biblioteca se ven los chips «Todos» y uno por categoría (Identidad, Trabajo, Vehículo, Salud, Otros), con «Todos» marcado.
- [ ] AC2: Al tocar el chip de una categoría, la lista muestra solo sus documentos (en el mismo orden, del más reciente al más antiguo).
- [ ] AC3: Si la categoría no tiene documentos, se ve un estado vacío propio («Aún no hay documentos en Salud», «Añade uno y aparecerá aquí.») con «Añadir documento».
- [ ] AC4: Al girar el móvil (y al volver del visor) se mantiene el filtro elegido.

### Reglas del mockup que se incluyen
- Los chips solo se ven si hay al menos un documento. Con la biblioteca vacía se ve el estado vacío de siempre, sin chips.
- Solo un chip marcado a la vez, con ✓. Tocar el chip ya marcado no cambia nada.
- Al cerrar y abrir la app se vuelve a «Todos».
- Con una categoría elegida, al añadir un documento (botón del estado vacío o «+»), «Datos del documento» llega con esa categoría ya marcada. El mockup lo pide desde el estado vacío; se aplica también al «+» para que el documento nuevo aparezca en la lista filtrada que se está viendo. La categoría se puede cambiar antes de guardar.

### Fuera de alcance (YAGNI)
- Buscar por nombre dentro del filtro (HU-13).
- Categorías propias (HU-16/HU-17): los chips salen de `ObserveCategoriesUseCase`, así que una categoría nueva aparecerá sola cuando exista.
- Recordar el filtro entre aperturas de la app (el mockup dice volver a «Todos»).
- Contadores en los chips: el mockup no los muestra.
- Pruebas de interfaz Compose (dependencias nuevas, como en HU-7 y HU-10).

---

## 2. Aprobaciones YELLOW necesarias

- [x] Dependencias: **ninguna**.
- [x] Gradle, `build-logic`, manifiesto, CI: **ninguno**.
- [x] Room: **sin cambios** (ni consultas nuevas). Por eso no hace falta compilación local antes de fusionar: entra en la prueba conjunta de `sprint/06`.

---

## 3. `:domain` y `:data`

Sin cambios. El filtro se hace en memoria en el ViewModel sobre la lista que ya llega de `ObserveDocumentsUseCase` y `ObserveCategoriesUseCase`: es una decisión de qué mostrar, no una regla de negocio, y la lista es pequeña (documentos personales). Si HU-13 necesita una regla de búsqueda (sin tildes ni mayúsculas), esa sí irá en un `UseCase` de `:domain`.

---

## 4. `:presentation`

### Estado e interacciones (`screens/library/interactions/`)
```kotlin
@Immutable data class CategoryFilterUi(
    val categoryId: Long?,      // null = «Todos»
    val label: UiText,
    val isSelected: Boolean,
)

@Immutable data class LibraryUiState(
    val isLoading: Boolean = true,
    val documents: List<DocumentCardUi> = emptyList(),   // ya filtrados
    val filters: List<CategoryFilterUi> = emptyList(),   // vacío si no hay ningún documento
    val emptyCategoryLabel: UiText? = null,               // categoría elegida sin documentos (AC3)
    val isAddSheetVisible: Boolean = false,
)

sealed interface LibraryUiAction { … ; data class OnCategoryFilterClick(val categoryId: Long?) }

// Effect existente con un campo nuevo:
data class NavigateToDocumentDetails(val sourceUri: String, val suggestedName: String?, val categoryId: Long?)
```
- `LibraryViewModel` recibe `SavedStateHandle` y guarda ahí el id de la categoría elegida (`null` = «Todos»). El ViewModel sobrevive al giro y a la vuelta del visor; `SavedStateHandle` cubre además que Android cierre el proceso en segundo plano (AC4).
- `combine(documentos, categorías, filtro, estado local)` arma `filters` (primero «Todos», después las categorías en su orden), filtra `documents` y rellena `emptyCategoryLabel` cuando hay documentos pero ninguno de la categoría elegida.
- La lógica de los chips va en `mappers/` (`List<Category>.toFilters(selectedId)`), probada en la JVM.

### «Datos del documento» con la categoría marcada
- `OnLibraryNavigation.OnOpenDocumentDetails` y `DocumentDetailsKey` ganan `categoryId: Long? = null` (la clave sigue siendo `@Serializable`; el valor por defecto mantiene las llamadas actuales).
- `DocumentDetailsUiAction.OnCategorySuggested(categoryId)`: la pantalla lo envía al abrirse, igual que `OnNameSuggested`. Solo marca la categoría si el usuario aún no eligió otra (tras girar el móvil se respeta su elección guardada en `SavedStateHandle`).

### Composables
- `components/CategoryFilterRow.kt`: fila con desplazamiento horizontal bajo la barra superior, con `FilterChip` de Material 3 (✓ en el marcado). Se mantiene visible al desplazar la lista.
- `components/CategoryEmptyState.kt`: reutiliza `EmptyState` de `:core:ui` + botón «Añadir documento», con el mismo desplazamiento vertical que `LibraryEmptyState` para pantallas pequeñas y letra grande.
- `LibraryContent`: cargando → nada; sin documentos → `LibraryEmptyState` sin chips; con documentos → chips + (lista o `CategoryEmptyState`).
- `LibraryScreen` no lee `Context` ni `Locale` (regla de Toms): sigue usando `LibraryState` para los mensajes.

### Accesibilidad (HU-7)
- La fila es un grupo de selección (`selectableGroup`) con `collectionInfo`, y cada chip anuncia su estado y posición: «Trabajo, seleccionado, 3 de 6».
- Altura táctil mínima de 48 dp (la de `FilterChip`), sin `maxLines = 1` en las etiquetas (`AccessibilityPolicyTest`).

### Textos nuevos (en + es)
| Clave | Español | English |
| --- | --- | --- |
| `library_filter_all` | Todos | All |
| `library_category_empty_title` | Aún no hay documentos en %1$s | No documents in %1$s yet |
| `library_category_empty_message` | Añade uno y aparecerá aquí. | Add one and it will show up here. |

---

## 5. TDD y pruebas

- **RED primero, en commits separados** (AGENTS.md regla 2), con `given …, when …, then …` y bloques `// Given`, `// When`, `// Then`. Corren en la nube con `kotlinc` + JUnit + Turbine y los stubs de `cloud-jvm-tests`:
  - `LibraryViewModelTest`: con documentos → chips «Todos» + 5 categorías y «Todos» marcado (AC1); sin documentos → sin chips; tocar «Trabajo» → solo sus documentos en el mismo orden y su chip marcado (AC2); categoría sin documentos → lista vacía y `emptyCategoryLabel` de esa categoría (AC3); filtro guardado en `SavedStateHandle` → un ViewModel nuevo lo recupera (AC4); con filtro activo, foto elegida → `NavigateToDocumentDetails` con ese `categoryId`; con «Todos» → `categoryId = null`.
  - `DocumentDetailsViewModelTest`: `OnCategorySuggested` marca la categoría; si ya había una elegida y guardada, no la cambia.
- Kover: ≥ 70 % global (sin cambios en `:domain`).
- Konsist `ArchitectureBoundaryTest`: se ejecuta también en la nube.
- QA (a): un caso por criterio en `docs/pruebas/HU-12.md`; los casos manuales (con documentos en al menos 3 categorías, giro del móvil, TalkBack en los chips) quedan PENDIENTE para la prueba conjunta de `sprint/06`.

## 6. Riesgos

- **Choque con HU-15** (en paralelo): las dos tocan `LibraryContent`, `LibraryViewModel`, `LibraryUiState`/`LibraryUiAction` y los `strings.xml`. La segunda en fusionarse integra `sprint/06` y resuelve.
- **HU-15 borra el último documento de una categoría filtrada**: se ve el estado vacío de la categoría, que es lo esperado. Si borra el último de toda la biblioteca, se ve el estado vacío general sin chips.

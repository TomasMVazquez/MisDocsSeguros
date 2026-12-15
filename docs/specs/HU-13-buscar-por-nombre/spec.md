# Feature Spec: HU-13 · Buscar un documento por nombre

- **Status**: `IMPLEMENTED` (aprobada por Toms el 2026-12-09; RED → GREEN en la nube; compilación local y casos manuales en la prueba conjunta de `sprint/07`)
- **Historia y rama**: HU-13 (épica EP-7, iniciativa INI-3, `docs/historias/INI-3.md`) → `HU-13-buscar-por-nombre` (sale de `sprint/07` en f1cd9bb, PR hacia `sprint/07`). En paralelo con HU-14 y HU-16.
- **Slug**: `HU-13-buscar-por-nombre`
- **Feature Footprint**: `FULL_STACK` (la feature `library` ya existe); toca `:domain` (una regla) y `:presentation`
- **Data Archetype**: `LOCAL_ONLY` (ADR-0002)
- **Target Modules**: `:feature:library:domain`, `:feature:library:presentation` (sin cambios en `:data`, Room ni `:app`)
- **Diseño**: `docs/design/mockups/HU-13.html` (aprobado el 2026-12-09)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-compose-ui`, `compose-accessibility`, `android-testing` (AGENTS.md §6)
- **Last Updated**: `2026-12-09`

---

## 1. Problema y objetivos

Con muchos documentos, encontrar uno desplazando la lista es lento. HU-13 añade una lupa a la barra de la biblioteca: la barra se convierte en un campo de búsqueda y la lista se filtra mientras se escribe.

### Criterios de aceptación *(cada uno siembra pruebas RED)*
- [ ] AC1: Al tocar la lupa y escribir, la lista muestra solo los documentos cuyo nombre contiene el texto, sin distinguir mayúsculas ni tildes («dni» encuentra «DNI», «nomina» encuentra «Nómina»).
- [ ] AC2: Con un chip de categoría marcado, se busca dentro de esa categoría.
- [ ] AC3: Si ningún documento coincide, se ve «No hay documentos con ese nombre».
- [ ] AC4: Al cerrar la búsqueda («←» o atrás) se vacía el texto y se ve toda la lista del filtro activo.

### Reglas del mockup que se incluyen
- La lupa (zona táctil 48 dp, «Buscar documentos») está a la derecha de la barra. Al tocarla, la barra pasa a ser un campo («Buscar por nombre») con «←» (cerrar) a la izquierda y «✕» («Borrar búsqueda») a la derecha; el teclado se abre solo.
- Los chips de categoría siguen visibles durante la búsqueda.
- El botón «+» se oculta mientras se busca.
- «✕» borra el texto pero deja la búsqueda abierta; solo se muestra con texto escrito.
- Un texto de solo espacios no filtra (se trata como vacío); los espacios al principio y al final se ignoran.
- La lupa solo se ve si hay al menos un documento (con la biblioteca vacía, como con los chips: nada sin función, regla de HU-2). Si la biblioteca se vacía con la búsqueda abierta (se borra el último documento), la búsqueda se cierra.
- Al girar el móvil o volver del visor se mantienen la búsqueda abierta y su texto. Al cerrar y abrir la app, sin búsqueda (igual que el filtro de HU-12).
- Si la categoría marcada no tiene documentos se ve su estado vacío de HU-12 (la búsqueda no aporta nada ahí); el mensaje «No hay documentos con ese nombre» solo sale cuando la categoría tiene documentos y ninguno coincide.

### Fuera de alcance (YAGNI)
- Buscar por categoría, fecha o contenido del PDF.
- Resaltar el texto coincidente, historial o sugerencias de búsqueda.
- Recordar la búsqueda entre aperturas de la app.
- Pruebas de interfaz Compose (dependencias nuevas, como en HU-7, HU-10 y HU-12).

---

## 2. Aprobaciones YELLOW necesarias

- [x] Dependencias: **ninguna** (`BackHandler` ya viene de `activity-compose`, que la biblioteca usa en «Datos del documento»).
- [x] Gradle, `build-logic`, manifiesto, CI: **ninguno**.
- [x] Room: **sin cambios** (el filtro es en memoria, igual que el de categoría en HU-12). Sin compilación local previa al merge: entra en la prueba conjunta de `sprint/07`.

---

## 3. `:domain`

La regla «sin mayúsculas ni tildes» es de negocio y se prueba aparte (así lo anticipó la spec de HU-12):

```kotlin
class SearchDocumentsByNameUseCase {
    operator fun invoke(documents: List<Document>, query: String): List<Document>
}
```
- Consulta vacía o solo espacios → devuelve la lista tal cual. Mismo orden de entrada.
- Normaliza nombre y consulta (`java.text.Normalizer` NFD, se quitan las marcas diacríticas, minúsculas con `lowercase()`) y filtra por `contains`. Se queda fuera de `android.*`/`androidx.*`, así que `ArchitectureBoundaryTest` lo admite.
- Se registra con `factoryOf` en `libraryPresentationModule`, como el resto de casos de uso.
- Sin cambios en `DocumentRepository`: no hay consulta nueva.

## 4. `:presentation`

### Estado e interacciones (`screens/library/interactions/`)
```kotlin
@Immutable data class LibraryUiState(
    …,                               // campos actuales
    val searchQuery: String? = null,  // null = búsqueda cerrada; "" = abierta sin texto
    val canSearch: Boolean = false,   // hay al menos un documento: se ve la lupa
    val noSearchResults: Boolean = false, // texto escrito sin coincidencias (AC3)
)

sealed interface LibraryUiAction { …
    data object OnSearchOpen : LibraryUiAction
    data class OnSearchQueryChange(val query: String) : LibraryUiAction
    data object OnSearchClose : LibraryUiAction   // «←» y atrás
}
```
- «✕» envía `OnSearchQueryChange("")`: no hace falta una acción propia.
- `LibraryViewModel` guarda `searchQuery` en `SavedStateHandle` (como el filtro de categoría; sobrevive al giro y al cierre del proceso). El `combine` existente aplica primero el filtro de categoría y después `SearchDocumentsByNameUseCase`. `emptyCategoryLabel` se sigue calculando solo con la categoría (regla del mockup anterior) y `noSearchResults = categoría con documentos && texto no vacío && sin coincidencias`.
- Si la biblioteca queda sin documentos y hay búsqueda abierta, el ViewModel la cierra (mismo patrón que el filtro huérfano de HU-12). 
- `NavigateToDocumentDetails` no cambia: el texto de búsqueda no viaja a «Datos del documento».

### Composables (`screens/library/components/`, un `@Composable` por archivo)
- `LibraryTopBar(searchQuery, canSearch, onAction, modifier)` (con `SearchTopBar` en su archivo para la barra con campo): `TopAppBar` normal con la lupa como `actions` cuando `searchQuery == null`; con búsqueda abierta, `navigationIcon` «←» + título con `SearchField` + `actions` «✕» si hay texto. Saca de `LibraryContent` la barra actual.
- `SearchField(query, onQueryChange, modifier)`: `TextField` de Material 3 con contenedor transparente (conserva la línea inferior del mockup), una línea, `ImeAction.Search` (oculta el teclado), `FocusRequester` + `LaunchedEffect(Unit)` para abrir el teclado. «Buscar por nombre» como `placeholder` (es lo que lee TalkBack; un `contentDescription` taparía el texto escrito).
- `SearchEmptyState(modifier)`: texto centrado «No hay documentos con ese nombre», con el mismo desplazamiento vertical que `CategoryEmptyState` para letra grande. Sin botón.
- `LibraryContent`: el FAB se oculta con `searchQuery != null`; `noSearchResults` → `SearchEmptyState` bajo los chips. El `BackHandler(enabled = state.searchQuery != null)` está en `LibraryScreen`, como el de «Datos del documento».
- Iconos nuevos en `res/drawable`: `ic_search.xml` (el `ic_close.xml` y el `ic_arrow_back.xml` ya existen).
- Firmas: `LibraryTopBar` recibe `searchQuery`, `canSearch` y `onAction` (≤ 3 de datos y una sola `onAction`, regla v1.3.5); ningún componente lee `Context` ni `Locale`.

### APIs de Compose que se contrastan con el código de androidx antes de fusionar (retro del sprint 6)
`TextField` + `TextFieldDefaults.colors(...)` (contenedores transparentes), `KeyboardOptions(imeAction = ImeAction.Search)` y `KeyboardActions(onSearch = { defaultKeyboardAction(ImeAction.Done) })` (oculta el teclado), `FocusRequester.requestFocus()`, `BackHandler`, `Modifier.focusRequester`, `liveRegion`/`LiveRegionMode.Polite` (contrastadas el 2026-12-09 con androidx-main). El Reviewer exige la comprobación en la PR.

### Accesibilidad (HU-7)
- Lupa: «Buscar documentos»; «←»: «Cerrar búsqueda»; campo: «Buscar por nombre»; «✕»: «Borrar búsqueda». Todos de 48 dp.
- Cuando cambia el número de resultados, la región de la lista es la que TalkBack ya recorre; el mensaje sin resultados se marca como `liveRegion = Polite` para anunciarse al terminar de escribir.
- Sin `maxLines = 1` en etiquetas de texto fijo (`AccessibilityPolicyTest`); el campo sí es de una línea (es un campo de texto, no una etiqueta).

### Textos nuevos (en + es)
| Clave | Español | English |
| --- | --- | --- |
| `library_search_open` | Buscar documentos | Search documents |
| `library_search_field` | Buscar por nombre | Search by name |
| `library_search_close` | Cerrar búsqueda | Close search |
| `library_search_clear` | Borrar búsqueda | Clear search |
| `library_search_no_results` | No hay documentos con ese nombre | No documents with that name |

---

## 5. TDD y pruebas

- **RED primero, en commits separados** (AGENTS.md regla 2), con `given …, when …, then …` y bloques `// Given`, `// When`, `// Then`; corren en la nube con `kotlinc` + JUnit + Turbine (stubs de `cloud-jvm-tests`, regenerados con las cadenas actuales):
  - `SearchDocumentsByNameUseCaseTest` (`:domain`): «dni» encuentra «DNI»; «nomina» encuentra «Nómina noviembre»; «NÓMINA» encuentra «nomina»; consulta vacía o de espacios devuelve todo; sin coincidencias → lista vacía; se respeta el orden; espacios alrededor ignorados.
  - `LibraryViewModelTest`: abrir la búsqueda → `searchQuery = ""`; escribir «nomina» → solo las nóminas (AC1); con «Trabajo» elegido y «nov» → solo la nómina de noviembre (AC2); texto sin coincidencias → `noSearchResults` y lista vacía (AC3); cerrar → `searchQuery = null` y lista completa del filtro activo (AC4); cerrar no cambia el filtro de categoría; `canSearch` solo con documentos; borrar el último documento con búsqueda abierta la cierra; un ViewModel nuevo recupera búsqueda y texto desde `SavedStateHandle`; categoría vacía con texto escrito → `emptyCategoryLabel` y no `noSearchResults`.
- Kover: ≥ 80 % en `:domain` (el caso de uso nuevo queda cubierto), ≥ 70 % global.
- Konsist `ArchitectureBoundaryTest` (límites de firma v1.3.5) y `AccessibilityPolicyTest`: se ejecutan también en la nube.
- QA (a): un caso por criterio en `docs/pruebas/HU-13.md`; los casos manuales (nombres con tildes y mayúsculas, giro del móvil, TalkBack, teclado, atrás) quedan PENDIENTE para la prueba conjunta de `sprint/07`.

## 6. Riesgos

- **Choque con HU-14 y HU-16** (en paralelo): tocan `LibraryContent`, `LibraryViewModel`, `LibraryUiState`/`LibraryUiAction`, `strings.xml`, y HU-16 además la barra superior (menú ⋮ «Categorías»). La segunda y la tercera en fusionarse integran `sprint/07`. Para reducir el choque con HU-16, `LibraryTopBar` queda en su propio archivo.
- **Cursor del campo**: el texto vive en `SavedStateHandle` y vuelve por un `StateFlow`; con `Dispatchers.Main.immediate` el valor llega en el mismo fotograma, pero es el punto que Toms debe probar a mano (escribir rápido en medio de una palabra). Si salta el cursor, se pasa a un `TextFieldState` local con el texto guardado aparte.
- **Normalización**: se quitan las tildes, pero la «ñ» cuenta como letra propia («ano» no encuentra «Año»), igual que en los nombres de categoría de HU-16 (decisión de Toms, 2026-12-09; DEF-3).

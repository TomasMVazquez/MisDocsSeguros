# Feature Spec: HU-14 · Renombrar un documento o cambiarlo de categoría

- **Status**: `APPROVED` (aprobada por Toms el 2026-12-09)
- **Slug**: `HU-14-editar-documento`
- **Historia**: HU-14 (épica EP-7, iniciativa INI-3) — `docs/historias/INI-3.md`
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY` (ADR-0002)
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`, `:app` (solo el `NavDisplay`)
- **Rama**: `HU-14-editar-documento` (sale de `sprint/07` en f1cd9bb, PR hacia `sprint/07`). En paralelo con HU-13 y HU-16.
- **Diseño**: `docs/design/mockups/HU-14.html` (aprobado el 2026-12-09)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-compose-ui`, `compose-accessibility`, `android-error-handling`, `android-di-koin`, `android-navigation`, `android-testing`
- **Last Updated**: `2026-12-09`

---

## 1. Problema y objetivos

Hoy el nombre y la categoría de un documento no se pueden corregir. HU-14 añade «Editar» al menú ⋮ de la tarjeta (encima de «Eliminar», con icono de lápiz). «Editar» abre «Datos del documento» con el título «Editar documento», la vista previa, el nombre y la categoría actuales y el botón «Guardar». Guardar solo cambia la fila de Room: el archivo no se toca.

### Criterios de aceptación (de HU-14) *(cada uno siembra pruebas RED)*
- [ ] AC1: Al abrir el menú de un documento y elegir «Editar» se ve «Datos del documento» con el nombre y la categoría actuales.
- [ ] AC2: Al cambiar el nombre o la categoría y guardar, la tarjeta se actualiza y el archivo no cambia.
- [ ] AC3: Con el nombre vacío no se guarda y se indica que el nombre es obligatorio.

Del mockup aprobado: si no cambia nada, «Guardar» sigue activo y simplemente cierra; «Cancelar» y «✕» cierran sin guardar; si guardar falla, aviso con «Reintentar» y se conserva lo escrito (regla común de INI-3).

### Fuera de alcance (YAGNI)
- Cambiar el archivo, la fecha o el tipo del documento. Editar desde el visor.
- Detectar «sin cambios» para evitar la escritura: guardar sin cambios escribe la misma fila (barato y más simple).
- Pruebas de interfaz Compose (como en HU-7, HU-10, HU-15): el menú y la pantalla se prueban a mano en la prueba conjunta de `sprint/07`.

---

## 2. Aprobaciones YELLOW necesarias

- [x] Dependencias, módulos, `build-logic`, manifiesto: **ninguno**.
- [x] Room: **sin cambios de esquema** (`LibraryDatabase` sigue en la versión 1). Solo una consulta nueva en `DocumentDao`, así que no hace falta compilación local antes de fusionar.

---

## 3. Contratos de `:domain`

```kotlin
interface DocumentRepository {
    // … (HU-10, 11, 15, 18)
    /** Updates only the name and the category; NOT_FOUND when the document no longer exists. */
    suspend fun updateDocument(id: DocumentId, name: String, categoryId: CategoryId): EmptyResult<DataError.Local>
}

sealed interface UpdateDocumentError : Error {
    data object EmptyName : UpdateDocumentError
    data class Storage(val error: DataError.Local) : UpdateDocumentError
}
```

| UseCase | Entrada | Salida | Responsabilidad |
| :--- | :--- | :--- | :--- |
| `UpdateDocumentUseCase` | `DocumentId`, `name`, `CategoryId` | `EmptyResult<UpdateDocumentError>` | Recorta el nombre, rechaza el vacío (AC3) y delega en el repositorio (AC2) |

La pantalla carga el documento con los casos de uso que ya existen (`ObserveDocumentsUseCase` y `ResolveDocumentPathUseCase`): no hace falta un caso de uso de lectura nuevo.

---

## 4. `:data`

- `DocumentDao.updateNameAndCategory(id: String, name: String, categoryId: Long): Int` (`UPDATE documents SET name = :name, category_id = :categoryId WHERE id = :id`).
- `RoomDocumentRepository.updateDocument`: `safeLocalCall` en `dispatchers.io`; si el DAO devuelve 0 filas → `Failure(NOT_FOUND)`. No toca `FileStorage`: el archivo no cambia (AC2).
- Koin: `factoryOf(::UpdateDocumentUseCase)` en `libraryPresentationModule`; `KoinGraphVerificationTest` lo cubre.

---

## 5. `:presentation`

### Biblioteca (`screens/library/`)
- `LibraryUiAction.OnEditDocumentClick(id)`: el ViewModel cierra el menú y emite `LibraryUiEffect.NavigateToEditDocument(id)`; `LibraryScreen` lo traduce a `OnLibraryNavigation.OnEditDocument(documentId)`.
- `DocumentMenu` pasa a tener tres elementos de entrada (id, expandido, acciones), así que por la regla de ≥ 3 lambdas recibe `onAction: (LibraryUiAction) -> Unit` y el `documentId` en vez de `onDismiss`/`onDeleteClick`; `DocumentCard` ya recibe `onAction`. Elementos: «Editar» (icono de lápiz) y «Eliminar» (rojo), en ese orden.
- `libraryEntries` gana `onEditDocument: (documentId: String) -> Unit`; `AppNavigationHost` apila `EditDocumentKey(documentId)` (con el mismo anti-doble-toque que el visor).

### Pantalla de edición (`screens/edit/`)
- `EditDocumentKey(documentId: String) : NavKey` (en `navigation/`).
- `EditDocumentScreen(documentId, onNavigation, screenState, viewModel)` + `EditDocumentState` (`rememberEditDocumentState`: `Context`, `SnackbarHostState` y el aviso de error con «Reintentar» dentro del state holder, como pidió Toms) + `EditDocumentViewModel` + `OnEditDocumentNavigation.OnBack`.
- **Reutiliza** `DocumentDetailsContent`, `DocumentDetailsForm`, `SavingIndicator`, `DocumentDetailsUiState`, `DocumentDetailsUiAction` y `DocumentDetailsUiEffect` (misma pantalla, «Datos del documento», sin duplicar la UI). Cambios mínimos en lo compartido:
  - `DocumentDetailsUiState.isEditing: Boolean = false`; el título pasa de «Datos del documento» a «Editar documento» cuando es `true` (mockup).
  - `sourceUri` lleva la vista previa: aquí la ruta del archivo guardado como `file://<ruta>` (`ResolveDocumentPathUseCase`); Coil ya la carga con el mismo `ImageLoader` que las tarjetas (también PDF).
- `EditDocumentViewModel(documentId, savedStateHandle, observeDocuments, observeCategories, resolveDocumentPath, updateDocument)`:
  - Al crearse toma el documento actual (`observeDocuments().first()`); si ya no existe, emite `NavigateBack`. Con él rellena nombre, categoría y vista previa. Lo escrito se conserva en `SavedStateHandle` (giro de pantalla) igual que en `DocumentDetailsViewModel`.
  - `OnNameChange` / `OnCategoryClick` actualizan el formulario; nombre en blanco → `nameError` «El nombre es obligatorio» y «Guardar» desactivado (AC3, igual que HU-10).
  - `OnSaveClick` → `isSaving = true`, `UpdateDocumentUseCase`; éxito → `NavigateBack` (la biblioteca ya muestra la tarjeta nueva porque Room emite la lista, AC2); `EmptyName` → `nameError`; documento borrado entretanto (`NOT_FOUND`) → `NavigateBack` (un reintento nunca funcionaría); otro fallo de almacenamiento → `isSaving = false` + `ShowError("No se pudo guardar el cambio")` con «Reintentar» (conserva lo escrito).
  - `OnCloseClick` → `NavigateBack` sin guardar. Mientras guarda, atrás y ✕ quedan retenidos como en HU-10.
  - Decisión de diseño que pido aprobar: `DocumentDetailsUiAction` trae dos acciones que solo usa la importación (`OnNameSuggested`, `OnCategorySuggested`). `EditDocumentViewModel` las agrupa en una rama explícita que no hace nada, porque `EditDocumentScreen` nunca las envía. Alternativa descartada: un modo dual dentro de `DocumentDetailsViewModel` (parámetros de Koin ambiguos y una `save()` con dos caminos).

### Accesibilidad (HU-7)
- «Editar» en el menú con texto visible; el título de la pantalla es un encabezado (ya lo es en `DocumentDetailsContent`); el error del nombre se anuncia como en HU-10; nada de `maxLines = 1`.

### Textos nuevos (es + en)
`document_menu_edit` («Editar» / «Edit»), `edit_document_title` («Editar documento» / «Edit document»), `edit_document_error` («No se pudo guardar el cambio» / «The change couldn't be saved»). Icono nuevo `ic_edit.xml` (lápiz de Material, vector).

---

## 6. TDD y pruebas

RED primero, en commits separados (AGENTS.md regla 2), con `given …, when …, then …` y bloques `// Given`, `// When`, `// Then`, ejecutadas en la nube con `kotlinc` + JUnit:
- `:feature:library:domain`: `UpdateDocumentUseCase`: nombre vacío o en blanco → `EmptyName` sin llamar al repositorio; nombre con espacios → recortado; éxito; error de almacenamiento → `Storage`.
- `:feature:library:data` (DAO falso): `updateDocument` cambia nombre y categoría y deja `filePath`, `type` y `createdAt` intactos; sin fila → `NOT_FOUND`; fallo del DAO → error.
- `:feature:library:presentation` (Turbine): `LibraryViewModelTest`: «Editar» cierra el menú y emite `NavigateToEditDocument` (AC1). `EditDocumentViewModelTest`: carga nombre y categoría actuales (AC1); documento inexistente → `NavigateBack`; cambiar nombre/categoría y guardar llama al caso de uso y vuelve (AC2); nombre vacío → error y no guarda (AC3); fallo → `ShowError` y se conserva lo escrito; cerrar no guarda; doble guardado → una sola llamada.
- Kover: ≥ 80 % en `:feature:library:domain`, ≥ 70 % global. Konsist (`ArchitectureBoundaryTest`) y `KoinGraphVerificationTest` en la nube.
- Las API de Compose nuevas (`ic_edit`, `DropdownMenuItem` con dos elementos) ya están en uso en el proyecto; lo único nuevo (`file://` con Coil) se contrasta con el código fuente de Coil antes de fusionar (retro del sprint 6).
- QA (a) en `docs/pruebas/HU-14.md`: evidencia automática y casos manuales en PENDIENTE para la prueba conjunta de `sprint/07` (editar nombre, cambiar categoría, nombre vacío, cancelar, reabrir la app, PDF e imagen, TalkBack, español e inglés).

## 7. Riesgos

- **Choques con HU-13 y HU-16** (en paralelo): tocan `LibraryViewModel`, `LibraryUiAction`, `LibraryUiEffect`, `DocumentCard`/`DocumentMenu` y `strings.xml`. HU-16 también toca «Datos del documento» (chips de categorías). El segundo y el tercero en fusionarse traen `sprint/07` y resuelven.
- **Categoría borrada entre medias** (HU-17): el guardado fallaría por la clave foránea y se vería el aviso de error; no se pierde nada.

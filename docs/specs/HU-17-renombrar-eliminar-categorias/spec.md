# Feature Spec: HU-17 · Renombrar y eliminar categorías propias

- **Status**: `DRAFT` (pendiente de aprobación de Toms)
- **Slug**: `HU-17-renombrar-eliminar-categorias`
- **Historia**: HU-17 (épica EP-7, iniciativa INI-3) — `docs/historias/INI-3.md`
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY` (ADR-0002)
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`
- **Rama**: `HU-17-renombrar-eliminar-categorias` (sale de `sprint/07` en 9a6caa1, PR hacia `sprint/07`). Depende de HU-16 (ya fusionada): reutiliza su pantalla «Categorías» y su diálogo.
- **Diseño**: `docs/design/mockups/HU-17.html` (aprobado el 2026-12-09)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-compose-ui`, `compose-accessibility`, `android-error-handling`, `android-room`, `android-testing`
- **Last Updated**: `2026-12-09`

---

## 1. Problema y objetivos

El usuario se equivoca al escribir el nombre de una categoría suya, o ya no la quiere. Hoy no puede corregirla ni quitarla. HU-17 añade a cada fila de «Mis categorías» un menú ⋮ con «Renombrar» y «Eliminar». Las predefinidas no tienen menú.

### Criterios de aceptación (de HU-17) *(cada uno siembra pruebas RED)*
- [ ] AC1: Al renombrar una categoría propia, el nombre nuevo se ve en todas partes (Categorías, chips de la biblioteca, tarjetas, «Datos del documento») y sus documentos siguen en ella.
- [ ] AC2: Al eliminar una categoría propia con documentos y confirmar, la categoría desaparece y sus documentos pasan a «Otros».
- [ ] AC3: Una categoría predefinida no se puede renombrar ni eliminar (no tiene menú, y el dominio y la base lo rechazan igualmente).

### Decisiones de la spec (ambigüedades resueltas, avisa si no te encajan)
1. **Renombrar reutiliza el diálogo de HU-16** con título «Renombrar categoría», el nombre y el icono actuales y el botón «Guardar». Se puede cambiar también el icono (el mockup lo muestra y cuesta nada), pero la historia solo exige el nombre.
2. **Mismas validaciones que crear** (vacío, 30 caracteres, repetido sin mayúsculas ni tildes frente a las predefinidas y a las demás propias), con la misma `categoryNameKey` (HU-16: «ñ» cuenta como letra propia; si decides otra cosa, cambia en un solo sitio). La categoría que se renombra **no cuenta contra sí misma**: «hogar» → «Hogar» y guardar sin cambios son válidos.
3. **Eliminar pide confirmación** con el número de documentos: «¿Eliminar «Hogar»? Sus 2 documentos pasarán a «Otros».» (con 1: «Su documento pasará a «Otros».»; con 0: «No tiene documentos.»). El número se calcula en vivo con los documentos observados.
4. **Eliminar mueve y borra en dos pasos, sin transacción**: primero `UPDATE documents SET category_id = <«Otros»>`, después `DELETE` de la categoría. Si el segundo falla, los documentos ya están en «Otros» y la categoría sigue ahí: reintentar es seguro (idempotente) y no se pierde nada. Así evito una API de transacciones que no puedo compilar en la nube (lección de DEF-1/DEF-2).
5. **Filtro de la biblioteca**: si el filtro activo era la categoría eliminada, la biblioteca ya vuelve a «Todos» (regla de HU-12 en `LibraryViewModel`); solo se añade una prueba que lo fije.
6. **Menú**: botón ⋮ por fila y también pulsación larga en la fila (como dice el mockup). Estado del menú en `CategoriesUiState`, no en la vista.
7. **Sin snackbar de éxito**: la fila desaparece o cambia de nombre, y eso ya se ve. Solo hay snackbar si falla.

### Fuera de alcance (YAGNI)
- Renombrar o eliminar las predefinidas; deshacer la eliminación; mover los documentos a otra categoría distinta de «Otros»; reordenar categorías.
- Pruebas de interfaz Compose (sin dependencias nuevas): menú y diálogos se prueban a mano en la prueba conjunta de `sprint/07`.

---

## 2. Aprobaciones YELLOW necesarias

- [x] **Room: ninguna.** No hay columnas ni tablas nuevas: la base se queda en la versión 2 y no hay `3.json`. Solo se añaden consultas al `CategoryDao` (Room las valida al compilar; esa validación llega en tu compilación conjunta de `sprint/07`).
- [x] Dependencias, módulos, `build-logic`, manifiesto: **ninguno**. Por eso esta historia se fusiona sin compilación local previa (regla de la retro del sprint 5).

---

## 3. Contratos de `:domain`

```kotlin
interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    suspend fun createCategory(name: String, icon: CategoryIcon): Result<Category.Custom, DataError.Local>   // sin cambios

    /** Only own categories change; NOT_FOUND for a missing or predefined one. */
    suspend fun updateCategory(id: CategoryId, name: String, icon: CategoryIcon): Result<Category.Custom, DataError.Local>

    /** Moves its documents to «Otros» and then removes it; NOT_FOUND for a missing or predefined one. Safe to retry. */
    suspend fun deleteCategory(id: CategoryId): EmptyResult<DataError.Local>
}

sealed interface SaveCategoryError   // renombra CreateCategoryError: Blank, Duplicate, NotFound, Storage(DataError.Local)
sealed interface DeleteCategoryError { NotCustom; Storage(DataError.Local) }
```

| UseCase | Entrada | Salida | Responsabilidad |
| :--- | :--- | :--- | :--- |
| `UpdateCategoryUseCase` (nuevo) | `id`, `name`, `icon`, `reservedNames` | `Result<Category.Custom, SaveCategoryError>` | Misma validación que crear, excluyendo la propia categoría del duplicado; `NotFound` si no existe o es predefinida (AC1, AC3) |
| `DeleteCategoryUseCase` (nuevo) | `id` | `EmptyResult<DeleteCategoryError>` | `NotCustom` si no existe o es predefinida, sin llamar al repositorio; si no, delega (AC2, AC3) |
| `CreateCategoryUseCase` | — | `Result<…, SaveCategoryError>` | Solo cambia el tipo de error compartido. La validación de nombre se extrae a una función privada común con `UpdateCategoryUseCase` |

---

## 4. `:data`

- `CategoryDao`:
  - `@Query("UPDATE categories SET name = :name, icon_key = :iconKey WHERE id = :id AND predefined_key IS NULL") suspend fun updateCustom(...): Int`
  - `@Query("UPDATE documents SET category_id = (SELECT id FROM categories WHERE predefined_key = :otherKey) WHERE category_id = :id") suspend fun moveDocumentsToPredefined(id: Long, otherKey: String)`
  - `@Query("DELETE FROM categories WHERE id = :id AND predefined_key IS NULL") suspend fun deleteCustom(id: Long): Int`
- `RoomCategoryRepository.updateCategory`: `updateCustom` dentro de `safeLocalCall`; 0 filas → `NOT_FOUND`; si no, `Category.Custom` con los datos nuevos.
- `RoomCategoryRepository.deleteCategory`: `deleteCustom` solo se ejecuta si la categoría es propia; primero `moveDocumentsToPredefined(id, PredefinedCategory.OTHER.name)` y después `deleteCustom` (0 filas → `NOT_FOUND`). Para no mover documentos de una predefinida, el guard de «es propia» (`findCustom`: `SELECT COUNT(*) … WHERE id = :id AND predefined_key IS NULL`) va antes del `UPDATE`.
- La FK `RESTRICT` de `documents.category_id` queda como red de seguridad: si algún documento no se hubiera movido, el `DELETE` falla en vez de perderlo.
- Koin: `factoryOf(::UpdateCategoryUseCase)` y `factoryOf(::DeleteCategoryUseCase)`; `KoinGraphVerificationTest` los cubre.

---

## 5. `:presentation` (`screens/categories/`)

```kotlin
@Immutable data class CategoryRowUi(val id: Long, val label: UiText, @DrawableRes val icon: Int, val isCustom: Boolean = false)

@Immutable data class CategoriesUiState(
    val predefined: List<CategoryRowUi> = emptyList(),
    val custom: List<CategoryRowUi> = emptyList(),
    val dialog: CategoryDialogUi? = null,                 // antes createDialog
    val menuCategoryId: Long? = null,                     // fila con el menú abierto
    val pendingDeletion: PendingCategoryDeletionUi? = null,
)
@Immutable data class CategoryDialogUi(                   // antes CreateCategoryDialogUi
    val editingId: Long? = null,                          // null = crear, valor = renombrar
    val name: String = "", val icon: CategoryIcon = CategoryIcon.entries.first(),
    val error: UiText? = null, val isSaving: Boolean = false,
)
@Immutable data class PendingCategoryDeletionUi(val id: Long, val name: String, val documentCount: Int, val isDeleting: Boolean = false)
```

Acciones nuevas en `CategoriesUiAction` (una sola `onAction`, regla de lambdas v1.3.5): `OnCategoryMenuClick(id)`, `OnCategoryMenuDismiss`, `OnRenameClick(id)`, `OnDeleteClick(id)`, `OnDeleteConfirm`, `OnDeleteDismiss`. `OnCreateConfirm` pasa a `OnSaveConfirm` y `OnCreateDismiss` a `OnDialogDismiss` (sirven para crear y renombrar).

- `CategoriesViewModel(observeCategories, observeDocuments, createCategory, updateCategory, deleteCategory)`:
  - `OnRenameClick`: cierra el menú y abre el diálogo con `editingId`, el nombre y el icono actuales.
  - `OnSaveConfirm`: crea o renombra según `editingId`. Éxito → cierra; `Blank`/`Duplicate` → error bajo el campo; `Storage`/`NotFound` → `ShowError` y el diálogo sigue con lo escrito (`NotFound`: se cierra, la fila ya no existe).
  - `OnDeleteClick`: cierra el menú y fija `pendingDeletion` con el número de documentos de esa categoría. `OnDeleteConfirm`: éxito → cierra; fallo → `ShowError` y el aviso se queda para reintentar. Un segundo `OnDeleteConfirm` mientras borra se ignora.
  - Si la categoría deja de existir mientras el menú, el diálogo o el aviso están abiertos, se cierran (mismo criterio que la confirmación de borrado de documentos en `LibraryViewModel`). El recuento del aviso se actualiza si cambian los documentos.
- `components/`: `CategoryRow` gana el ⋮ (solo si `isCustom`) con `DropdownMenu` «Renombrar» / «Eliminar» y pulsación larga; `CategoryDialog` (antes `CreateCategoryDialog`, con título y botón según `editingId`); nuevo `DeleteCategoryDialog` (`AlertDialog`; «Eliminar» en color de error). Se verifican contra el código de androidx: `combinedClickable` (con `onLongClickLabel`), `DropdownMenu`/`DropdownMenuItem`, `AlertDialog`.
- `CategoriesState` no cambia (los nombres reservados siguen resolviéndose ahí). `CategoryDialog` recibe `state` + `onAction` (sin más de 3 lambdas).
- `mappers/`: `toRowUi()` rellena `isCustom`; el error compartido se mapea a los mismos textos.

### Accesibilidad (HU-7)
- ⋮ con `contentDescription` «Más opciones de Hogar» (el nombre de la categoría) y zona táctil de 48 dp. Pulsación larga con `onLongClickLabel` «Más opciones». «Eliminar» se distingue por texto, no solo por color. El error del diálogo se anuncia como en HU-16. Sin `maxLines = 1` en las filas.

### Textos nuevos (es + en)
`category_more_options` («Más opciones de %1$s» / «More options for %1$s»), `category_menu_rename` («Renombrar» / «Rename»), `category_menu_delete` («Eliminar» / «Delete»), `category_rename_title` («Renombrar categoría» / «Rename category»), `category_rename_confirm` («Guardar» / «Save»), `category_delete_title` («¿Eliminar «%1$s»?» / «Delete “%1$s”?»), `category_delete_message_none/one/many` («No tiene documentos.» / «Su documento pasará a «Otros».» / «Sus %1$d documentos pasarán a «Otros».» y su versión inglesa con «Other»), `category_rename_error` («No se pudo renombrar la categoría»), `category_delete_error` («No se pudo eliminar la categoría»). `action_cancel` ya existe.

---

## 6. TDD y pruebas

RED primero, en commits separados, con `given …, when …, then …` y `// Given`, `// When`, `// Then`, ejecutadas en la nube con `kotlinc` + JUnit (stubs regenerados, ver memoria cloud-jvm-tests):
- `:feature:library:domain` (`UpdateCategoryUseCaseTest`, `DeleteCategoryUseCaseTest`, `CreateCategoryUseCaseTest` adaptado): renombrar con nombre válido → guardada recortada; vacío → `Blank`; repetido con otra capitalización o tildes frente a otra propia o a `reservedNames` → `Duplicate`; mismo nombre con otra capitalización o sin cambios → válido; id inexistente o predefinida → `NotFound`; fallo de almacenamiento → `Storage`. Eliminar: propia → repositorio llamado; predefinida o inexistente → `NotCustom` sin llamar al repositorio; fallo → `Storage`.
- `:feature:library:data` (`RoomCategoryRepositoryTest`): `updateCategory` guarda nombre e icono y no toca la posición; sobre predefinida → `NOT_FOUND`; `deleteCategory` mueve los documentos a «Otros» y borra la categoría (AC2); sobre predefinida no mueve ni borra nada (AC3); fallo del `DELETE` tras mover deja los documentos en «Otros» y la categoría intacta; reintento posterior termina bien.
- `:feature:library:presentation` (Turbine): `CategoriesViewModelTest` con los casos de acciones y estados de arriba (menú solo en propias, renombrar abre el diálogo con los datos actuales, duplicado excluye la propia, aviso con 0/1/N documentos, doble confirmación, error conserva el aviso, categoría desaparecida cierra el diálogo). `LibraryViewModelTest`: filtro en una categoría que desaparece → vuelve a «Todos» (AC1/AC2 en la biblioteca).
- Konsist (`ArchitectureBoundaryTest` y políticas) en la nube. Kover ≥ 80 % en `:feature:library:domain`, ≥ 70 % global.
- API nuevas de Compose/androidx contrastadas con el código fuente de androidx antes de fusionar, con constancia en el PR (retro del sprint 6). Sin comentarios que expliquen lo obvio (retro del sprint 6).
- QA (a) en `docs/pruebas/HU-17.md` (un caso por criterio); casos manuales PENDIENTE para la prueba conjunta: renombrar y verlo en chips/tarjetas/«Datos del documento», renombrar solo en mayúsculas, nombre repetido, eliminar con 2 documentos (aparecen en «Otros»), eliminar con el filtro activo (vuelve a «Todos»), predefinidas sin menú, pulsación larga, es/en, TalkBack, modo oscuro.

## 7. Riesgos

- **Consultas SQL de Room** sin compilar en la nube: las valida tu compilación conjunta (si fallaran saldría como DEF, sin tocar el esquema).
- **Renombrar `CreateCategoryError` y `CreateCategoryDialogUi`** toca archivos de HU-16 ya fusionados; el cambio es mecánico y las pruebas de HU-16 se adaptan en el mismo commit RED.
- **Choques con otras historias**: HU-13 y HU-14 ya están en `sprint/07` o lo estarán; `screens/categories/` solo lo toca esta historia, salvo `strings.xml` (se integra `sprint/07` antes del PR).

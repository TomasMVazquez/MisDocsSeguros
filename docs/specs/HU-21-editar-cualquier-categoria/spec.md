# Feature Spec: HU-21 · Renombrar y eliminar cualquier categoría

- **Status**: `IMPLEMENTED` (spec aprobada por Toms el 2026-12-10: «Todo aprobado»)
- **Slug**: `HU-21-editar-cualquier-categoria`
- **Historia**: HU-21 (épica EP-7, iniciativa INI-3) — `docs/historias/INI-3.md`
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY` (ADR-0002)
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`
- **Rama**: `HU-21-editar-cualquier-categoria` (sale de `sprint/08` en 24363f7, PR hacia `sprint/08`). Depende de HU-16 y HU-17 (fusionadas).
- **Diseño**: `docs/design/mockups/HU-21.html` (aprobado el 2026-12-10)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-compose-ui`, `compose-accessibility`, `android-error-handling`, `android-room`, `android-testing`
- **Last Updated**: `2026-12-10`

---

## 1. Problema y objetivos

Hoy las predefinidas no se pueden renombrar ni eliminar, y «Categorías» las separa de «Mis categorías». HU-21 quita esa diferencia: una sola lista, y todas las filas tienen el menú ⋮ con «Renombrar» y «Eliminar».

### Criterios de aceptación (de HU-21) *(cada uno siembra pruebas RED)*
- [ ] AC1: Cualquier categoría, predefinida o propia, se puede renombrar o eliminar desde su menú, con las validaciones de HU-16 y HU-17.
- [ ] AC2: Si solo queda una categoría, no se puede eliminar y se explica que tiene que quedar al menos una.
- [ ] AC3: Al eliminar una categoría con documentos, sus documentos pasan a «Otros».
- [ ] AC4: «Otros» con documentos no se puede eliminar y se explica por qué; vacía, sí.
- [ ] AC5: Si «Otros» no existe y se elimina otra categoría con documentos, «Otros» se recrea automáticamente con esos documentos y el aviso lo dice.
- [ ] AC6: Una predefinida renombrada se ve con el nombre que se le puso, no con la traducción, al cambiar el idioma.

### Decisiones de Toms (2026-12-10, mensajes citados en el hilo)
Todas las categorías se pueden renombrar y eliminar, en una sola lista sin secciones. La última no se puede eliminar. Los documentos de una categoría eliminada pasan a «Otros». «Otros» con documentos no se puede eliminar. Si «Otros» no existe, se recrea al eliminar otra con documentos. Una «Otros» renombrada sigue recibiendo los documentos. Una predefinida renombrada deja de traducirse.

### Decisiones de la spec (ambigüedades resueltas; **avisa si alguna no te encaja**)
1. **Sin migración de Room.** `categories.name` y `icon_key` ya admiten nulos: una predefinida renombrada es la fila con `predefined_key` **y** `name` rellenos. «Otros» se identifica siempre por `predefined_key = 'OTHER'`, tenga el nombre que tenga. La base se queda en la versión 2 y no hay `3.json`.
2. **Renombrar una predefinida solo cambia el nombre.** El diálogo no muestra el selector de iconos (los iconos de las predefinidas no están en ese selector); la fila conserva su icono. Las propias siguen eligiendo nombre e icono como en HU-17.
3. **«Eliminar» desactivado con la explicación en el propio menú** cuando es la última categoría («Tiene que quedar al menos una categoría», del mockup) o es «Otros» con documentos («Tiene documentos: muévelos a otra categoría antes de eliminarla»). El texto explicativo es una línea no pulsable bajo el elemento, para que TalkBack la lea.
4. **Nombres repetidos**: se comparan (misma clave que HU-16, «ñ» propia) contra el nombre visible de las demás categorías: el nombre fijo de las renombradas y la traducción actual de las predefinidas sin renombrar. La categoría que se renombra no cuenta contra sí misma («Trabajo» → «trabajo» es válido).
5. **Aviso de eliminar**: «¿Eliminar «Hogar»?» con el destino con su nombre actual: «Sus 2 documentos pasarán a «Otros».» (1: «Su documento pasará a «Otros».»; 0: «No tiene documentos.»). Si «Otros» no existe y hay documentos: «Sus 2 documentos pasarán a «Otros», que se volverá a crear.»
6. **«Otros» recreada** va al final de la lista, con su nombre traducible (sin nombre fijo).
7. **Documento nuevo sin «Otros»**: «Datos del documento» preselecciona la primera categoría de la lista cuando «Otros» no existe (hoy quedaría sin categoría y no se podría guardar).
8. **Filtro de la biblioteca**: si el filtro activo es la categoría eliminada, vuelve a «Todos» (regla de HU-12, ya cubierta).
9. **Mover y borrar en pasos, sin transacción** (como HU-17): recrear «Otros» si hace falta, mover los documentos, borrar la categoría. Cada paso es seguro de reintentar. La FK `RESTRICT` de `documents.category_id` queda como red de seguridad: si algún documento no se moviera, el borrado falla en vez de perderlo.

### Fuera de alcance (YAGNI)
- Reordenar (HU-22); deshacer la eliminación; mover los documentos a otra categoría que no sea «Otros»; cambiar el icono de una predefinida; restaurar una predefinida a su nombre original.
- Pruebas de interfaz Compose (sin dependencias nuevas): menú y diálogos se prueban a mano en la prueba conjunta de `sprint/08`.

---

## 2. Aprobaciones YELLOW necesarias

- [x] **Room: ninguna** (decisión 1): sin columnas ni tablas nuevas, sin migración. Solo cambian consultas del `CategoryDao`/`DocumentDao`; Room las valida en la compilación conjunta de `sprint/08`.
- [x] Dependencias, módulos, `build-logic`, manifiesto: **ninguno**.

---

## 3. `:domain` (Kotlin puro)

```kotlin
sealed interface Category {
    data class Predefined(override val id: CategoryId, val type: PredefinedCategory, val renamedTo: String? = null) : Category
    data class Custom(...)   // sin cambios
}

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    suspend fun createCategory(name: String, icon: CategoryIcon): Result<Category.Custom, DataError.Local>   // sin cambios
    /** Renames any category; [icon] only applies to own ones. NOT_FOUND if it does not exist. */
    suspend fun updateCategory(id: CategoryId, name: String, icon: CategoryIcon): Result<Category, DataError.Local>
    /** Recreates «Otros» if the documents need it, moves them there and removes the category. Safe to retry. */
    suspend fun deleteCategory(id: CategoryId): EmptyResult<DataError.Local>
}

sealed interface SaveCategoryError   // sin cambios (Blank, Duplicate, NotFound, Storage)
sealed interface DeleteCategoryError { NotFound; LastCategory; OthersHasDocuments; Storage(DataError.Local) }   // NotCustom desaparece
```

| UseCase | Cambio |
| :--- | :--- |
| `CreateCategoryUseCase`, `UpdateCategoryUseCase` | `reservedNames: List<String>` pasa a `predefinedNames: Map<PredefinedCategory, String>` (la traducción actual, que el dominio no conoce). Los nombres tomados son: los de las propias, el `renamedTo` de las predefinidas renombradas y `predefinedNames[type]` de las que no. Renombrar excluye la propia categoría. `UpdateCategoryUseCase` ya no exige que sea propia |
| `DeleteCategoryUseCase(categoryRepository, documentRepository)` | `NotFound` si no existe; `LastCategory` si es la única; `OthersHasDocuments` si es la predefinida `OTHER` y tiene documentos; si no, delega y mapea el fallo a `Storage` |

---

## 4. `:data`

- `CategoryEntity`: sin cambios. `toDomainOrNull()`: predefinida con `name` → `Predefined(renamedTo = name)`.
- `CategoryDao`: `updateName(id, name)` y `updateNameAndIcon(id, name, iconKey)` (sustituyen a `updateCustom`); `deleteById(id)` (sustituye a `deleteCustom`); `findById` y `findPredefinedId` existentes.
- `DocumentDao`: `countInCategory(categoryId)` nuevo; `moveToCategory` existente.
- `RoomCategoryRepository.updateCategory`: `findById` (null → `NOT_FOUND`); predefinida → `updateName`, propia → `updateNameAndIcon`; devuelve la categoría resultante.
- `RoomCategoryRepository.deleteCategory`: `findById` (null → `NOT_FOUND`); cuenta los documentos; si hay y «Otros» no existe, la inserta (`predefined_key = 'OTHER'`, `name = null`, posición al final); mueve los documentos (si hay y la categoría no es «Otros») y borra la fila.
- Koin: sin cambios de registro salvo `DeleteCategoryUseCase` (ahora con dos repositorios); `KoinGraphVerificationTest` lo cubre.

---

## 5. `:presentation` (`screens/categories/`)

```kotlin
@Immutable data class CategoryRowUi(val id: Long, val label: UiText, @DrawableRes val icon: Int, val deleteBlockedReason: UiText? = null)

@Immutable data class CategoriesUiState(
    val categories: List<CategoryRowUi> = emptyList(),   // lista única (antes predefined + custom)
    val dialog: CategoryDialogUi? = null,
    val menuCategoryId: Long? = null,
    val pendingDeletion: PendingCategoryDeletionUi? = null,
)
@Immutable data class CategoryDialogUi(val editingId: Long? = null, val name: String = "", val icon: CategoryIcon = …, val canPickIcon: Boolean = true, val error: UiText? = null, val isSaving: Boolean = false)
@Immutable data class PendingCategoryDeletionUi(val id: Long, val name: String, val documentCount: Int, val destinationName: UiText, val recreatesDestination: Boolean, val isDeleting: Boolean = false)
```

- `CategoriesViewModel`: el menú, el diálogo y el aviso valen para cualquier categoría (ya no solo `Custom`). `deleteBlockedReason` se calcula con la lista y los documentos observados (última categoría u «Otros» con documentos); `OnDeleteClick` sobre una bloqueada se ignora. `OnRenameClick` abre el diálogo con el nombre visible actual (`label` resuelto en `CategoriesState`) y `canPickIcon = false` si es predefinida.
- `CategoriesState.predefinedNames()` devuelve `Map<PredefinedCategory, String>`; `OnPredefinedNamesResolved` lleva ese mapa. Context y Locale siguen dentro del `rememberCategoriesState` (regla de Toms).
- `Category.label()`: `Predefined` con `renamedTo` → `DynamicString(renamedTo)`; sin él, la traducción (AC6).
- `components/`: `CategoriesList` pierde la cabecera «Mis categorías» y el texto «aún no tienes»; una sola `items(state.categories)`. `CategoryRow` siempre con ⋮ y pulsación larga. `CategoryMenu` recibe `deleteBlockedReason`: «Eliminar» con `enabled = false` y, bajo él, el texto de la razón. `CategoryDialog` oculta `CategoryIconGrid` si `!canPickIcon`. `DeleteCategoryDialog` usa `destinationName` y `recreatesDestination`.
- `DocumentDetailsUiMapper.defaultCategoryId()`: «Otros» y, si no existe, la primera categoría (decisión 7).
- Se verifican contra androidx antes de fusionar: `DropdownMenuItem(enabled = …)`, `MenuDefaults.itemColors` con colores de deshabilitado y la forma de poner el texto explicativo (se mira si la versión de Material 3 del BOM 2026.12.00 trae `supportingText`; si no, una segunda fila no pulsable dentro del menú).

### Accesibilidad (HU-7)
- ⋮ con `contentDescription` «Más opciones de <nombre>», 48 dp. El motivo de «Eliminar» desactivado es texto visible y legible por TalkBack, no solo color atenuado. El error del diálogo se anuncia como en HU-16.

### Textos nuevos (es + en)
`category_delete_blocked_last` («Tiene que quedar al menos una categoría» / «At least one category must remain»), `category_delete_blocked_other_with_documents` («Tiene documentos: muévelos a otra categoría antes de eliminarla» / «It has documents: move them to another category before deleting it»), `category_delete_message_recreate` («Sus %1$d documentos pasarán a «%2$s», que se volverá a crear.» y variante de 1 documento / inglés equivalente). Se adaptan `category_delete_message_one/many` para que lleven el nombre del destino (`%2$s`). Se eliminan `categories_mine` y `categories_none_yet` si dejan de usarse.

---

## 6. TDD y pruebas

RED primero, en commits separados, con `given …, when …, then …` y `// Given`, `// When`, `// Then`, ejecutadas en la nube (módulo a módulo, retro del sprint 7):
- `:feature:library:domain`: renombrar una predefinida (válido, vacío, repetido contra propia / predefinida sin renombrar / renombrada, mismo nombre con otra capitalización, id inexistente); `DeleteCategoryUseCaseTest`: última → `LastCategory`; «Otros» con documentos → `OthersHasDocuments`; «Otros» vacía → delega; «Otros» renombrada con documentos → `OthersHasDocuments`; categoría con documentos → delega; inexistente → `NotFound`; fallo → `Storage`.
- `:feature:library:data` (`RoomCategoryRepositoryTest`, dobles de las dos tablas): `updateCategory` sobre predefinida guarda solo el nombre y conserva icono y posición; sobre inexistente → `NOT_FOUND`; el mapper muestra `renamedTo`; `deleteCategory` con documentos y «Otros» existente los mueve; sin «Otros» la recrea al final y mueve; con 0 documentos no la recrea; «Otros» vacía se borra; fallo tras recrear/mover deja los datos y el reintento termina bien.
- `:feature:library:presentation` (Turbine): `CategoriesViewModelTest`: lista única; menú y renombrar sobre predefinida (sin selector de icono, nombre visible actual); razón de bloqueo en la última y en «Otros» con documentos; `OnDeleteClick` bloqueado se ignora; aviso con destino «Otros»/renombrada, con 0/1/N documentos y con recreación; doble confirmación; error conserva el aviso. `CategoryLabelsTest`: `renamedTo` gana a la traducción. `DocumentDetailsViewModelTest`: sin «Otros» preselecciona la primera.
- Konsist (arquitectura y políticas) en la nube; Kover ≥ 80 % dominio, ≥ 70 % global.
- API nuevas de Compose contrastadas con el código de androidx antes de fusionar, con constancia en el PR (retro del sprint 6). Sin comentarios que expliquen lo obvio.
- QA (a) en `docs/pruebas/HU-21.md` (un caso por criterio). Manuales PENDIENTE para la prueba conjunta: renombrar una predefinida y cambiar el idioma; eliminar una predefinida con documentos; eliminar «Otros» con y sin documentos; recrear «Otros» y verla al final; «Otros» renombrada que sigue recibiendo; última categoría; nuevo documento sin «Otros»; TalkBack; modo oscuro.

## 7. Riesgos

- **SQL de Room sin compilar en la nube**: lo valida la compilación conjunta (un fallo sería un DEF, sin tocar el esquema).
- **`defaultCategoryId`, `Category.label()` y `CategoriesUiState` cambian** y los usan otras pantallas: se adaptan sus pruebas en el mismo commit RED.
- **Choque con HU-20** (`strings.xml`, «Datos del documento»): el segundo en fusionar integra `sprint/08`.
- **HU-22** parte de la lista única (`state.categories`) de esta historia.

# Feature Spec: HU-16 · Crear una categoría propia

- **Status**: `APPROVED` (aprobada por Toms el 2026-12-09, incluida la migración de Room 1→2)
- **Slug**: `HU-16-crear-categoria-propia`
- **Historia**: HU-16 (épica EP-7, iniciativa INI-3) — `docs/historias/INI-3.md`
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY` (ADR-0002)
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`, `:app` (solo el cableado de navegación)
- **Rama**: `HU-16-crear-categoria-propia` (sale de `sprint/07` en f1cd9bb, PR hacia `sprint/07`). En paralelo con HU-13 y HU-14. HU-17 sigue después y reutiliza esta pantalla.
- **Diseño**: `docs/design/mockups/HU-16.html` (aprobado el 2026-12-09)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-compose-ui`, `compose-accessibility`, `android-error-handling`, `android-di-koin`, `android-room`, `android-testing`
- **Last Updated**: `2026-12-09`

---

## 1. Problema y objetivos

Hoy solo hay cinco categorías fijas. HU-16 añade la pantalla «Categorías» (abierta desde un ⋮ en la barra de la biblioteca) donde el usuario ve las predefinidas y las suyas, y crea categorías nuevas con nombre y uno de 12 iconos.

### Criterios de aceptación (de HU-16) *(cada uno siembra pruebas RED)*
- [ ] AC1: «Categorías» muestra las predefinidas, las propias («Mis categorías») y el botón «Crear categoría».
- [ ] AC2: Con un nombre y un icono, al guardar la categoría aparece en «Categorías», en los chips de la biblioteca y en «Datos del documento».
- [ ] AC3: Con el nombre vacío, o ya existente sin distinguir mayúsculas ni tildes (también frente a las predefinidas en el idioma actual), no se guarda y se explica el motivo.
- [ ] AC4: Al cambiar el idioma del móvil, las predefinidas se ven en el idioma nuevo y las propias tal como se escribieron.

### Decisiones de la spec (ambigüedades resueltas, avisa si no te encajan)
1. **«Crear» siempre activo** (salvo mientras guarda): el nombre vacío o repetido se valida al tocar «Crear» y el motivo sale bajo el campo (el criterio dice «cuando intento guardar»). El mockup atenúa «Crear» en el estado de error; aquí se deja activo para poder reintentar (el error se borra al escribir).
2. **Nombre**: se recorta (trim), máximo 30 caracteres (el campo no deja escribir más).
3. **Comparación**: minúsculas + sin tildes (`java.text.Normalizer` NFD, quitando marcas) sobre el nombre recortado. La «ñ» no se normaliza: «Año» y «Ano» son nombres distintos.
4. **Predefinidas frente al duplicado**: sus nombres dependen del idioma (recursos), que el dominio no ve. El `State` de la pantalla (donde viven `Context`/`Locale`, regla de Toms) los resuelve y los envía al ViewModel; el caso de uso los recibe como `reservedNames`.
5. **Posición**: la nueva categoría va al final (`MAX(position)+1`), así que sale después de las predefinidas y en orden de creación en la pantalla, los chips y «Datos del documento».
6. **Iconos**: se añaden 12 iconos de categoría propia más 5 para las predefinidas (la pantalla las muestra con icono) como vectores `ic_category_*.xml` copiados de Material Symbols (sin dependencia nueva; la app ya usa vectores propios).

### Fuera de alcance (YAGNI)
- Renombrar y eliminar (HU-17); aquí no hay ⋮ por fila.
- Elegir icono para las predefinidas, colores, orden manual, categorías con subcategorías.
- Pruebas de interfaz Compose (dependencias nuevas): el diálogo y la pantalla se prueban a mano en la prueba conjunta de `sprint/07`.
- Índice único en la base para el nombre: un solo usuario y un solo hilo de escritura; la comprobación está en el caso de uso.

---

## 2. Aprobaciones YELLOW necesarias

- [x] **Room (aprobado por Toms el 2026-12-09)**: `LibraryDatabase` pasa de la versión 1 a la 2 y `CategoryEntity` gana la columna `icon_key TEXT` (nullable). Migración `MIGRATION_1_2`: `ALTER TABLE categories ADD COLUMN icon_key TEXT`. Las predefinidas se quedan con `NULL`. `exportSchema = true`: el `2.json` solo lo genera tu compilación local; **debes hacer `./gradlew assembleDebug` (o `testDebugUnitTest`) y commitear `feature/library/data/schemas/.../2.json` antes de fusionar** (excepción de la retro del sprint 5). Instalar encima de una versión anterior con documentos es el caso manual de la migración.
- [x] Dependencias, módulos, `build-logic`, manifiesto: **ninguno**.

---

## 3. Contratos de `:domain`

```kotlin
enum class CategoryIcon { HOME, PETS, TRAVEL, EDUCATION, BANK, DOCUMENT, RECEIPT, CARD, CLINIC, KEY, CAMERA, STAR } // orden = el de la cuadrícula

sealed interface Category {
    data class Predefined(…)            // sin cambios
    data class Custom(override val id: CategoryId, val name: String, val icon: CategoryIcon) : Category
}

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>
    /** Appends the category after every existing one. */
    suspend fun createCategory(name: String, icon: CategoryIcon): Result<Category.Custom, DataError.Local>
}

sealed interface CreateCategoryError { Blank; Duplicate; data class Storage(val error: DataError.Local) }
```

| UseCase | Entrada | Salida | Responsabilidad |
| :--- | :--- | :--- | :--- |
| `CreateCategoryUseCase` | `name`, `icon`, `reservedNames: List<String>` | `Result<Category.Custom, CreateCategoryError>` | Recorta, rechaza vacío (`Blank`) y repetido frente a `reservedNames` + nombres de las propias (`Duplicate`), y delega en el repositorio (AC2, AC3) |

La normalización (trim + minúsculas + sin tildes) es una función pura en `:domain` (`CategoryName.kt`).

---

## 4. `:data`

- `CategoryEntity`: `@ColumnInfo(name = "icon_key") val iconKey: String?`. El comentario del KDoc (`name` reservado a HU-16) se actualiza.
- `CategoryDao`: `@Insert suspend fun insert(category: CategoryEntity): Long` y `@Query("SELECT COALESCE(MAX(position), -1) FROM categories") suspend fun lastPosition(): Int`.
- `LibraryDatabase`: `version = 2`, `.addMigrations(MIGRATION_1_2)` (archivo `local/Migrations.kt`).
- `LibraryMappers`: `CategoryEntity.toDomainOrNull()` devuelve `Category.Custom` cuando `predefinedKey == null`, hay `name` y un `iconKey` válido; si no, `null` (fila ignorada como hasta ahora). Mapa de vuelta `CategoryIcon.name` ↔ `icon_key`.
- `RoomCategoryRepository.createCategory`: `lastPosition()` + `insert` dentro de `safeLocalCall`; fallo → `DataError.Local`.
- Koin: `factoryOf(::CreateCategoryUseCase)` en `libraryPresentationModule`; `KoinGraphVerificationTest` lo cubre.

---

## 5. `:presentation`

### Pantalla nueva `screens/categories/` (extensible por HU-17)
- `interactions/`: `CategoriesUiState`, `CategoriesUiAction`, `CategoriesUiEffect`, `OnCategoriesNavigation`, `CategoryRowUi(id, label: UiText, icon: @DrawableRes Int, isCustom)`.
```kotlin
@Immutable data class CategoriesUiState(
    val predefined: List<CategoryRowUi> = emptyList(),
    val custom: List<CategoryRowUi> = emptyList(),
    val createDialog: CreateCategoryDialogUi? = null,   // null = cerrado
)
@Immutable data class CreateCategoryDialogUi(
    val name: String = "", val icon: CategoryIcon = CategoryIcon.HOME,
    val error: UiText? = null, val isSaving: Boolean = false,
)
sealed interface CategoriesUiAction {
    data object OnBackClick; data object OnCreateClick; data object OnCreateDismiss; data object OnCreateConfirm
    data class OnNameChanged(val value: String); data class OnIconSelected(val icon: CategoryIcon)
    data class OnPredefinedNamesResolved(val names: List<String>)   // lo envía la Screen desde el State
}
sealed interface CategoriesUiEffect { data class ShowError(val message: UiText) }
```
- `CategoriesViewModel(observeCategories, createCategory)`: combina `ObserveCategoriesUseCase` con el estado local del diálogo. `OnCreateConfirm` llama a `CreateCategoryUseCase(name, icon, predefinedNames)`: éxito → cierra el diálogo (la fila aparece por el flujo de Room); `Blank`/`Duplicate` → `error` bajo el campo; `Storage` → `ShowError` y el diálogo sigue abierto con lo escrito. Escribir limpia el error. Un segundo `OnCreateConfirm` mientras guarda se ignora.
- `CategoriesState.kt` + `rememberCategoriesState(context, snackbarHostState…)`: resuelve con `Context` los nombres de las predefinidas (`PredefinedCategory.entries.map { context.getString(…) }`, clave del `remember` = configuración/idioma) y muestra el snackbar; `CategoriesScreen` los envía con `OnPredefinedNamesResolved` en un `LaunchedEffect`. `Context`/`Locale` no se leen en la Screen.
- `components/`: `CategoryRow`, `CategoriesList` (secciones, «Aún no has creado ninguna.»), `CreateCategoryDialog` (`AlertDialog`, campo con `maxLength` 30, `supportingText` de error), `CategoryIconGrid` (12 iconos, seleccionado con `primaryContainer`, `selectable` con rol `RadioButton`). `CategoriesContent` recibe `state` + `onAction`; botón flotante extendido «Crear categoría».
- `model/CategoryLabels.kt`: `Category.label()` devuelve `UiText.DynamicString(name)` para `Custom`; nuevo `Category.iconRes()`.

### Cambios en pantallas existentes
- **Biblioteca**: la `TopAppBar` gana un `IconButton` ⋮ con un `DropdownMenu` de un elemento «Categorías» (`LibraryUiAction.OnCategoriesClick` → `OnLibraryNavigation.OnOpenCategories`). Estado del menú en `LibraryUiState`. Choca con la lupa de HU-13 (misma barra): el segundo en fusionarse integra `sprint/07`.
- **Navegación**: `CategoriesKey` (`navigation/`), `libraryEntries(onOpenCategories, …)` y `AppNavigationHost` (la `LibraryKey` se mantiene debajo; atrás vuelve a la biblioteca).
- **Chips de la biblioteca y «Datos del documento»**: sin cambios de lógica; ya leen `ObserveCategoriesUseCase` y `label()`, así que muestran las propias (AC2). Un filtro seleccionado sigue sin cambios.
- Iconos de las predefinidas: `PredefinedCategory.iconRes()` (carné, maletín, coche, cruz, carpeta).

### Accesibilidad (HU-7)
- El ⋮ de la barra reutiliza «Más opciones» (`document_card_more_options_action`). Cada icono de la cuadrícula tiene `contentDescription` (p. ej. «Casa») y estado seleccionado anunciado. Zonas táctiles de 48 dp. El error se anuncia (`liveRegion`) y el diálogo recibe el foco como cualquier `AlertDialog` (sin `FocusRequester` propio: no se puede probar en la nube y un fallo sería un cierre de la app). Sin `maxLines = 1` en las filas.

### Textos nuevos (es + en)
`library_menu_categories` («Categorías» / «Categories»), `categories_title`, `categories_mine` («Mis categorías» / «My categories»), `categories_none_yet`, `categories_create`, `category_create_title` («Nueva categoría»), `category_name_label` («Nombre»), `category_icon_label` («Icono»), `category_create_confirm` («Crear»), `category_name_required` («El nombre es obligatorio»), `category_name_duplicate` («Ya existe una categoría con ese nombre»), `category_create_error` («No se pudo crear la categoría»), 12 × `category_icon_<nombre>` (descripciones). `action_cancel` ya existe (HU-15).

---

## 6. TDD y pruebas

RED primero, en commits separados, con `given …, when …, then …` y `// Given`, `// When`, `// Then`, ejecutadas en la nube con `kotlinc` + JUnit (regenerando los stubs, ver memoria cloud-jvm-tests):
- `:feature:library:domain` (`CreateCategoryUseCaseTest`): nombre válido → creada con la posición al final; vacío o solo espacios → `Blank`; repetido con otra capitalización y tildes («Salud», «SALÚD») frente a una propia y frente a `reservedNames` → `Duplicate`; el nombre se guarda recortado; fallo de almacenamiento → `Storage`. `CategoryNameTest` para la normalización.
- `:feature:library:data` (`RoomCategoryRepositoryTest`, `LibraryMappersTest`): fila propia con icono → `Custom`; sin icono válido → ignorada; `createCategory` guarda al final con su icono; fallo del DAO → error.
- `:feature:library:presentation` (Turbine, `CategoriesViewModelTest`): filas de predefinidas y propias (AC1); crear abre/cierra el diálogo; éxito cierra y la fila aparece (AC2); vacío y repetido muestran el motivo y no cierran (AC3); error de almacenamiento → `ShowError` conservando lo escrito; doble confirmación → una sola llamada. `LibraryViewModelTest`: menú ⋮ → `NavigateToCategories`.
- Konsist (`ArchitectureBoundaryTest`) en la nube: límites de parámetros y de lambdas v1.3.5.
- Kover: ≥ 80 % en `:feature:library:domain`, ≥ 70 % global.
- AC4 (idioma): la parte de recursos se comprueba a mano; la propia es `DynamicString` (prueba de `label()` sin Android no es posible, `UiText` JVM stub).
- Verificación de APIs (retro del sprint 6): todo API de Compose/androidx nuevo (`ExposedDropdownMenu`/`DropdownMenu` en `TopAppBar.actions`, `ExtendedFloatingActionButton`, `OutlinedTextField.supportingText`, `Modifier.selectable`, `LiveRegionMode`, `FlowRow`/`LazyVerticalGrid`) se contrasta con el código fuente de androidx antes de fusionar y se deja constancia en el PR.
- QA (a) en `docs/pruebas/HU-16.md`: evidencia automática; casos manuales PENDIENTE para la prueba conjunta de `sprint/07` (crear, vacío, repetido con tildes y frente a «Salud», chips y «Datos del documento», idioma es/en, TalkBack, actualizar encima de una instalación anterior con documentos).

## 7. Riesgos

- **Migración de Room**: sin compilación local no hay `2.json`; por eso la compilación local de Toms es previa al merge.
- **Choques con HU-13/HU-14** en `LibraryContent`, `LibraryViewModel`, `LibraryUiState`, `LibraryUiAction`, `strings.xml` y `DocumentDetails*`: el segundo y el tercero en fusionarse traen `sprint/07`.
- **Iconos**: los vectores se copian de Material Symbols (Apache 2.0); si no se pudieran descargar desde la nube, se dibujan con rutas propias y se avisa.

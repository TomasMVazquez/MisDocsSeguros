# Feature Spec: HU-10 · Importar una foto de la galería

- **Status**: `IN_PROGRESS` (aprobada por Toms el 2026-12-08: «apruebo», con los 4 puntos YELLOW de §2; código completo y compilación local en verde en b4ca8e5; correcciones de la revisión en curso, ver `review.md`)
- **Slug**: `HU-10-importar-galeria`
- **Historia**: HU-10 (épica EP-6, iniciativa INI-3) — `docs/historias/INI-3.md`
- **Target Modules**: `:feature:library:domain` (nuevo), `:feature:library:data` (nuevo), `:feature:library:presentation`, `:app` (cableado)
- **Rama**: `HU-10-importar-foto-galeria` (sale de `sprint/05`, PR hacia `sprint/05`)
- **Diseño**: `docs/design/mockups/HU-10.html` (aprobado) y «Biblioteca con documentos» de `docs/design/preview.html` (aprobado)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-navigation`, `android-compose-ui`, `compose-accessibility`, `android-error-handling`, `android-di-koin`, `local-first-sync` (solo la parte de Room), `dependency-management`, `android-testing` (AGENTS.md §6)
- **Last Updated**: `2026-12-08`

---

## 1. Problema y objetivos

La biblioteca está vacía y no hay forma de añadir nada. HU-10 crea la primera base real de la biblioteca: la base de datos local, el almacén de archivos, la tarjeta del documento y el primer flujo para añadir un documento (una foto de la galería). HU-11 (Archivos) y HU-18 (visor) se apoyan en todo esto y por eso van después, en paralelo.

### Criterios de aceptación (de HU-10) *(cada uno siembra pruebas RED)*
- [ ] AC1: Biblioteca → «Añadir» → «Importar de la galería» abre el selector de fotos del sistema, sin pedir permisos.
- [ ] AC2: Tras elegir una foto, «Datos del documento» muestra la miniatura, un nombre propuesto editable («Documento» + fecha) y las categorías predefinidas (Identidad, Trabajo, Vehículo, Salud, Otros), con «Otros» marcada.
- [ ] AC3: «Guardar» vuelve a la biblioteca y el documento aparece el primero, con miniatura, nombre, categoría y la fecha de hoy.
- [ ] AC4: Con el nombre vacío (o solo espacios), «Guardar» no guarda y se indica que el nombre es obligatorio.
- [ ] AC5: Si cierro el selector sin elegir o salgo de «Datos del documento», no se guarda nada.
- [ ] AC6: Sin espacio o con la foto ilegible, se muestra un error, no queda ningún archivo a medias y se puede reintentar sin perder lo escrito.
- [ ] AC7: Tras cerrar y abrir la app, los documentos siguen ahí, del más reciente al más antiguo.

### Fuera de alcance (YAGNI)
- Importar de Archivos y PDF (HU-11), visor (HU-18), chips de filtro (HU-12), búsqueda (HU-13), editar y eliminar (HU-14, HU-15), categorías propias (HU-16, HU-17).
- Opción «Escanear» en la hoja «Añadir» (INI-4).
- Cifrado de la base de datos y de los archivos: llega con INI-2 (decisión de Toms, 2026-12-08). La base es Room sin SQLCipher y los archivos van al almacenamiento interno privado (`filesDir`), que ya está excluido de copias de seguridad (ADR-0007).
- Varias fotos en una importación: una foto = un documento.
- Pruebas de interfaz Compose (Robolectric o instrumentadas): dependencias nuevas, fuera de esta historia (igual que en HU-7).

---

## 2. Aprobaciones YELLOW necesarias

- [x] **Módulos nuevos**: `:feature:library:domain` (plugin `convention.kotlin.domain`) y `:feature:library:data` (`convention.android.feature.data` + `convention.android.room`). Cambios en `settings.gradle.kts`, `app/build.gradle.kts` (dependencias y agregación de Kover) y `feature/library/presentation/build.gradle.kts` (dependencia de su `domain` y `androidx-activity-compose`, que ya está en el catálogo).
- [x] **Dependencia nueva**: Coil 3 (`io.coil-kt.coil3:coil-compose` 3.7.0, la última estable en Maven Central el 2026-12-08), solo para mostrar imágenes locales: tamaño reducido para la miniatura, orientación EXIF correcta y caché en memoria. **Sin** su módulo de red (`coil-network-*`), así que no añade nada contra ADR-0002 y `ThirdPartySdkPolicyTest` sigue en verde. HU-18 lo reutiliza en el visor. Alternativa sin dependencia: generar miniaturas propias con `BitmapFactory` + `ExifInterface` (otra dependencia, `androidx.exifinterface`) y cargarlas a mano; más código y más riesgo de imágenes giradas o de falta de memoria.
- [x] **Room**: primera base de datos, `LibraryDatabase` versión 1, con el esquema exportado a `feature/library/data/schemas/` (se versiona). Room 2.8.5 ya está aprobado en el catálogo (HU-1).
- [x] **Manifiesto**: ninguno. El selector de fotos (`PickVisualMedia`) no necesita permisos; en Android 10 o anterior abre el selector de documentos del sistema.

---

## 3. Contratos de `:domain` (`:feature:library:domain`, Kotlin puro)

### Modelos
```kotlin
@JvmInline value class DocumentId(val value: String)      // UUID generado en :data
@JvmInline value class CategoryId(val value: Long)

enum class PredefinedCategory { IDENTITY, WORK, VEHICLE, HEALTH, OTHER }

sealed interface Category {
    val id: CategoryId
    data class Predefined(override val id: CategoryId, val type: PredefinedCategory) : Category
    // HU-16 añade Custom(id, name)
}

enum class DocumentType { IMAGE }                        // HU-11 añade PDF

data class Document(
    val id: DocumentId,
    val name: String,
    val categoryId: CategoryId,
    val type: DocumentType,
    val filePath: String,                                 // relativa a filesDir
    val createdAt: kotlin.time.Instant,
)

/** Dirección de la foto elegida (content URI), sin tipos de Android. */
@JvmInline value class ImportSource(val uri: String)
```

### Errores
```kotlin
sealed interface ImportDocumentError : Error {
    data object EmptyName : ImportDocumentError
    data class Storage(val error: DataError.Local) : ImportDocumentError
}
```
`DISK_FULL` se distingue para el mensaje «No hay espacio suficiente»; `NOT_FOUND`, `PERMISSION_DENIED` y `CORRUPTED` (foto ilegible o permiso del selector perdido) usan «No se puede leer la foto».

### Repositorios (ISP: lectura y escritura separadas)
```kotlin
interface DocumentRepository {
    fun observeDocuments(): Flow<List<Document>>          // ordenados por createdAt descendente
    suspend fun importDocument(source: ImportSource, name: String, categoryId: CategoryId):
        Result<Document, DataError.Local>
}
interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>         // en el orden predefinido
}
```

### UseCases
| UseCase | Entrada | Salida | Responsabilidad |
| :--- | :--- | :--- | :--- |
| `ObserveDocumentsUseCase` | — | `Flow<List<Document>>` | Lista de la biblioteca |
| `ObserveCategoriesUseCase` | — | `Flow<List<Category>>` | Categorías para «Datos del documento» y la tarjeta |
| `ImportDocumentUseCase` | `ImportSource`, `name`, `CategoryId` | `Result<Document, ImportDocumentError>` | Recorta el nombre, rechaza vacío sin tocar el almacenamiento, delega en el repositorio y envuelve el error |

---

## 4. `:data` (`:feature:library:data`)

### Room (`LibraryDatabase` v1)
- `categories`: `id` (PK autogenerada), `predefined_key` (texto, nullable: `IDENTITY`…`OTHER`), `name` (texto, nullable; para las propias de HU-16), `position`. Se siembran las 5 predefinidas en `onCreate`. Las columnas para HU-16 se crean ya para evitar una migración de esquema dentro de la misma iniciativa.
- `documents`: `id` (texto, PK), `name`, `category_id` (FK → `categories.id`, `RESTRICT`), `type` (texto), `file_path`, `created_at` (epoch ms). Índices en `category_id` y `created_at`.
- `DocumentDao` y `CategoryDao`: interfaces con `Flow` para lecturas y `suspend` para escrituras.

### Archivos
- Destino: `filesDir/documents/<uuid>.<ext>` (`jpg`, `png`, `webp`, `heic`… según el tipo MIME del selector; si no se sabe, `img`).
- `DocumentSourceReader` (interfaz en `:data`; implementación con `ContentResolver`) da el tamaño y el flujo de bytes de la URI, para poder probar el repositorio en la JVM sin Android.
- Antes de copiar se comprueba el espacio libre (`filesDir.usableSpace` frente al tamaño + 10 % de margen) → `DISK_FULL` sin escribir nada.
- Orden de importación: copiar a `documents/<uuid>.<ext>.part` → renombrar a definitivo → insertar la fila. Si falla la copia o la inserción, se borra lo escrito (AC6: nada a medias). Todo dentro de `safeLocalCall` y en `dispatchers.io`.
- `FileStorage` (`:core:data`) gana `copyFrom(input, relativePath)` (streaming, para no cargar fotos grandes en memoria) y `move`. Reutiliza su protección contra rutas fuera de la raíz.

### Remoto, outbox y conflictos
- No aplica (ADR-0002: sin red ni sincronización).

### Koin
- `libraryDataModule`: `LibraryDatabase` (`Room.databaseBuilder(..., "library.db")`), los DAO, `ContentResolverSourceReader`, `RoomDocumentRepository`, `RoomCategoryRepository`; se añade a `appModules` y `KoinGraphVerificationTest` lo cubre.
- `libraryPresentationModule`: los 3 UseCases (`factoryOf`) y los 2 ViewModels (`viewModelOf`).

---

## 5. `:presentation` (MVI-Lite)

### Navegación 3
- `LibraryKey` (existe) y nuevo `@Serializable data class DocumentDetailsKey(val sourceUri: String) : NavKey`.
- Biblioteca → selector de fotos (`rememberLauncherForActivityResult(PickVisualMedia(ImageOnly))`) → con URI: `push(DocumentDetailsKey)`; sin URI: nada (AC5).
- «Datos del documento» → guardado OK o cerrar/atrás: `pop` (AC3, AC5).

### Biblioteca
```kotlin
@Immutable data class LibraryUiState(
    val isLoading: Boolean = true,
    val documents: List<DocumentCardUi> = emptyList(),   // vacío → EmptyState con «Añadir documento»
    val isAddSheetVisible: Boolean = false,
)
data class DocumentCardUi(val id: String, val name: String, val categoryLabel: UiText, val createdAt: Instant, val filePath: String)
sealed interface LibraryUiAction { OnAddClick; OnAddSheetDismiss; OnImportFromGalleryClick; OnPhotoPicked(uri: String?) }
sealed interface LibraryUiEffect { LaunchPhotoPicker; NavigateToDocumentDetails(sourceUri: String) }
```
- *Desviación anotada en la revisión (M2, aprobada por Toms el 2026-12-08: «aprobado»):* la tarjeta recibe `createdAt: Instant` y la pantalla le da formato con el idioma del sistema, porque el ViewModel no conoce el locale. El resultado del selector vuelve al ViewModel (`OnPhotoPicked`), que decide si navega (`NavigateToDocumentDetails`) o no hace nada (AC5), en vez de que la pantalla navegue sola.
- `LibraryRoute` + `LibraryScreen(state, onAction)`, como se acordó en la retro del sprint 3. El FAB «+» y el botón «Añadir documento» del estado vacío abren la hoja «Añadir» (`ModalBottomSheet`) con una sola opción, «Importar de la galería» (HU-11 añade «Importar de archivos»).
- Tarjeta: miniatura con Coil (`AsyncImage`, archivo local, tamaño de la miniatura), nombre, «Categoría · 8 dic 2026» (fecha corta en el idioma del sistema). Sin chips (HU-12).

### Datos del documento
```kotlin
@Immutable data class DocumentDetailsUiState(
    val sourceUri: String,
    val name: String?,                    // null hasta recibir el propuesto: «Documento 8 dic 2026»
    val nameError: UiText? = null,
    val categories: List<CategoryChipUi> = emptyList(),
    val selectedCategoryId: Long? = null, // OTHER al cargar
    val isSaving: Boolean = false,
)
sealed interface DocumentDetailsUiAction { OnNameSuggested(String); OnNameChange(String); OnCategoryClick(Long); OnSaveClick; OnCloseClick }
sealed interface DocumentDetailsUiEffect { NavigateBack; ShowError(message: UiText) }  // snackbar con «Reintentar»
```
- *Desviación anotada en la revisión (M2, aprobada por Toms el 2026-12-08: «aprobado»):* el nombre propuesto necesita recursos de texto y la fecha de hoy, así que la pantalla lo envía una vez con `OnNameSuggested` y el ViewModel no necesita un `Context`. Solo se aplica si el usuario aún no escribió nada (`name == null`), así que no pisa un nombre recuperado tras la rotación.
- Mientras se guarda, el botón Cerrar y el gesto atrás del sistema quedan bloqueados (`BackHandler`), y si la importación se cancela igualmente no queda ningún archivo (revisión, B1).
- «Guardar» desactivado si el nombre está vacío o se está guardando (AC4). Mientras guarda, indicador de progreso (estado del mockup). El nombre y la categoría sobreviven a la rotación y a la muerte del proceso (`SavedStateHandle`).
- Textos nuevos en `strings.xml` en inglés (por defecto) y español: los del mockup. Los nombres de las categorías predefinidas son recursos (`PredefinedCategory` → `R.string.category_*`).

### Estados y accesibilidad
- **Cargando**: la biblioteca no muestra el estado vacío hasta tener la primera lista (sin parpadeo).
- **Vacío**: `EmptyState` existente + botón «Añadir documento».
- **Error**: snackbar con el texto del error y «Reintentar»; el formulario no se borra.
- **Accesibilidad** (HU-7): miniaturas con `contentDescription` «Miniatura de <nombre>», tarjeta como un solo bloque para TalkBack, chips de categoría como `selectable` con rol `RadioButton`, error del campo anunciado (`error()` en semántica), nada de `maxLines = 1` (`AccessibilityPolicyTest`).

---

## 6. TDD y pruebas

- **RED primero, en commits separados** (AGENTS.md regla 2):
  - `:feature:library:domain` (JVM puro, se ejecuta en la nube con `kotlinc` + JUnit): `ImportDocumentUseCase` (nombre vacío y con espacios → `EmptyName` sin llamar al repositorio; nombre recortado; error de almacenamiento envuelto), `ObserveDocumentsUseCase` y `ObserveCategoriesUseCase` con repositorios falsos.
  - `:feature:library:data` (JVM, con DAO y lector falsos): sin espacio → `DISK_FULL` y nada escrito; fallo al copiar o al insertar → sin archivos `.part` ni definitivos; éxito → fila con `created_at` del reloj inyectado y ruta relativa; mapeo entidad ↔ dominio; orden descendente.
  - `:feature:library:presentation` (JVM, Turbine): biblioteca (cargando → vacío → con documentos; FAB → hoja → efecto `LaunchPhotoPicker`) y «Datos del documento» (nombre propuesto y «Otros» por defecto; nombre vacío → error y sin guardar; guardar OK → `NavigateBack`; error → `ShowError` y estado conservado).
- Formato `` `given …, when …, then …` `` con bloques `// Given`, `// When`, `// Then`.
- Kover: ≥ 80 % en `:feature:library:domain`, ≥ 70 % global. Las clases de Room generadas (`*_Impl`) y la navegación ya están excluidas.
- Verificación local de Toms: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y la prueba manual de los 7 criterios en el móvil (QA (a) en `docs/pruebas/HU-10.md`).

## 7. Riesgos

- El permiso de lectura de la URI del selector se pierde si el sistema mata la app mientras «Datos del documento» está abierta. Al guardar se detecta (`NOT_FOUND`/`PERMISSION_DENIED`) y se muestra «No se puede leer la foto»; el usuario vuelve a elegirla.
- Fotos HEIC en móviles sin decodificador: se guardan, pero la miniatura puede no verse. Coil muestra el icono genérico de documento.

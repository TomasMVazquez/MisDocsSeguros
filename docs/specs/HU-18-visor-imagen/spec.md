# Feature Spec: HU-18 · Ver una imagen a pantalla completa

- **Status**: `IMPLEMENTED` (aprobada por Toms el 2026-12-08; revisión sin bloqueantes abiertos, QA (a) automático y fusionada en `sprint/05` con el PR #23; compilación local y casos manuales en la prueba conjunta de `sprint/05`)
- **Slug**: `HU-18-visor-imagen`
- **Historia**: HU-18 (épica EP-8, iniciativa INI-3) — `docs/historias/INI-3.md`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:core:data` (`FileStorage`), `:core:ui` (tokens del visor), `:feature:library:presentation`, `:app` (navegación)
- **Rama**: `HU-18-visor-de-imagen` (sale de `sprint/05` en 7ec04ed, PR hacia `sprint/05`). En paralelo con HU-11.
- **Diseño**: `docs/design/mockups/HU-18.html` (aprobado)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-navigation`, `android-compose-ui`, `compose-accessibility`, `android-error-handling`, `android-di-koin`, `android-testing` (AGENTS.md §6)
- **Last Updated**: `2026-12-08`

---

## 1. Problema y objetivos

Los documentos de la biblioteca solo se ven como miniatura. Para leer datos pequeños (el número del DNI) hay que abrirlos a pantalla completa y ampliarlos. HU-18 crea el visor de imágenes; HU-19 (PDF) lo reutilizará con varias páginas.

De paso resuelve la mejora **M3** de la revisión de HU-10: la tarjeta arma la ruta del archivo con `File(context.filesDir, …)` en la presentación y se salta la protección de `FileStorage` contra rutas fuera de su raíz. Desde ahora la ruta legible la resuelve `:data`, para la tarjeta y para el visor.

### Criterios de aceptación (de HU-18) *(cada uno siembra pruebas RED)*
- [ ] AC1: Al tocar la tarjeta de un documento de imagen se abre el visor con el nombre arriba y la imagen ajustada a la pantalla.
- [ ] AC2: Al pellizcar o tocar dos veces, la imagen se amplía y se puede mover; tocar dos veces de nuevo la devuelve al tamaño inicial.
- [ ] AC3: Al girar el móvil la imagen se recoloca sin errores; al volver atrás se vuelve a la biblioteca.
- [ ] AC4: Si el archivo falta o no se puede leer, se ve «No se puede abrir este documento» y se puede volver a la biblioteca.

### Fuera de alcance (YAGNI)
- PDF y varias páginas (HU-19). Este visor solo abre `DocumentType.IMAGE`, el único tipo que existe hoy; si HU-11 se fusiona antes con el tipo PDF, la tarjeta de un PDF no abre nada hasta HU-19.
- Editar, compartir, eliminar o ver los datos del documento desde el visor (HU-14, HU-15 e INI-5).
- Ocultar las barras del sistema (estado y navegación) a pantalla completa: solo se oculta la barra del visor. Pasar a modo inmersivo afecta a toda la ventana y no lo piden los criterios.
- Biblioteca de zoom externa: sería una dependencia nueva (YELLOW). Se hace con gestos de Compose.
- Pruebas de interfaz Compose (dependencias nuevas, como en HU-7 y HU-10). Los gestos se prueban a mano en QA (a); su cálculo, en la JVM.

---

## 2. Aprobaciones YELLOW necesarias

- [x] Dependencias: **ninguna**. Se reutiliza Coil 3.7.0 (`coil-compose`) de HU-10.
- [x] Módulos o `build-logic`: **ninguno**.
- [x] Room: **sin cambios de esquema** (solo una consulta nueva en `DocumentDao`; `LibraryDatabase` sigue en la versión 1).
- [x] Manifiesto: **ninguno**.

---

## 3. Contratos de `:domain` (`:feature:library:domain`)

```kotlin
/** A saved document together with the absolute path the image loader can read. */
data class DocumentFile(val document: Document, val localPath: String)

interface DocumentRepository {
    // … (HU-10)
    /** NOT_FOUND when the row or its file is missing or unreadable. */
    suspend fun openDocument(id: DocumentId): Result<DocumentFile, DataError.Local>
}

/** Turns a stored relative path into a readable absolute one; null if it escapes the storage root. Pure, no I/O. */
interface DocumentFileLocator {
    fun localPathOf(relativePath: String): String?
}
```

| UseCase | Entrada | Salida | Responsabilidad |
| :--- | :--- | :--- | :--- |
| `OpenDocumentUseCase` | `DocumentId` | `Result<DocumentFile, DataError.Local>` | Documento y ruta legible para el visor (AC1, AC4) |
| `ResolveDocumentPathUseCase` | ruta relativa | `String?` | Ruta de la miniatura de la tarjeta (M3) |

No hace falta un error propio: el visor muestra el mismo mensaje para cualquier fallo (AC4).

---

## 4. `:data`

- `DocumentDao.findById(id: String): DocumentEntity?` (`SELECT … WHERE id = :id`). Sin cambios de esquema.
- `FileStorage` (`:core:data`) gana:
  - `fun pathOf(relativePath: String): String?` — ruta absoluta normalizada (`java.nio.file.Path.normalize`, sin acceso al disco, apta para el hilo principal); `null` si sale de la raíz.
  - `suspend fun readablePath(relativePath: String): Result<String, DataError.Local>` — en `dispatchers.io`: la ruta si el archivo existe y se puede leer; si no, `NOT_FOUND`; fuera de la raíz, `PERMISSION_DENIED`.
- `RoomDocumentRepository.openDocument(id)`: fila por id (`safeLocalCall`, `NOT_FOUND` si no hay) → `fileStorage.readablePath(filePath)` → `DocumentFile`.
- `FileStorageDocumentLocator(fileStorage) : DocumentFileLocator` → `fileStorage.pathOf`.
- Koin (`libraryDataModule`): `FileStorageDocumentLocator` como `DocumentFileLocator`. `KoinGraphVerificationTest` lo cubre.

---

## 5. `:presentation`

### Navegación 3
- Nuevo `@Serializable data class DocumentViewerKey(val documentId: String) : NavKey` en `navigation/`.
- `libraryEntries(onOpenDocumentDetails, onOpenDocument, onBack)`; `AppNavigationHost` hace `backStack.add(DocumentViewerKey(id))`. Atrás (sistema o flecha) → `pop` a la biblioteca (AC3).

### Biblioteca (cambios mínimos, HU-11 toca el mismo archivo)
- `LibraryUiAction.OnDocumentClick(id: String)` → `LibraryUiEffect.NavigateToDocumentViewer(id)`.
- `DocumentCardUi.filePath` pasa a `thumbnailPath: String?`, ya absoluta, resuelta por `ResolveDocumentPathUseCase` en el ViewModel (M3). La tarjeta deja de usar `LocalContext` y `filesDir`; con `null` muestra el icono genérico.
- La tarjeta se puede tocar como un solo bloque, con rol botón y la acción «Abrir» para TalkBack (HU-7).

### Visor (`viewer/`)
```kotlin
@Immutable data class DocumentViewerUiState(
    val name: String? = null,                 // null hasta cargar (la barra queda sin título)
    val content: ViewerContent = ViewerContent.Loading,
    val areBarsVisible: Boolean = true,
)
sealed interface ViewerContent {
    data object Loading : ViewerContent
    data class Image(val path: String) : ViewerContent
    data object Error : ViewerContent
}
sealed interface DocumentViewerUiAction { OnImageTap; OnImageLoadFailed; OnBackClick }
sealed interface DocumentViewerUiEffect { NavigateBack }
```
- `DocumentViewerViewModel(documentId, openDocument)`: al crearse pide el documento → `Image` con el nombre, o `Error`. Si Coil no puede decodificar la imagen (archivo dañado), la pantalla envía `OnImageLoadFailed` → `Error` conservando el nombre (AC4). `OnImageTap` muestra u oculta la barra.
- **Contenido**: fondo negro en los dos temas (mockup), `AsyncImage` con `ContentScale.Fit` (AC1), barra superior con «Atrás» y el nombre sobre un degradado. Al tocar la imagen la barra se oculta o vuelve.
- **Zoom** (AC2), con `pointerInput` (`detectTransformGestures` + `detectTapGestures(onDoubleTap)`), sin librerías:
  - Pellizcar: escala entre ×1 y ×5. Arrastrar con zoom mueve la imagen sin dejar que salga del borde.
  - Doble toque sin zoom → ×2,5 centrado en el punto tocado; con zoom → ×1 (tamaño inicial).
  - El cálculo (límites de la escala, desplazamiento máximo, doble toque) va en funciones puras de `viewer/ZoomMath.kt` con pruebas JVM.
  - Al girar el móvil, el zoom vuelve al ajuste a pantalla: el tamaño de la imagen en pantalla cambia y conservar el desplazamiento la dejaría descolocada (AC3). La carga y el nombre sobreviven en el ViewModel, sin volver a leer.
- **Cargando**: indicador centrado y «Abriendo el documento…».
- **Error** (AC4): con el tema de la app, barra con «Atrás» y el nombre si se conoce, icono, «No se puede abrir este documento» y botón «Volver a la biblioteca».
- **Colores**: el negro y el blanco del visor son tokens nuevos de `:core:ui` (`designsystem/color`), leídos como `MaterialTheme.viewerColors` (fondo, contenido y degradado de la barra), porque `ThemeTokensPolicyTest` no permite colores fuera del sistema de diseño.
- **Accesibilidad**: la imagen se anuncia «Imagen de <nombre>»; la flecha «Atrás» tiene descripción; el zoom no bloquea el gesto atrás del sistema; nada de `maxLines = 1`: un nombre largo ocupa las líneas que necesite (`AccessibilityPolicyTest`).
- **Textos nuevos** (en + es): `viewer_loading`, `viewer_error` («No se puede abrir este documento» / «This document can't be opened»), `viewer_back_to_library`, `viewer_image_description`, `action_back`, `document_card_open` («Abrir»).

---

## 6. TDD y pruebas

- **RED primero, en commits separados** (AGENTS.md regla 2), con `given …, when …, then …` y bloques `// Given`, `// When`, `// Then`:
  - `:feature:library:domain` (en la nube con `kotlinc` + JUnit): `OpenDocumentUseCase` (éxito y error del repositorio), `ResolveDocumentPathUseCase`.
  - `:core:data` / `:feature:library:data` (JVM, con DAO falso y carpeta temporal): `openDocument` sin fila → `NOT_FOUND`; fila sin archivo → `NOT_FOUND`; fila y archivo → ruta absoluta dentro de la raíz; `pathOf`/`readablePath` con `../` → `null` / `PERMISSION_DENIED`.
  - `:feature:library:presentation` (JVM, Turbine): visor (cargando → imagen con nombre; error del repositorio → `Error`; `OnImageLoadFailed` → `Error` con nombre; `OnImageTap` alterna la barra; `OnBackClick` → `NavigateBack`), biblioteca (`OnDocumentClick` → `NavigateToDocumentViewer`; la tarjeta recibe la ruta resuelta) y `ZoomMath` (doble toque ×1 ↔ ×2,5; escala limitada a ×1…×5; desplazamiento limitado al borde y cero a ×1).
- Kover: ≥ 80 % en `:feature:library:domain`, ≥ 70 % global.
- Verificación local de Toms: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y la prueba manual de los 4 criterios en el móvil (QA (a) en `docs/pruebas/HU-18.md`), con una foto de documento con texto pequeño.

## 7. Riesgos

- **Choque con HU-11** (en paralelo): las dos tocan `DocumentCard.kt`, `LibraryContract.kt`, `LibraryViewModel.kt`, `DocumentRepository` y los `strings.xml`. HU-18 no toca `DocumentType` ni la hoja «Añadir». El PR que se fusione segundo integra `sprint/05` y repite la compilación local.
- **Fotos muy grandes**: Coil reduce la imagen al tamaño de la pantalla, así que al ampliar ×5 se puede ver algo borrosa. Si en el móvil no se lee bien el texto pequeño, se pide a Coil el tamaño original (`Size.ORIGINAL`) con un límite de memoria; se decide en QA (a).

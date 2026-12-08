# Feature Spec: HU-11 · Importar una imagen o un PDF desde Archivos

- **Status**: `IMPLEMENTED` (aprobada por Toms el 2026-12-08; revisión sin bloqueantes; fusionada en `sprint/05` con el PR #24; compilación y pruebas manuales pendientes en `sprint/05`)
- **Slug**: `HU-11-importar-archivos`
- **Historia**: HU-11 (épica EP-6, iniciativa INI-3) — `docs/historias/INI-3.md`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation` (sin cambios en `:app` ni en Gradle)
- **Rama**: `HU-11-importar-desde-archivos` (sale de `sprint/05`, PR hacia `sprint/05`). Va en paralelo con HU-18 (`ORCHESTRATOR.md`).
- **Diseño**: `docs/design/mockups/HU-10.html`, estados 7 «PDF desde archivos» y 8 «PDF protegido o dañado» (aprobado)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-navigation`, `android-compose-ui`, `compose-accessibility`, `android-error-handling`, `android-di-koin`, `android-testing` (AGENTS.md §6)
- **Last Updated**: `2026-12-08`

---

## 1. Problema y objetivos

HU-10 solo importa fotos de la galería. Muchos documentos (contratos, nóminas, pólizas) llegan como PDF o como imagen en Descargas. HU-11 añade «Importar de archivos» a la hoja «Añadir», acepta imágenes y PDF, y muestra la primera página del PDF como miniatura. Reutiliza todo HU-10: la base de datos, el almacén de archivos, «Datos del documento» y la tarjeta.

### Criterios de aceptación (de HU-11) *(cada uno siembra pruebas RED)*
- [ ] AC1: Biblioteca → «Añadir» → «Importar de archivos» abre el selector de archivos del sistema, filtrado a imágenes y PDF, sin pedir permisos.
- [ ] AC2: Tras elegir un PDF, «Datos del documento» muestra la miniatura de su primera página y propone como nombre el del archivo sin la extensión.
- [ ] AC3: Al guardar el PDF, su tarjeta en la biblioteca muestra la miniatura de la primera página.
- [ ] AC4: Un PDF con contraseña o dañado muestra «No se puede abrir este PDF» en la biblioteca y no se guarda nada (ni se abre «Datos del documento»).
- [ ] AC5: Una imagen elegida desde Archivos sigue el mismo flujo que en HU-10. El nombre propuesto es también el del archivo sin la extensión, como indica el mockup.

### Fuera de alcance (YAGNI)
- Visor del PDF con sus páginas (HU-19) y visor de imagen (HU-18, en paralelo). La tarjeta sigue sin abrir nada al tocarla en esta historia.
- PDF con contraseña: no se pide la contraseña. Se rechaza con el mensaje de AC4.
- Otros formatos (Word, ZIP…), varios archivos a la vez y límite de tamaño (decisión de Toms: sin límite propio, solo espacio libre).
- Cifrado (INI-2) y pruebas de interfaz Compose (como en HU-10).
- M3 de la revisión de HU-10 (resolver la ruta del archivo fuera de la presentación): es de HU-18. Aquí no se toca cómo la tarjeta resuelve la ruta, para no chocar con HU-18.

---

## 2. Aprobaciones YELLOW necesarias

- **Ninguna.**
  - Sin dependencias nuevas: la miniatura del PDF usa `android.graphics.pdf.PdfRenderer` (de la plataforma, API 21+, ADR-0006) dentro de un decodificador de Coil, que ya está aprobado.
  - Sin cambios en el manifiesto: el selector de archivos (`OpenDocument`) no necesita permisos.
  - Sin cambios en el esquema de Room: `documents.type` ya es texto y guarda `"PDF"` igual que `"IMAGE"`. La base sigue en la versión 1.
  - Sin cambios en Gradle ni en `:app`.

---

## 3. Contratos de `:domain` (`:feature:library:domain`)

```kotlin
enum class DocumentType { IMAGE, PDF }                       // + PDF

data class SourceInfo(val type: DocumentType, val displayName: String?)       // lo que dice el sistema del archivo
data class ImportCandidate(val type: DocumentType, val suggestedName: String?) // lo que usa la presentación

sealed interface InspectSourceError {
    data object UnreadablePdf : InspectSourceError           // con contraseña o dañado (AC4)
    data class Storage(val error: DataError.Local) : InspectSourceError
}

interface DocumentRepository {
    // … lo de HU-10 …
    suspend fun inspectSource(source: ImportSource): Result<SourceInfo, InspectSourceError>
}

class InspectImportSourceUseCase(private val repository: DocumentRepository) {
    // Regla de negocio (AC2, AC5): el nombre propuesto es el del archivo sin la última extensión,
    // recortado; si queda vacío o el sistema no da nombre → null (la pantalla usa «Documento <fecha>»).
    suspend operator fun invoke(source: ImportSource): Result<ImportCandidate, InspectSourceError>
}
```

`importDocument` no cambia de firma: el tipo (`IMAGE` o `PDF`) lo decide `:data` por el MIME del origen.

---

## 4. `:data` (`:feature:library:data`)

- `DocumentSourceReader` + `displayName(uri): String?` (columna `OpenableColumns.DISPLAY_NAME` del `ContentResolver`).
- Nuevo `PdfInspector` (interfaz) con `isReadable(uri): Boolean` y su implementación `PdfRendererInspector`: abre el descriptor con `ContentResolver.openFileDescriptor(uri, "r")` y crea un `PdfRenderer`. Si el `PdfRenderer` lanza `SecurityException` (contraseña) o `IOException` (dañado), o el PDF no tiene páginas, devuelve `false`. Los fallos al abrir el descriptor (permiso perdido, archivo que ya no existe) se propagan y `safeLocalCall` los convierte en `DataError.Local`.
- `RoomDocumentRepository.inspectSource`: lee MIME y nombre con `safeLocalCall`; si el MIME es `application/pdf`, comprueba `isReadable` (en `dispatchers.io`) y si no se puede abrir devuelve `UnreadablePdf`; si no, `SourceInfo(tipo, nombre)`.
- `RoomDocumentRepository.importDocument`: el tipo sale de `documentTypeForMimeType(mime)` (`application/pdf` → `PDF`, el resto → `IMAGE`) y la extensión `pdf` se añade a `extensionForMimeType`. El resto (copia a `.part`, espacio, limpieza también al cancelar) no cambia.
- Koin: `PdfRendererInspector` en `libraryDataModule`.

---

## 5. `:presentation` (MVI-Lite)

### Biblioteca
```kotlin
sealed interface LibraryUiAction { …; OnImportFromFilesClick; OnFilePicked(uri: String?) }      // + 2
sealed interface LibraryUiEffect {
    LaunchPhotoPicker; LaunchFilePicker                                                          // + LaunchFilePicker
    NavigateToDocumentDetails(sourceUri: String, suggestedName: String?)                         // + suggestedName
    ShowError(message: UiText)                                                                   // nuevo: snackbar
}
```
- La hoja «Añadir» muestra dos opciones: «Importar de la galería» y «Importar de archivos» (icono de archivo).
- `LibraryRoute` lanza `ActivityResultContracts.OpenDocument()` con `arrayOf("image/*", "application/pdf")` (AC1).
- `OnFilePicked(null)` no hace nada (como HU-10, AC5). Con URI, el ViewModel llama a `InspectImportSourceUseCase`:
  - OK → `NavigateToDocumentDetails(uri, suggestedName)`.
  - `UnreadablePdf` → `ShowError(«No se puede abrir este PDF»)` y se queda en la biblioteca (AC4, estado 8 del mockup).
  - `Storage` → `ShowError(«No se puede leer el archivo»)`.
- La biblioteca gana un `SnackbarHost` en su `Scaffold`.
- La galería sigue igual y navega con `suggestedName = null`.

### Datos del documento
- `DocumentDetailsKey(sourceUri: String, suggestedName: String? = null)`. La Route propone `suggestedName ?: «Documento <fecha>»` con la acción `OnNameSuggested` de HU-10. El ViewModel no cambia.
- La vista previa (`AsyncImage`) sirve igual para imágenes y PDF gracias al decodificador.

### Miniatura del PDF (AC2, AC3)
- `PdfPageDecoder` (`coil3.decode.Decoder`) para el MIME `application/pdf`: obtiene el archivo con `ImageSource.file()` (Coil lo copia a su caché si el origen es una URI), renderiza la página 1 con `PdfRenderer` sobre un fondo blanco (el papel del PDF, no un color del tema) y la escala al tamaño que pide Coil.
- Un `ImageLoader` propio de la biblioteca en `libraryPresentationModule` (`single`, con el decodificador registrado). `DocumentCard` y «Datos del documento» lo reciben con `koinInject()`. No se toca el `ImageLoader` global ni `:app`. HU-18 puede usar el mismo.
- Si un PDF guardado no se puede renderizar, la tarjeta muestra el icono genérico de documento (como las imágenes rotas en HU-10).

### Textos y accesibilidad
- Nuevos en inglés y español: `library_import_from_files` («Importar de archivos» / «Import from files»), `import_error_pdf` («No se puede abrir este PDF» / «This PDF can't be opened»), `import_error_unreadable_file` («No se puede leer el archivo» / «This file can't be read»).
- Nuevo icono `ic_file`. La opción de la hoja usa `accessibilityClick`, como «Importar de la galería». El snackbar lo anuncia TalkBack.

---

## 6. TDD y pruebas

- **RED primero, en commits separados**:
  - `:domain` (en la nube con `kotlinc`): `InspectImportSourceUseCase`. Casos: «Contrato alquiler.pdf» → «Contrato alquiler»; «foto.final.jpg» → «foto.final»; sin nombre o «.pdf» → `null`; el error del repositorio pasa tal cual.
  - `:data` (en la nube, con lector e inspector falsos): `inspectSource` de un PDF legible → `SourceInfo(PDF, nombre)`; PDF ilegible → `UnreadablePdf`; imagen → `IMAGE` sin consultar el inspector; permiso perdido → `Storage(PERMISSION_DENIED)`; importar un PDF → tipo `PDF` y ruta `documents/<id>.pdf`; mapeos de MIME.
  - `:presentation` (Turbine, en la compilación local de Toms): opción de archivos → hoja cerrada y `LaunchFilePicker`; `OnFilePicked(null)` → nada; PDF legible → `NavigateToDocumentDetails(uri, «Contrato»)`; PDF ilegible → `ShowError(import_error_pdf)` sin navegar; galería → `suggestedName = null`.
- `PdfPageDecoder` y `PdfRendererInspector` dependen de `PdfRenderer` (Android). Se verifican en el móvil, en QA (a), con los datos de prueba de la historia: un PDF de varias páginas, uno con contraseña y uno dañado.
- Formato `` `given …, when …, then …` `` con bloques `// Given`, `// When`, `// Then`. Kover: ≥ 80 % en el dominio y ≥ 70 % global.
- Verificación local de Toms: `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y QA (a) en `docs/pruebas/HU-11.md`.

## 7. Riesgos

- **Choque con HU-18**: las dos historias tocan `DocumentCard.kt`, `LibraryContract.kt`, `LibraryViewModel.kt` y `strings.xml`. La que se fusione segunda trae `sprint/05` a su rama y vuelve a compilar (`ORCHESTRATOR.md`). Para que el choque sea pequeño, HU-11 no toca el clic de la tarjeta ni la ruta del archivo.
- **PDF muy grandes**: la comprobación de AC4 abre el PDF antes de «Datos del documento» y puede tardar un momento. `PdfRenderer` solo lee la cabecera y la tabla de páginas, no el contenido.
- **Proveedores sin nombre** (algunas apps de nube): `displayName` es `null` y se propone «Documento <fecha>».

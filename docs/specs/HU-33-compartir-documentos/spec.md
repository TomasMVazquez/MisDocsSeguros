# Feature Spec: HU-33 · Compartir documentos tal cual

- **Status**: `APPROVED` (Toms, 2026-12-14) · implementada en la rama, pendiente de revisión y prueba conjunta
- **Branch**: `HU-33-compartir-documentos` (sale de `sprint/14`, PR hacia `sprint/14`). En paralelo con HU-31 (archivos distintos).
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`, `:app` (solo `res/xml` del `FileProvider`)
- **Diseño**: `docs/design/mockups/HU-33.html` (aprobado)
- **Last Updated**: `2026-12-14`

## 1. Problema y objetivos
Compartir uno o varios documentos de la biblioteca con otras apps desde el menú de Android, tal cual (sin marca de agua; HU-34 la añade). Decisiones de Toms (2026-12-14): «Compartir» en la barra del visor (solo el documento que se ve) y en el ⋮ de una tarjeta, que activa un modo selección con ese documento ya marcado para añadir más; la copia temporal en claro en la caché se acepta y se borra al volver.

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: En el visor, «Compartir» (icono en la barra) abre el menú de compartir de Android con ese documento (imagen o PDF), con su nombre y extensión reales.
- [ ] AC2: En el ⋮ de una tarjeta, «Compartir» activa el modo selección: la barra muestra «N seleccionados», ✕ para salir y «Compartir (N)»; ese documento ya sale marcado, el resto de tarjetas muestran una casilla y tocar una tarjeta la marca o desmarca (no la abre). El botón «Añadir» y el resto de menús no se ven.
- [ ] AC3: Con varios marcados, «Compartir (N)» abre el menú de compartir con todos (`ACTION_SEND_MULTIPLE`, imágenes y PDF mezclados). Si se desmarcan todos, «Compartir» se desactiva (no se sale solo del modo).
- [ ] AC4: ✕ o atrás en el modo selección lo cierra sin compartir ni cambiar nada. El filtro de categoría y la búsqueda siguen aplicando (solo se ven y marcan documentos visibles); lo ya marcado se conserva al cambiar de filtro.
- [ ] AC5: El documento guardado no cambia y sigue cifrado. Lo que sale es una copia descifrada en `cache/share/`.
- [ ] AC6: Esa copia se borra al volver a la app desde el menú de compartir o desde la app elegida, y por si acaso, al abrir la biblioteca (barrido). Con la app cerrada a mitad, el barrido la borra la próxima vez.
- [ ] AC7: Si un documento no se puede preparar (falta el archivo, sin espacio), aviso «No se pudo preparar el documento para compartir», no se abre el menú y se conserva la selección.
- [ ] AC8: Mientras se preparan los archivos hay un indicador de progreso («Preparando…») y los botones no se pulsan dos veces.
- [ ] AC9: Girar el móvil o que Android mate la app en modo selección conserva la selección (o vuelve a la biblioteca sin sobrantes).
- [ ] AC10: Accesibilidad: cada tarjeta en modo selección anuncia «<nombre>, seleccionada» o «no seleccionada» con acción de marcar; «Compartir (N)» anuncia el número; zonas de 48 dp.
- [ ] AC11: Abrir el menú de compartir no pide el desbloqueo al cancelarlo y volver (mismo trato que los selectores, DEF-11).

### Fuera de alcance (YAGNI)
- Marca de agua (HU-34), compartir una carpeta o categoría completa, enviar a una app concreta sin pasar por el menú, quitar el borrado de la copia por tiempo.

## 2. Aprobaciones YELLOW y decisiones para Toms
- **YELLOW (recursos del `FileProvider`)**: añadir `<cache-path name="share" path="share/"/>` a `app/src/main/res/xml/camera_paths.xml` para dar a otras apps acceso de lectura a `cache/share/` mediante URI con permiso temporal. Sin permisos nuevos, sin componentes nuevos en el manifiesto (el `<provider>` de HU-23 ya existe), sin Gradle ni Room. `ManifestPolicyTest` se amplía para fijar que solo se exponen `cache/camera/` y `cache/share/`.
- **Decisión 1 (privacidad)**: la copia descifrada vive en `cache/share/` hasta que se borra (AC6). Aceptado por Toms; un archivo enviado ya está fuera de la app, esto es inherente a compartir.
- **Decisión 2 (bloqueo)**: tratar el menú de compartir como los selectores (no pide huella si se cancela). Si se elige otra app y se pasa mucho tiempo allí, rige el comportamiento normal de volver de segundo plano. ¿De acuerdo?
- **Decisión 3 (marcas de selección)**: casillas (✓) en la biblioteca, mientras que la selección de HU-32 usa números de orden: aquí el orden no importa. Son dos pantallas con selección múltiple, con control distinto a propósito.
- **Puntos**: 5 (3 compartir uno + 2 modo selección).

## 3. `:domain`
```kotlin
data class ShareFile(val uri: String, val displayName: String, val mimeType: String)
interface ShareFileStore {           // puerto
    suspend fun prepare(document: DocumentId): Result<ShareFile, ShareError>   // descifra con la lógica de abrir documento y copia a cache/share/<nombre>.<ext>
    suspend fun clearAll()
}
sealed interface ShareError { NotFound; Storage(DataError.Local) }
class PrepareShareUseCase(store)     // lista de ids → lista de ShareFile (todo o nada: si falla uno, borra los ya preparados)
class SweepShareFilesUseCase(store)  // AC6
object ShareSelection { fun toggle(selected: Set<DocumentId>, id: DocumentId): Set<DocumentId> }   // AC2 a AC4
object ShareFileName { fun of(name: String, type: DocumentType): String }       // nombre seguro y único (caracteres no válidos, duplicados con sufijo)
```
## 4. `:data`
- `FileProviderShareFileStore`: usa `OpenDocumentUseCase`/`DocumentFileLocator` ya existentes (los de «descifrar al mostrar»), copia a `cache/share/` con el nombre de `ShareFileName`, `FileProvider.getUriForFile(...)` con la autoridad actual, `ReleaseDocumentFileUseCase` para el descifrado temporal; con `safeLocalCall`. Koin en `libraryDataModule` (constructor DSL).

## 5. `:presentation`
- Biblioteca: `LibraryUiState.selection: Set<DocumentId>?` (null fuera del modo), acciones `OnShareClick(id)` (desde ⋮), `OnToggleSelection(id)`, `OnSelectionClose`, `OnShareSelectedClick`; efecto `LaunchShare(files)` e `isPreparingShare`. La selección en `SavedStateHandle`. `LibraryTopBar` gana una variante de selección (`SelectionTopBar`, una `@Composable` por archivo) y `DocumentCard` una casilla.
- Visor: botón «Compartir» en su barra (`ViewerUiAction.OnShareClick`) con el mismo caso de uso para uno.
- Lanzamiento: `Intent.ACTION_SEND` / `ACTION_SEND_MULTIPLE` + `Intent.createChooser`, `clipData` y `FLAG_GRANT_READ_URI_PERMISSION`, en la pantalla con `externalLaunches.beforeLaunch()` (AC11). El tipo MIME: el del archivo si es uno, `*/*` si hay mezcla.
- Barrido de `cache/share/` junto al de `cache/camera/` (en `SweepCameraCapturesUseCase` o uno nuevo) y al volver del menú (`ON_RESUME` tras lanzarlo).
- Textos e iconos en `:core:ui` (`strings_library.xml`, es y en; `ic_share`, `ic_checkbox`…) con `CoreUiR`: `library_share`, `library_selected_count`, `library_share_count`, `library_share_error`, `library_share_preparing`.

## 6. Pruebas
- Cloud (JVM): `ShareSelectionTest`, `ShareFileNameTest`, `PrepareShareUseCaseTest` (todo o nada), `LibraryViewModelTest` (modo selección, AC2 a AC9), `DocumentViewerViewModelTest`, `ManifestPolicyTest`, Konsist.
- Solo en el móvil de Toms: el menú de Android real con Gmail y WhatsApp, un PDF grande, varios documentos, que el archivo recibido tiene nombre y tipo correctos, que se borra la copia, TalkBack, girar y matar la app.
- Local (Toms, antes de fusionar): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`. QA (a) en `docs/pruebas/HU-33.md`.

## 7. Riesgos
- Borrar la copia al volver puede cortar un envío lento en la app destino (sube un PDF grande en segundo plano). Se prueba con un archivo grande; si falla, se pospone el borrado al barrido de la próxima apertura.
- `ACTION_SEND_MULTIPLE` con tipos mezclados: algunas apps solo aceptan un tipo; se prueba.
- APIs a verificar en AOSP/androidx: `FileProvider.getUriForFile` con `cache-path`, `ClipData`, `createChooser`.

## 8. Desviaciones menores respecto al borrador (implementación)
- Los errores son `DataError.Local` (no un `ShareError` propio): `NOT_FOUND`, `DISK_FULL`… ya cubren los casos y la UI muestra un solo aviso.
- `ShareFileNames` recibe los documentos (usa la extensión guardada, no solo el tipo) y devuelve nombres únicos; `ShareFileStore.prepare` crea cada copia en su propia subcarpeta de `cache/share/`, así dos envíos nunca se pisan.
- La selección vive en el estado local del `LibraryViewModel` (AC9: al matar la app se vuelve a la biblioteca normal).
- El intent lo arma `ShareCompat.IntentBuilder` (ACTION_SEND o ACTION_SEND_MULTIPLE según el número, con `clipData` y permiso de lectura); con tipos mezclados el MIME es `*/*`.

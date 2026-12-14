# Feature Spec: HU-32 · Juntar imágenes de la biblioteca en un PDF

- **Status**: `APPROVED` (Toms, 2026-12-14) · implementada en la rama, pendiente de revisión y prueba conjunta
- **Branch**: `HU-32-imagenes-a-pdf` (sale de `sprint/13`, PR hacia `sprint/13`). En paralelo con `HU-30-escanear-documento`, que usará el `PdfComposer` de esta historia.
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`
- **Diseño**: `docs/design/mockups/HU-32.html` (aprobado)
- **Last Updated**: `2026-12-14`

## 1. Problema y objetivos
Toms quiere convertir imágenes que ya están en la biblioteca en un solo PDF. Decisiones (2026-12-14): se eligen varias imágenes y se juntan en un PDF; las páginas son A4; las imágenes originales se conservan (están dentro de la biblioteca).

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: Biblioteca → ⋮ de la barra → «Crear PDF de imágenes» abre una pantalla de selección con todas las imágenes de la biblioteca (los PDF no salen) y un contador «Elige imágenes». Si no hay imágenes, la opción del menú aparece desactivada con el texto «No tienes imágenes».
- [ ] AC2: Al tocar una imagen se marca con su número de orden (1, 2, 3…) según el orden en que se tocan; tocarla otra vez la desmarca y los números se reordenan. «Crear PDF» está desactivado sin ninguna elegida.
- [ ] AC3: «Crear PDF» genera un PDF con una página A4 por imagen, en el orden elegido, cada imagen ajustada a la página sin deformarse y centrada sobre fondo blanco, y abre «Datos del documento» con la miniatura de la primera página y el nombre «PDF <fecha>» editable.
- [ ] AC4: Al guardar, el PDF queda cifrado en la biblioteca como documento nuevo de tipo PDF, con la categoría elegida. Las imágenes originales no se tocan.
- [ ] AC5: Cancelar la selección o «Datos» vuelve sin guardar nada y sin dejar el PDF temporal.
- [ ] AC6: Mientras se genera el PDF se ve un indicador de progreso («Creando el PDF…») y los botones no se pueden pulsar dos veces.
- [ ] AC7: Si falla (sin espacio, imagen ilegible, memoria), aviso «No se pudo crear el PDF», sigues en la selección con lo elegido.
- [ ] AC8: Accesibilidad: cada imagen anuncia «<nombre>, seleccionada, posición 2» o «no seleccionada»; zonas táctiles de 48 dp.
- [ ] AC9: Con el desbloqueo activado, volver a la biblioteca desde esta pantalla no pide huella (no sale de la app).

### Fuera de alcance (YAGNI)
- Reordenar tras elegir (arrastrando), borrar el PDF de origen, mezclar PDF existentes, otro tamaño de página, calidad configurable, convertir una imagen desde su menú ⋮ (se usa la selección de una).

## 2. Aprobaciones YELLOW y decisiones para Toms
- **Sin YELLOW**: `android.graphics.pdf.PdfDocument` es de la plataforma (API 19+), sin dependencias, manifiesto, Gradle ni Room.
- **Decisión 1 (privacidad)**: el PDF se escribe en claro en `cache/camera/` hasta guardarlo (igual que la foto en HU-23) y se borra al guardar, cancelar o abandonar (barrido al abrir la biblioteca). Las imágenes se descifran solo en memoria, de una en una. ¿Lo aceptas?
- **Decisión 2 (ajuste)**: «ajustada a la página» significa que se ve entera, con bordes blancos si la proporción no es A4 (nada se recorta). ¿Te vale?
- **Nuevo patrón de interfaz (regla del sprint 8)**: selección múltiple con número de orden. No hay otra selección múltiple en la app; ninguna otra pantalla lleva este control.
- **Puntos**: 3.

## 3. `:domain`
```kotlin
interface PdfComposer { suspend fun compose(pages: List<PdfPage>): Result<String, ComposePdfError> }  // uri content:// del PDF en cache/camera; A4 por página
sealed interface PdfPage { data class LibraryImage(val documentId: DocumentId); data class File(val uri: String) }   // File lo usará HU-30
sealed interface ComposePdfError { NoPages; Unreadable; OutOfMemory; Storage(DataError.Local) }
class ComposePdfFromDocumentsUseCase(composer)   // lista vacía → NoPages; una LibraryImage por id, en el orden elegido
object PdfPageLayout { fit(imageW, imageH): Placement; sampleSizeFor(w, h): Int }  // A4 = 595 × 842 pt; escala = min(595/w, 842/h); centrada (AC3); lado largo ≤ 2339 px
object SelectionOrder { fun toggle(order: List<String>, id: String): List<String> }  // AC2
```
`CameraCaptureStore.createTarget(suffix = ".jpg")` admite ya `.pdf`: el FileProvider deduce el tipo MIME de la extensión y «Datos» necesita `application/pdf`. La lista de páginas ordenada es lo que permitirá reordenar y borrar en la fase 2 sin tocar el compositor.
## 4. `:data`
- `PdfDocumentComposer`: por página decodifica la imagen con `inSampleSize` para que su lado largo no pase de 2339 px (A4 a 200 ppp), la dibuja con `PdfDocument.startPage`/`finishPage` sobre fondo blanco, recicla el bitmap y escribe en `cache/camera/` (vía `CameraCaptureStore`). Las imágenes cifradas se leen con `FileStorage.read` (descifra en memoria, una por vez); aplica la orientación EXIF con `uprightMatrix`, extraído de `BitmapPhotoCropper`. `OutOfMemoryError` → `OutOfMemory`.
- Koin: registrado en `libraryDataModule` (constructor DSL).

## 5. `:presentation`
- Tras crear el PDF la pantalla de selección se sustituye por «Datos» (como el recorte), de modo que «atrás» desde «Datos» llega a la biblioteca. La categoría no se preselecciona (queda «Otros»).
- `screens/pdfselection/` (`PdfSelectionScreen` + `PdfSelectionContent`, `PdfSelectionViewModel`, `interactions/`, `mappers/`, `components/` con una `@Composable` por archivo: `SelectableImageCell`, `OrderBadge`), `PdfSelectionKey`. Resultado hacia «Datos» por `DocumentDetailsKey(sourceUri, suggestedName «PDF <fecha>», categoryId)`.
- Esqueleto de carga (pedido por Toms, 2026-12-14): `skeletonPainter()` en `:core:ui` se usa como `placeholder` de las miniaturas de la selección, de las tarjetas de la biblioteca y de la vista previa de «Datos». Ninguna otra pantalla lleva miniaturas.
- `LibraryTopMenu`: opción «Crear PDF de imágenes» (activada solo si hay imágenes).
- Estado: `PdfSelectionUiState(isLoading, images, selectedCount, isCreating)` (cada imagen lleva su posición; el error sale como efecto); la selección en `SavedStateHandle`.
- `Locale` (fecha del nombre) en `rememberPdfSelectionState`, no en la pantalla. Textos en `:core:ui` (`strings_library.xml`, es y en) con `CoreUiR`; iconos en `:core:ui`.

## 6. Pruebas
- Cloud (JVM): `PdfPageLayoutTest`, `SelectionOrderTest`, `ComposePdfFromDocumentsUseCaseTest`, `PdfSelectionViewModelTest` (AC1 a AC9 con un composer simulado), Konsist.
- Solo en el móvil de Toms: la generación real del PDF, el tamaño del archivo (una imagen de cámara en A4 a 200 ppp puede dar varios MB por página: se mide y se informa) y que el PDF se abre en el visor de la app y en otro lector.
- Local (Toms, antes de fusionar): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y el recorrido manual.
- QA (a) en `docs/pruebas/HU-32.md`.

## 7. Riesgos
- Tamaño del PDF con muchas páginas (`PdfDocument` no recomprime a JPEG): se prueba con 10 imágenes y se decide la resolución máxima.
- Memoria con muchas imágenes grandes: una a la vez y `recycle()`.
- APIs a verificar en androidx/AOSP: `PdfDocument.PageInfo.Builder`, `Canvas.drawBitmap` con `Matrix`, semántica de selección (`toggleable`).

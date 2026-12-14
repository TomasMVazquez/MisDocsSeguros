# Feature Spec: HU-34 · Compartir con marca de agua de texto

- **Status**: `DRAFT` (pendiente de aprobación de Toms)
- **Branch**: `HU-34-marca-de-agua` (sale de `sprint/15`, PR hacia `sprint/15`). En paralelo con HU-35 salvo el punto de entrada (ver §2).
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`, `:core:ui` (textos e iconos)
- **Diseño**: `docs/design/mockups/HU-34.html` (pendiente de aprobación)
- **Last Updated**: `2026-12-14`

## 1. Problema y objetivos
Al compartir un documento, el usuario puede añadir una marca de agua de texto (y la fecha si quiere) para que la copia no se reutilice. El original guardado no cambia. Decisiones de Toms (2026-12-14): la posición se elige arrastrando la marca sobre la previsualización; es la misma marca y posición en todas las páginas; no se recuerda el último texto; en PDF se rasteriza con `PdfRenderer` y se arma un PDF nuevo con `PdfDocument`, sin librería (se pierde el texto seleccionable).

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: Al tocar «Compartir» con un solo documento (barra del visor o ⋮ de la tarjeta) sale una hoja con «Compartir tal cual» y «Con marca de agua»; «Compartir tal cual» hace lo de HU-33.
- [ ] AC2: «Con marca de agua» abre la pantalla de marca: previsualización del documento (primera página si es PDF), campo de texto, casilla «Incluir la fecha de hoy» y botón «Compartir».
- [ ] AC3: «Compartir» está desactivado mientras el texto esté vacío o solo tenga espacios.
- [ ] AC4: Mientras escribo, la previsualización muestra la marca (texto sobre capa gris semitransparente) y, si marco la fecha, el texto lleva la fecha de hoy (`dd/MM/yyyy`, según el idioma del móvil).
- [ ] AC5: Arrastrar la marca sobre la previsualización cambia su posición; no puede salir de la página. La posición se guarda como fracción de la página (x, y de 0 a 1), así vale para páginas de distinto tamaño.
- [ ] AC6: Al confirmar se genera una copia con la marca en `cache/share/` y se abre el menú de compartir de Android. Imagen → imagen (JPEG calidad 95 como en HU-29). PDF → PDF nuevo con cada página rasterizada y la marca en la misma posición.
- [ ] AC7: El original guardado no cambia y sigue cifrado. La copia con marca se borra igual que en HU-33 (al volver y barrido al abrir la biblioteca).
- [ ] AC8: Si falla (sin espacio, falta el archivo, poca memoria) aviso «No se pudo preparar el documento con marca de agua», no sale el menú y se conserva el texto escrito.
- [ ] AC9: Indicador «Preparando…» y botones inactivos mientras se genera; un PDF largo se procesa página a página (una bitmap viva a la vez) para no agotar memoria.
- [ ] AC10: Girar el móvil conserva texto, casilla y posición. Atrás o ✕ salen sin compartir.
- [ ] AC11: Accesibilidad: la marca arrastrable tiene acciones de TalkBack «Mover arriba/abajo/izquierda/derecha» (pasos del 5 % de la página); zonas táctiles de 48 dp; campo con etiqueta.
- [ ] AC12: Abrir el menú de compartir no pide el desbloqueo al cancelar y volver (DEF-11).

### Fuera de alcance (YAGNI)
- Marca con varias posiciones o en mosaico; recordar el último texto; capa de opacidad sobre todo el documento (ver pregunta 3); compartir varios documentos con marca (ver pregunta 2); girar o cambiar el tamaño del texto (fijo, proporcional al ancho de página).

## 2. Preguntas para Toms
1. **Hoja «tal cual / con marca de agua»**: ¿te parece bien que salga al tocar «Compartir» en un documento (visor y ⋮ de la tarjeta)? Es un patrón nuevo en la app; no hay otra pantalla con una hoja igual, solo la hoja «Añadir» (mismo estilo).
2. **Varios documentos con marca**: propongo que **no** (el compartir varios sigue siendo tal cual, HU-35). ¿De acuerdo? Con marca para varios sería otra historia (una sola marca para todos).
3. **Capa de opacidad** (tu idea del sprint 8): aquí la marca ya es semitransparente. ¿Quieres además una capa que oscurezca todo el documento, o con esto basta?
4. **Aspecto de la marca**: texto horizontal, tamaño fijo proporcional al ancho de la página, color blanco con borde/capa gris al 50 % para que se lea sobre fondos claros y oscuros. ¿Prefieres en diagonal?

## 3. `:domain`
```kotlin
data class Watermark(val text: String, val includeDate: Boolean, val x: Float, val y: Float)   // x,y: fracción de la página
interface WatermarkRenderer {      // puerto (Android detrás)
    suspend fun applyToImage(source: File, watermark: Watermark, date: LocalDate, target: File): Result<Unit, ShareError>
    suspend fun applyToPdf(source: File, watermark: Watermark, date: LocalDate, target: File): Result<Unit, ShareError>
}
class PrepareWatermarkedShareUseCase(openDocument, renderer, store, clock)   // descifra a temporal, aplica, entrega ShareFile, libera el temporal
object WatermarkText { fun of(watermark: Watermark, date: LocalDate, formatter): String? }   // null si vacío (AC3, AC4)
object WatermarkPosition { fun clamp(x: Float, y: Float): Pair<Float, Float> }               // AC5
```
## 4. `:data`
- `AndroidWatermarkRenderer`: imagen con `BitmapFactory` + `ExifInterface` (respeta la rotación) → `Canvas` → JPEG 95; PDF con `PdfRenderer` (una página a la vez, a 150 dpi como en HU-32) → `Canvas` con la marca → `PdfDocument` en A4 de la página original. Validar contra el código de AOSP: `PdfRenderer.openPage` solo permite una página abierta a la vez y `Page.render` exige un bitmap `ARGB_8888`.
- Koin en `libraryDataModule` (constructor DSL).

## 5. `:presentation`
- Ruta nueva `WatermarkKey(documentId)` en el paquete de navegación de la biblioteca (Navigation 3). Pantalla `screens/watermark/` con `WatermarkScreen` / `WatermarkContent`, `WatermarkState` (`rememberWatermarkState`: Context y Locale aquí dentro), `interactions/`, `components/` (`WatermarkPreview`, `WatermarkField`, `WatermarkDateCheckbox`).
- Hoja `ShareOptionsSheet` en `screens/library/components/` y en el visor (un solo composable compartido en `share/`).
- Textos e iconos solo en `:core:ui` con `CoreUiR` (es y en).

## 6. Pruebas
- Cloud (JVM): `WatermarkTextTest`, `WatermarkPositionTest`, `PrepareWatermarkedShareUseCaseTest` (con renderer falso), `WatermarkViewModelTest`, Konsist.
- Local (Toms): marca sobre imagen y sobre PDF de varias páginas; abrir el resultado en otra app; memoria con un PDF largo.

## 7. Riesgos
- Memoria en PDF largo (una página a la vez, bitmap reciclado). Tamaño del PDF resultante (cada página es imagen): sube respecto al original; se informa a Toms en la prueba, sin límite por ahora.
- Gestos de arrastre dentro de una pantalla con scroll: a verificar en el código de androidx (`detectDragGestures` y `verticalScroll`).

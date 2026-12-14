# Feature Spec: HU-34 · Compartir con marca de agua de texto (uno o varios documentos)

- **Status**: `DRAFT` (pendiente de aprobación de Toms)
- **Branch**: `HU-34-marca-de-agua` (sale de `sprint/15`, PR hacia `sprint/15`). En paralelo con HU-35 salvo el punto de entrada (ver §2).
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`, `:core:ui` (textos e iconos)
- **Diseño**: `docs/design/mockups/HU-34.html` (pendiente de aprobación)
- **Last Updated**: `2026-12-14`

## 1. Problema y objetivos
Al compartir uno o varios documentos, el usuario puede añadir una marca de agua de texto (y la fecha si quiere) para que la copia no se reutilice. El original guardado no cambia. Decisiones de Toms (2026-12-14): la posición se elige arrastrando la marca sobre la previsualización; es la misma marca y posición en todas las páginas y en todos los documentos que se comparten; no se recuerda el último texto; en PDF se rasteriza con `PdfRenderer` y se arma un PDF nuevo con `PdfDocument`, sin librería (se pierde el texto seleccionable).

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: Al tocar «Compartir» (icono del visor, «Compartir» del ⋮ de una tarjeta o «Compartir (N)» del modo selección) sale una hoja inferior con dos opciones: «Compartir tal cual» y «Con marca de agua». «Tal cual» hace lo de HU-33.
- [ ] AC2: «Con marca de agua» abre la pantalla de marca: previsualización, campo de texto, casilla «Incluir la fecha de hoy», control de tamaño del texto y botón «Compartir (N)».
- [ ] AC3: «Compartir» está desactivado mientras el texto esté vacío o solo tenga espacios.
- [ ] AC4: Mientras escribo o cambio el tamaño, la previsualización muestra la marca (texto sobre capa gris semitransparente); con la fecha marcada el texto lleva la de hoy (`dd/MM/yyyy`, según el idioma del móvil).
- [ ] AC5: Arrastrar la marca sobre la previsualización cambia su posición; no puede salir de la página. La posición y el tamaño se guardan como fracción de la página, así valen para páginas y documentos de distinto tamaño.
- [ ] AC6: Con varios documentos, la previsualización deja pasar de uno a otro (indicador «1 de N»); la misma marca, posición y tamaño se aplican a todos.
- [ ] AC7: Al confirmar se generan las copias con marca en `cache/share/` y se abre el menú de Android con todas. Imagen → imagen (JPEG calidad 95, como HU-29). PDF → PDF nuevo con cada página rasterizada y la marca en la misma posición.
- [ ] AC8: Los originales guardados no cambian y siguen cifrados. Las copias con marca se borran igual que en HU-33 (al volver y barrido al abrir la biblioteca).
- [ ] AC9: Si falla un documento (sin espacio, falta el archivo, poca memoria): aviso «No se pudo preparar el documento con marca de agua», no sale el menú, se borran las copias ya hechas (todo o nada) y se conserva lo escrito.
- [ ] AC10: Indicador «Preparando…» y botones inactivos mientras se generan; se procesa un documento y una página a la vez (una sola bitmap viva).
- [ ] AC11: Girar el móvil conserva texto, casilla, tamaño, posición y documento visto. Atrás o ✕ salen sin compartir.
- [ ] AC12: Accesibilidad: la marca arrastrable ofrece acciones de TalkBack «Mover arriba/abajo/izquierda/derecha» (pasos del 5 %); el control de tamaño anuncia su valor; zonas de 48 dp; campo con etiqueta.
- [ ] AC13: Abrir el menú de compartir no pide el desbloqueo al cancelar y volver (DEF-11).

### Fuera de alcance (YAGNI)
- Marca en mosaico o con varias posiciones; recordar el último texto.
- **Capa de seguridad opcional sobre todo el documento** y **giro del texto**: se separan en HU-36 (sprint 16 propuesto, ver §2).

## 2. Preguntas para Toms
1. **Qué es «ajustable de forma flexible»**: en esta historia entran el **tamaño** (control deslizante) y la **posición** (arrastrar). ¿Quieres además **giro** (por ejemplo en diagonal), **color** u **opacidad del texto**? Propongo giro y opacidad en HU-36 junto a la capa de seguridad, para no pasar de 8 puntos.
2. **Hoja «tal cual / con marca de agua»** (explicación en el mockup, pantalla 1): al tocar «Compartir», sube desde abajo una hoja con dos filas, igual que la hoja «Añadir» (fondo, esquinas y filas de 56 dp). «Compartir tal cual» abre el menú de Android al momento, como ahora. «Con marca de agua» abre la pantalla de la marca. Es el único sitio nuevo donde se pregunta algo al compartir.
3. **Varios documentos**: una sola marca para todos, en la misma posición relativa. ¿Y si un documento es horizontal y otro vertical? La posición es una fracción de la página, así que queda en el mismo punto relativo en cada uno.

## 3. `:domain`
```kotlin
data class Watermark(val text: String, val includeDate: Boolean, val x: Float, val y: Float, val size: Float)   // fracciones de la página
interface WatermarkRenderer {      // puerto (Android detrás)
    suspend fun applyToImage(source: File, watermark: Watermark, date: LocalDate, target: File): Result<Unit, ShareError>
    suspend fun applyToPdf(source: File, watermark: Watermark, date: LocalDate, target: File): Result<Unit, ShareError>
}
class PrepareWatermarkedShareUseCase(openDocument, renderer, store, clock)   // lista de ids → lista de ShareFile; todo o nada (AC9)
object WatermarkText { fun of(watermark: Watermark, date: LocalDate, formatter): String? }   // null si vacío (AC3, AC4)
object WatermarkPosition { fun clamp(x: Float, y: Float): Pair<Float, Float> }               // AC5
```
## 4. `:data`
- `AndroidWatermarkRenderer`: imagen con `BitmapFactory` + `ExifInterface` (respeta la rotación) → `Canvas` → JPEG 95; PDF con `PdfRenderer` (una página a la vez, a 150 dpi como en HU-32) → `Canvas` con la marca → `PdfDocument` en A4 de la página original. Validar contra el código de AOSP: `PdfRenderer.openPage` solo permite una página abierta a la vez y `Page.render` exige un bitmap `ARGB_8888`.
- Koin en `libraryDataModule` (constructor DSL).

## 5. `:presentation`
- Ruta nueva `WatermarkKey(documentIds)` en el paquete de navegación de la biblioteca (Navigation 3). Pantalla `screens/watermark/` con `WatermarkScreen` / `WatermarkContent`, `WatermarkState` (`rememberWatermarkState`: Context y Locale aquí dentro), `interactions/`, `components/` (`WatermarkPreview`, `WatermarkField`, `WatermarkDateCheckbox`).
- Hoja `ShareOptionsSheet` en `screens/library/components/` y en el visor (un solo composable compartido en `share/`).
- Textos e iconos solo en `:core:ui` con `CoreUiR` (es y en).

## 6. Pruebas
- Cloud (JVM): `WatermarkTextTest`, `WatermarkPositionTest`, `PrepareWatermarkedShareUseCaseTest` (con renderer falso), `WatermarkViewModelTest`, Konsist.
- Local (Toms): marca sobre imagen y sobre PDF de varias páginas; abrir el resultado en otra app; memoria con un PDF largo.

## 7. Riesgos
- Memoria en PDF largo (una página a la vez, bitmap reciclado). Tamaño del PDF resultante (cada página es imagen): sube respecto al original; se informa a Toms en la prueba, sin límite por ahora.
- Gestos de arrastre dentro de una pantalla con scroll: a verificar en el código de androidx (`detectDragGestures` y `verticalScroll`).

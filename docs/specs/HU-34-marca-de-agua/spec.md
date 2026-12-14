# Feature Spec: HU-34 · Compartir con marca de agua de texto (uno o varios documentos)

- **Status**: `APPROVED` (Toms, 2026-12-14)
- **Branch**: `HU-34-marca-de-agua` (sale de `sprint/15`, PR hacia `sprint/15`). En paralelo con HU-35 y el chore de barras; HU-36 sale de aquí cuando se integre.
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
- Giro, color y opacidad del texto y la capa de seguridad opcional sobre todo el documento: son HU-36 (mismo sprint 15, empieza cuando HU-34 esté integrada; modifica la misma pantalla). En HU-34 el estilo es fijo: texto blanco al 100 % sobre capa gris al 55 %.

## 2. Preguntas para Toms
1. **Hoja «tal cual / con marca de agua»** (explicación en el mockup, pantalla 1): al tocar «Compartir», sube desde abajo una hoja con dos filas, igual que la hoja «Añadir» (fondo, esquinas y filas de 56 dp). «Compartir tal cual» abre el menú de Android al momento, como ahora. «Con marca de agua» abre la pantalla de la marca. Es el único sitio nuevo donde se pregunta algo al compartir.
2. **Varios documentos**: una sola marca para todos, en la misma posición relativa. ¿Y si un documento es horizontal y otro vertical? La posición es una fracción de la página, así que queda en el mismo punto relativo en cada uno.

## 3. `:domain`
Implementado (cambios respecto a lo previsto: el texto ya llega compuesto con la fecha, así que `Watermark` no lleva `includeDate` ni el caso de uso recibe fecha; y `PrepareShareUseCase` admite una marca opcional en vez de un caso de uso nuevo, para no duplicar el «todo o nada»):
```kotlin
data class Watermark(val text: String, val x: Float, val y: Float, val size: Float)   // x, y = centro de la marca; size = fuente; todo como fracción de la página
object WatermarkText { const val MAX_LENGTH = 60; fun limit(input): String; fun of(text, includeDate, dateLabel): String? }   // null si vacío (AC3, AC4)
object WatermarkLayout { clampSize; clampCenter(center, halfExtent); box(pageWidth, pageHeight, watermark, advancePerFontUnit): WatermarkBox }   // la misma cuenta en la previsualización y en la copia (AC5)
ShareFileStore.prepareWatermarked(document, fileName, watermark)          // puerto nuevo
PrepareShareUseCase(ids, watermark: Watermark? = null)                    // todo o nada (AC9)
ShareFileNames.of(documents, watermarked)                                 // imagen con marca → .jpg
```
## 4. `:data`
- `FileProviderShareFileStore.prepareWatermarked`: descifra a `cache/share-work/` (fuera de la carpeta compartida por el FileProvider), llama a `WatermarkRenderer`, deja solo el resultado en `cache/share/<uuid>/` y borra el original en claro siempre.
- `AndroidWatermarkRenderer` (plataforma, solo se prueba en el móvil): imagen con `BitmapFactory` + `ExifInterface` (rotación) → `Canvas` → JPEG 95; PDF con `PdfRenderer` (una página abierta y un bitmap vivo a la vez, 150 dpi, tope 2339 px) → `Canvas` → `PdfDocument` con el tamaño en puntos de la página original. `WatermarkCanvas.drawWatermark` dibuja la marca con `WatermarkLayout`.
- Koin: `AndroidWatermarkRenderer(get())` en el registro de `ShareFileStore` (`libraryDataModule`).

## 5. `:presentation`
- `WatermarkKey(documentIds)` (Navigation 3) y `screens/watermark/` con `WatermarkScreen`, `WatermarkContent`, `WatermarkState` (`rememberWatermarkState`: Context, Locale y fecha de hoy aquí dentro), `WatermarkViewModel` (texto, fecha, posición, tamaño y documento en `SavedStateHandle`, AC11), `interactions/`, `mappers/` y `components/` (`WatermarkPreview` con arrastre y acciones de TalkBack, `WatermarkLabel`, `WatermarkField`, `WatermarkSizeSlider`, `WatermarkDateCheckbox`, `DocumentPager`).
- `share/ShareOptionsSheet` (hoja «Compartir tal cual» / «Con marca de agua», un solo composable para la biblioteca y el visor). Biblioteca: «Compartir» de la tarjeta y «Compartir (N)» abren la hoja; visor: el icono de compartir también.
- Textos e iconos solo en `:core:ui` con `CoreUiR` (es y en): iconos nuevos `ic_watermark`, `ic_chevron_left`, `ic_chevron_right`; token `watermarkPreviewMaxHeight`.
- La fecha de la marca usa el formato corto del idioma del móvil con día y mes de dos cifras y año de cuatro (`04/12/2026` o `12/04/2026`).

## 6. Pruebas
- Cloud (JVM): `WatermarkTextTest`, `WatermarkPositionTest`, `PrepareWatermarkedShareUseCaseTest` (con renderer falso), `WatermarkViewModelTest`, Konsist.
- Local (Toms): marca sobre imagen y sobre PDF de varias páginas; abrir el resultado en otra app; memoria con un PDF largo.

## 7. Riesgos
- Memoria en PDF largo (una página a la vez, bitmap reciclado). Tamaño del PDF resultante (cada página es imagen): sube respecto al original; se informa a Toms en la prueba, sin límite por ahora.
- Gestos de arrastre dentro de una pantalla con scroll: a verificar en el código de androidx (`detectDragGestures` y `verticalScroll`).

# Feature Spec: HU-19 · Ver un PDF con sus páginas

- **Status**: `APPROVED` (Toms, 2026-12-09). Cambios tras la revisión (`review.md`) anotados abajo con «Revisión:».
- **Slug**: `HU-19-visor-pdf`
- **Historia**: HU-19 (épica EP-8, iniciativa INI-3) — `docs/historias/INI-3.md`
- **Rama**: `HU-19-visor-de-pdf` (sale de `sprint/06` en 2b2965e, PR hacia `sprint/06`). En paralelo con HU-12 y HU-15.
- **Feature Footprint**: `FULL_STACK` (feature `library`), **Data Archetype** `LOCAL_ONLY`. Esta historia solo toca `:feature:library:presentation` (el dominio y los datos de HU-18 ya devuelven el tipo y la ruta del documento).
- **Target Modules**: `:feature:library:presentation`
- **Diseño**: `docs/design/mockups/HU-19.html` (aprobado el 2026-12-09)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-compose-ui`, `compose-accessibility`, `android-testing` (AGENTS.md §6)
- **Last Updated**: `2026-12-09`

---

## 1. Problema y objetivos

Desde HU-11 se pueden guardar PDF, pero su tarjeta no se puede tocar (filtro de HU-18). HU-19 abre el PDF en el visor de HU-18, con las páginas en vertical, el indicador «Página n de N» y el mismo zoom.

### Criterios de aceptación *(cada uno siembra pruebas RED)*
- [ ] AC1: Al tocar la tarjeta de un PDF se abre el visor con las páginas en vertical y el indicador «Página n de N».
- [ ] AC2: Al pellizcar o tocar dos veces, la página se amplía como en HU-18.
- [ ] AC3: Con un PDF de 20 páginas o más, el desplazamiento es fluido y la app no se cierra por falta de memoria.
- [ ] AC4: Si el archivo falta o está dañado, se ve «No se puede abrir este documento».

### Fuera de alcance (YAGNI)
- Buscar o seleccionar texto, miniaturas de páginas, ir a una página concreta, PDF con contraseña (HU-11 ya los rechaza al importar).
- Volver a dibujar la página con más resolución al ampliarla: se amplía el dibujo hecho al ancho de la pantalla, como la foto de HU-18. Si en el móvil el texto pequeño ampliado se ve demasiado borroso, se abre un `DEF-n` en la prueba conjunta.
- Recordar la página o el zoom al girar el móvil o al volver: al girar se conserva la posición de la lista (`LazyListState`), el zoom vuelve a ×1 como en HU-18.
- Pruebas de interfaz Compose (dependencias nuevas, como en HU-7, HU-10 y HU-18).

---

## 2. Aprobaciones YELLOW necesarias

- [x] Dependencias: **ninguna**. `PdfRenderer` es de la plataforma (ADR-0006).
- [x] Módulos o `build-logic`: **ninguno**.
- [x] Room: **sin cambios**.
- [x] Manifiesto: **ninguno**.

---

## 3. `:domain` y `:data`

Sin cambios. `OpenDocumentUseCase` ya devuelve `DocumentFile` con `document.type` (`IMAGE` o `PDF`) y la ruta absoluta legible; si falta la fila o el archivo, `NOT_FOUND` (AC4).

---

## 4. `:presentation`

### Biblioteca
- Toda tarjeta se puede tocar: se quita `DocumentCardUi.isViewable` (y el `when` del mapper que lo calculaba). `OnDocumentClick` → `NavigateToDocumentViewer` ya existe.
- Choque esperado con HU-12/HU-15 (`DocumentCardUi`, `LibraryContent`, `LibraryUiMapper`, `LibraryViewModelTest`): pocas líneas; el PR que se fusione después integra `sprint/06`.

### Visor (`screens/viewer/`)
Contrato (`interactions/`):
```kotlin
sealed interface ViewerContent {
    data object Loading : ViewerContent
    data class Image(val path: String) : ViewerContent
    /** [pageCount] is 0 until the screen has opened the file. */
    data class Pdf(val path: String, val pageCount: Int = 0, val currentPage: Int = 0) : ViewerContent
    data object Error : ViewerContent
}
sealed interface DocumentViewerUiAction {
    data object OnContentTap            // antes OnImageTap: muestra u oculta la barra y el indicador
    data object OnContentLoadFailed     // antes OnImageLoadFailed: imagen o PDF que no se puede leer → Error
    data class OnPdfOpened(val pageCount: Int)
    data class OnCurrentPageChanged(val index: Int)
    data class OnPageZoomChanged(val isZoomed: Boolean)  // con zoom se ocultan las barras (mockup); Revisión: es el zoom de la lista
    data object OnBackClick
}
```
- `DocumentViewerViewModel`: `DocumentType.PDF` → `ViewerContent.Pdf(path)`; `IMAGE` → `Image(path)` como hoy. `OnPdfOpened(0)` (PDF sin páginas) → `Error`. El texto del indicador sale de `Pdf.currentPage + 1` y `pageCount`.
- `DocumentViewerState` nuevo (`rememberDocumentViewerState()`, en `DocumentViewerScreen` como `screenState`, regla de Toms: los controladores de UI van en el `State`): guarda el `LazyListState` de las páginas y el `PdfPageRenderer` del archivo abierto, y calcula la página actual con `derivedStateOf`.
- `PdfPageRenderer` (`image/`, junto a `PdfPageDecoder`): envuelve `PdfRenderer` + `ParcelFileDescriptor`. Al abrirse lee el tamaño de cada página (para reservar el hueco de cada una sin saltos); `render(index, widthPx)` dibuja una página en un `Bitmap` blanco, en `AppDispatchers.io` y con un `Mutex` (`PdfRenderer` solo admite una página abierta a la vez); una página que sale de la lista mientras espera el `Mutex` no se dibuja. Se cierra al salir de la pantalla (el efecto que lo abrió se cancela; el cierre no se puede cancelar y espera a la página en curso). Si no se puede abrir o dibujar (archivo dañado, sin permisos, cualquier excepción de `PdfRenderer`) → `OnContentLoadFailed` (AC4); una cancelación no es un error (`pdfCallOrNull`, revisión B1/M3).
- **Páginas** (`components/PdfPages.kt` + `components/PdfPage.kt`): `LazyColumn` con las páginas ajustadas al ancho y un pequeño espacio entre ellas, fondo negro del visor. Cada página se dibuja cuando entra en la lista y su `Bitmap` se suelta cuando sale (AC3): solo están en memoria las visibles y las que `LazyColumn` precarga. Tamaño del dibujo: ancho de la pantalla, con un tope de 2048 px por lado (constante `MAX_PAGE_SIDE_PX` compartida con `PdfPageDecoder`; `pdfRenderSize` y `PageSize` viven en `image/PdfPageMath.kt`).
- **Indicador** (`components/PageIndicator.kt`): abajo y centrado, «Página 2 de 24»; se oculta con la barra al tocar.
- **Zoom** (AC2), reutilizando `ZoomMath` (×1…×5, doble toque ×2,5 ↔ ×1, sin salir del borde). **Revisión B3 (aprobado por Toms el 2026-12-09):** el zoom se aplica a toda la lista, no a cada página: con zoom por página, los toques fuera del hueco original de la página fallaban o ampliaban la vecina. Los gestos solo se toman con dos dedos o con zoom (en el pase `Initial`, antes que la lista) y, como `detectTransformGestures`, después del umbral de arrastre, para que el toque y el doble toque sigan funcionando (B2). Con zoom, la lista deja de desplazarse y se arrastra la vista en las dos direcciones. Gestos comunes con `ZoomableImage` en `Modifier.zoomGestures(...)`.
- **Página actual**: función pura `currentPageIndex(visiblePages, viewportHeight, canScrollBackward, canScrollForward)` en `screens/viewer/PageMath.kt`: al principio de la lista, la primera visible; al final, la última (una última página corta nunca cruza el centro); en medio, la última página cuyo borde superior está por encima del centro de la pantalla.
- **Accesibilidad**: cada página se anuncia «Página 2 de 24 de Contrato alquiler»; tocar la página como acción de TalkBack muestra u oculta la barra (igual que HU-18); el indicador no se repite para TalkBack (`clearAndSetSemantics`, la página ya lo dice).
- **Textos nuevos** (en + es): `viewer_page_indicator` («Página %1$d de %2$d» / «Page %1$d of %2$d»), `viewer_page_description` («Página %1$d de %2$d de %3$s» / «Page %1$d of %2$d of %3$s»).

---

## 5. TDD y pruebas

- **RED primero, en commits separados** (AGENTS.md regla 2), `given …, when …, then …`, ejecutadas en la nube con `kotlinc` + JUnit y los stubs de `cloud-jvm-tests`:
  - `DocumentViewerViewModel`: PDF → `Pdf(path)` con nombre; `OnPdfOpened(24)` → `pageCount = 24`; `OnPdfOpened(0)` → `Error`; `OnCurrentPageChanged(1)` → `currentPage = 1`; `OnPageZoomChanged(true/false)` oculta y muestra las barras; `OnContentLoadFailed` en un PDF → `Error` con el nombre; las pruebas de imagen de HU-18 siguen en verde con los nombres nuevos.
  - Biblioteca: la tarjeta de un PDF abre el visor (sustituye la prueba «only the image card opens the viewer until HU-19»).
  - `PageMath`: página actual con una, dos y tres páginas visibles y en los extremos; tamaño de dibujo ajustado al ancho y limitado a 2048 px.
  - `ZoomMath`: sin cambios (sus pruebas de HU-18 siguen valiendo).
- `PdfPageRenderer` y los composables necesitan Android: se prueban en la compilación local y a mano.
- **QA (a)** en `docs/pruebas/HU-19.md`: evidencia automática ahora, casos manuales PENDIENTE para la prueba conjunta de `sprint/06` (un PDF de 1 página, otro de 20 o más, uno dañado y uno borrado del almacenamiento).

## 6. Riesgos

- **Zoom dentro de una lista**: es la parte delicada (gestos de la lista y de la página). Se prueba a mano en la prueba conjunta; si no resulta cómodo, la alternativa es abrir la página tocada a pantalla completa con el visor de HU-18.
- **Memoria**: un `Bitmap` de 1080 × 1530 ocupa unos 6,6 MB; con 3–4 páginas en memoria a la vez quedan unos 25 MB, sin depender del número de páginas.

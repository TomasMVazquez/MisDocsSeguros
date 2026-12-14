# Feature Spec: HU-31 · Escanear varias páginas en un mismo PDF

- **Status**: `APPROVED` (Toms, 2026-12-14: spec y mockup tal cual)
- **Branch**: `HU-31-varias-paginas` (sale de `sprint/14`, PR hacia `sprint/14`)
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data` (solo adaptar), `:feature:library:presentation`
- **Diseño**: `docs/design/mockups/HU-31.html` (aprobado)
- **Last Updated**: `2026-12-14`

## 1. Problema y objetivos
HU-30 escanea una página. HU-31 permite añadir más páginas al mismo PDF. Decisiones de Toms (2026-12-14): basta con añadir páginas en el MVP; reordenarlas y borrarlas es fase 2, con el código preparado para escalar; páginas A4.

Flujo nuevo: «Escanear» → cámara → «Ajustar esquinas» → **«Páginas»** → («Añadir otra página» → cámara → «Ajustar esquinas» → «Páginas») … → «Terminar» → «Datos del documento».

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: Al confirmar una página en «Ajustar esquinas» («Escanear» o «Sin corregir») se corrige esa página y se abre «Páginas», que muestra las miniaturas de las páginas escaneadas en orden de captura, con su número («Página 1», «Página 2»…), y los botones «Añadir otra página» y «Terminar».
- [ ] AC2: «Añadir otra página» abre la cámara del sistema sin volver a pedir el permiso (ya está concedido). Con la foto aceptada se abre «Ajustar esquinas» para la nueva página; al confirmarla vuelve «Páginas» con una miniatura más al final.
- [ ] AC3: Cancelar la cámara, o la flecha atrás en «Ajustar esquinas» de la página nueva, vuelve a «Páginas» con las páginas anteriores intactas.
- [ ] AC4: «Terminar» genera un único PDF A4 con todas las páginas en orden y abre «Datos del documento» con la miniatura de la primera página y el nombre «Escaneo <fecha>». Al guardar, queda cifrado como cualquier PDF.
- [ ] AC5: Atrás (flecha o sistema) en «Páginas» pide confirmación («¿Descartar el escaneo? Se perderán N páginas») con «Descartar» y «Seguir escaneando». «Descartar» vuelve a la biblioteca y borra todos los temporales.
- [ ] AC6: Mientras se corrige una página o se genera el PDF hay indicador de progreso y los botones no se pueden pulsar dos veces.
- [ ] AC7: Si falla la corrección o el PDF, aviso («No se pudo escanear el documento» / «No se pudo crear el PDF») y se conservan las páginas ya escaneadas; se puede reintentar.
- [ ] AC8: Tras guardar, descartar o abandonar «Datos» no queda ningún temporal sin cifrar (páginas ni PDF).
- [ ] AC9: Girar el móvil o que Android mate la app en «Páginas» conserva la lista de páginas, o vuelve a la biblioteca sin sobrantes.
- [ ] AC10: Accesibilidad: cada miniatura anuncia «Página 2 de 4»; botones de 48 dp; el contador de páginas se anuncia al volver de añadir una.
- [ ] AC11: Volver de la cámara no pide desbloqueo (DEF-11).
- [ ] AC12 (medición pendiente del sprint 13): escanear 10 páginas y anotar el tamaño del PDF; si pasa de 8 MB se abre un DEF o chore para fijar una resolución máxima.

### Fuera de alcance (YAGNI)
- Reordenar y borrar páginas (fase 2), repetir una página, filtros, límite de páginas (sin límite propio).

## 2. Aprobaciones YELLOW y decisiones para Toms
- **Sin YELLOW**: sin dependencias, manifiesto, Gradle ni Room.
- **Cambio de un flujo ya aprobado**: en HU-30 la primera página iba directa a «Datos». Aquí, tras la primera página se pasa por «Páginas» (con 1 página también) para poder añadir más. ¿Te vale, o prefieres un atajo «Terminar» directo en «Ajustar esquinas»?
- **Decisión**: confirmación al descartar (AC5), porque perder varias páginas es costoso. Es un diálogo nuevo; no hay otro igual salvo el de borrar documento (HU-15), que usa el mismo patrón de dos botones.
- **Nuevo patrón de interfaz (regla del sprint 8)**: lista de miniaturas con número de página. Ninguna otra pantalla lleva este control (la biblioteca usa tarjetas; la selección de HU-32 usa cuadrícula con número de orden, parecida pero de otra pantalla).
- **Puntos**: 3.

## 3. `:domain`
```kotlin
data class ScanPage(val id: String, val imageUri: String, val quad: Quad)          // id estable: reordenar/borrar (fase 2) no depende de la posición
data class ScanSession(val pages: List<ScanPage> = emptyList()) { fun append(page: ScanPage): ScanSession  /* fase 2: move(), remove() */ }
class CorrectScanPageUseCase(corrector)        // una página → JPEG corregido en cache/camera/ y borra la foto original
class FinishScanUseCase(composer, store)       // páginas corregidas → un PDF A4 (PdfComposer de HU-32) y borra las páginas
class DiscardScanUseCase(store)                // borra todas las páginas temporales
```
`ScanDocumentUseCase` (HU-30) se sustituye por estos tres: corregir cada página al confirmarla evita guardar fotos grandes y quads de todas las páginas hasta el final.

## 4. `:data`
- Sin clases nuevas: se reutilizan `MatrixPerspectiveCorrector` y `PdfDocumentComposer`; solo cambia quién los llama. Verificar que el barrido de `cache/camera/` al abrir la biblioteca no borra las páginas mientras «Páginas» está abierta (la biblioteca no se vuelve a crear al volver).

## 5. `:presentation`
- `screens/pages/` (`PagesScreen` + `PagesContent`, `PagesViewModel`, `interactions/`, `mappers/`, `components/` con una `@Composable` por archivo: `ScanPageItem`, `PageThumbnail`), `PagesKey(pageUris: List<String>)`. `ScanKey` gana `previousPages: List<String>`: «Ajustar esquinas» corrige la página y navega a `PagesKey(previousPages + nueva)`; las claves de navegación son serializables, así que la lista sobrevive a girar y a que Android mate el proceso (AC9).
- La cámara de «Añadir otra página» se lanza desde `PagesScreen` (lanzador en la pantalla, destino con `PrepareCameraCaptureUseCase`, `externalLaunches.beforeLaunch()` para AC11). El permiso ya está concedido; si se hubiera revocado, vuelve a la biblioteca.
- Estado `PagesUiState(pages, isWorking, showDiscardDialog)`; acciones `OnAddPageClick`, `OnPhotoTaken(Boolean)`, `OnFinishClick`, `OnBackClick`, `OnDiscardConfirm`, `OnDiscardDismiss`. `Context` y `Locale` en `rememberPagesState`.
- `ScanViewModel` pasa de generar el PDF a corregir una página (`CorrectScanPageUseCase`) y navegar a «Páginas». El texto de los botones: `scan_add_page`, `scan_finish`, `scan_page_label`, `scan_discard_title/body/confirm/keep`, `scan_pdf_error`; en `:core:ui` con `CoreUiR`.
- Miniaturas con el esqueleto de carga ya existente.

## 6. Pruebas
- Cloud (JVM): `ScanSessionTest`, `CorrectScanPageUseCaseTest`, `FinishScanUseCaseTest`, `PagesViewModelTest` (AC1 a AC9), `ScanViewModelTest` actualizado, Konsist.
- Solo en el móvil de Toms: flujo real con 2, 4 y 10 páginas, tamaño del PDF (AC12), TalkBack, girar y matar la app.
- Local (Toms, antes de fusionar): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`. QA (a) en `docs/pruebas/HU-31.md`.

## 7. Riesgos
- Cambiar `ScanViewModel` rompe pruebas de HU-30 (se actualizan, no se borran).
- Memoria: solo se guarda en memoria la lista de URIs; cada página corregida es un JPEG en disco.
- Navegación: claves con lista (Navigation 3) y volver desde «Ajustar esquinas» a «Páginas» sin duplicar entradas: a verificar en el código de androidx.

## 8. Desviaciones de implementación (a confirmar por Toms en el PR)
- `ScanSession` y `ScanPage.id` no se crean: tras corregir cada página, la lista que viaja es la de URIs en `PagesKey`, y en pantalla `ScanPageUi.id` (la URI) ya es estable para reordenar y borrar en fase 2. Sin ellos no hay código sin usar.
- El error del PDF reutiliza `pdf_selection_error` (mismo texto) en lugar de `scan_pdf_error`; el indicador reutiliza `CreatingIndicator` de HU-32.
- El texto de descarte tiene dos cadenas (`scan_discard_body_one`/`_other`) en vez de `plurals`, para no depender de las reglas de cantidad de lint en español.
- «Páginas» descarta las páginas cuyo fichero ya no exista (el sistema limpió la caché con la app muerta); si no queda ninguna vuelve a la biblioteca.
- El estado usa `isWorking` e `isDiscardDialogVisible` (spec §5: `isWorking`, `showDiscardDialog`).

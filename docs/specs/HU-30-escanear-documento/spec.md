# Feature Spec: HU-30 · Escanear una página y guardarla como PDF

- **Status**: `APPROVED` (Toms, 2026-12-14: escáner propio, una página, sin detección automática)
- **Branch**: `HU-30-escanear-documento` (sale de `sprint/13`, PR hacia `sprint/13`). En paralelo con HU-32; usa su `PdfComposer` cuando esté fusionado.
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`
- **Diseño**: `docs/design/mockups/HU-30.html` (aprobado)
- **Last Updated**: `2026-12-14`

## 1. Problema y objetivos
Escanear un documento sin otra app. Decisión de Toms (2026-12-14): escáner **propio**, sin librería: foto con la cámara del sistema, cuatro esquinas que se mueven a mano, corrección de perspectiva y PDF A4 de una página. Las varias páginas son HU-31 (sprint 14); el modelo ya es una lista ordenada para que reordenar y borrar páginas (fase 2) se añadan sin rehacer.

Flujo: «Añadir» → «Escanear» → cámara (permiso de HU-23) → **Ajustar esquinas** → «Datos del documento» (vista previa del PDF) → guardar.

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: «Añadir» → «Escanear» (primera opción, antes de «Hacer foto»; oculta sin cámara) pide el permiso de cámara si falta, con el mismo flujo de HU-23 (denegado, denegado para siempre → «Abrir ajustes»), y abre la cámara del sistema.
- [ ] AC2: Con la foto aceptada se abre «Ajustar esquinas» con la foto (ya derecha, según EXIF) y un cuadrilátero con cuatro asas, que empieza al 5 % del borde de la imagen. No hay detección automática.
- [ ] AC3: Cada esquina se arrastra libremente dentro de la imagen. El cuadrilátero siempre es convexo y cada lado mide al menos el 10 % de la imagen: un arrastre que lo rompería no se aplica. Lo de fuera se atenúa.
- [ ] AC4: «Escanear» corrige la perspectiva: la zona marcada pasa a ser un rectángulo (el tamaño sale de las longitudes de los lados) y se genera un PDF de una página A4 con ese rectángulo ajustado a la página, sin deformarse, centrado sobre fondo blanco. Se abre «Datos del documento» con la miniatura del PDF y el nombre «Escaneo <fecha>» editable.
- [ ] AC5: «Sin corregir» usa la foto entera como la página.
- [ ] AC6: Al guardar, el PDF queda cifrado en la biblioteca, tipo PDF, con su tarjeta y miniatura (como un PDF importado).
- [ ] AC7: Atrás o cancelar en «Ajustar esquinas» (o cancelar la cámara) vuelve a la biblioteca sin guardar nada; la foto temporal y el PDF se borran al guardar, cancelar o abandonar «Datos».
- [ ] AC8: Si falla la corrección o el PDF, aviso «No se pudo escanear el documento»; sigues en «Ajustar esquinas» y «Sin corregir» sigue disponible.
- [ ] AC9: Girar el móvil o matar la app conserva las esquinas o vuelve a la biblioteca sin sobrantes.
- [ ] AC10: Accesibilidad: asas de 48 dp; con TalkBack, cada esquina tiene acciones «Mover esquina superior izquierda hacia arriba / abajo / izquierda / derecha» (pasos del 5 %) y se anuncia qué porcentaje del ancho y alto cubre el cuadrilátero.
- [ ] AC11: Volver de la cámara, del permiso o de Ajustes no pide desbloqueo (DEF-11).

### Fuera de alcance (YAGNI)
- Detección automática de bordes, filtros (blanco y negro, contraste), varias páginas, reordenar y borrar páginas (HU-31 y fase 2), OCR.

## 2. Aprobaciones YELLOW y decisiones para Toms
- **Sin YELLOW**: sin dependencias nuevas (`Matrix.setPolyToPoly`, `Bitmap`, `PdfDocument`, `BitmapRegionDecoder`, `ExifInterface` de la plataforma), sin manifiesto (la cámara y el `FileProvider` ya existen de HU-23), sin Gradle ni Room.
- **Decisión 1 (privacidad)**: foto original y PDF se escriben en claro en `cache/camera/` hasta guardar, y se borran como en HU-23. Misma excepción ya aceptada. ¿Sigue valiendo?
- **Decisión 2 (A4 y nombre)**: página A4 para los escaneos también, y nombre «Escaneo <fecha>».
- **Nuevo patrón de interfaz (regla del sprint 8)**: cuadrilátero de 4 asas libres; el marco de HU-29 es un rectángulo. Ninguna otra pantalla lleva este control; los gestos del marco de HU-29 se reutilizan por composición, no por copia.
- **Puntos**: 5.

## 3. `:domain`
```kotlin
data class Corner(val x: Float, val y: Float)                                   // 0f..1f sobre la imagen orientada
data class Quad(val topLeft: Corner, val topRight: Corner, val bottomRight: Corner, val bottomLeft: Corner)
object QuadMath { fun default(): Quad; fun drag(quad: Quad, which: QuadCorner, to: Corner): Quad /* AC3: convexo, ≥ 10 %, dentro */; fun nudge(...): Quad; fun outputSize(quad: Quad, imageW: Int, imageH: Int): Size }
data class ScanPage(val imageUri: String, val quad: Quad)                       // una página; ScanSession(pages: List<ScanPage>) con append() para HU-31
interface PerspectiveCorrector { suspend fun correct(page: ScanPage): Result<CaptureTarget, ScanError> }   // JPEG del rectángulo
sealed interface ScanError { Unreadable; OutOfMemory; Storage(DataError.Local) }
class ScanDocumentUseCase(corrector, composer /* PdfComposer de HU-32 */, store)   // corrige y compone; borra la foto
```
## 4. `:data`
- `MatrixPerspectiveCorrector`: lee EXIF, decodifica con `inSampleSize` (potencia de 2, lado largo ≤ 3508), `Matrix.setPolyToPoly` de las 4 esquinas al rectángulo de salida (lado largo ≤ 3508), `Bitmap.createBitmap` + `drawBitmap`, JPEG 95 en `cache/camera/`. No borra el original: lo borra `ScanDocumentUseCase` cuando el PDF ya existe, para que un fallo del PDF deje reintentar. «Sin corregir» también pasa por el corrector (con el cuadrilátero entero), que es donde la foto se endereza según EXIF. `OutOfMemoryError` → `OutOfMemory`.
- `PdfComposer` (HU-32) con `PdfPage.File(uri)`. Koin: constructor DSL en `libraryDataModule`.

## 5. `:presentation`
- `screens/scan/` (`ScanScreen` + `ScanContent`, `ScanViewModel`, `interactions/`, `mappers/`, `components/`: `QuadFrame`, `QuadHandle`), `ScanKey`; entrada «Escanear» en `AddDocumentSheet`. `LibraryUiAction.OnScanClick`, efecto `NavigateToScan`. El flujo de permiso y la cámara se reutilizan de HU-23 (el lanzador de cámara queda en la pantalla; permiso, `Context` y `Locale` en `rememberLibraryState`).
- Estado de las esquinas en `SavedStateHandle` (AC9). Textos e iconos en `:core:ui` con `CoreUiR` (`library_scan`, `scan_title`, `scan_confirm`, `scan_skip`, `scan_error`, acciones de TalkBack…, icono `ic_scan`).

## 6. Pruebas
- Cloud (JVM): `QuadMathTest` (convexidad, mínimo, límites, nudge, tamaño de salida), `ScanDocumentUseCaseTest`, `ScanViewModelTest` (AC1 a AC9 con simulados), `LibraryViewModelTest`, Konsist.
- Solo en el móvil de Toms: perspectiva real (documento en ángulo), EXIF, tamaño del PDF, gestos, TalkBack.
- Local (Toms, antes de fusionar): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` y recorrido manual. QA (a) en `docs/pruebas/HU-30.md`.

## 7. Riesgos
- Calidad: la perspectiva a mano exige esquinas precisas; sin lupa en esta versión (se valorará si Toms la pide).
- Tamaño del PDF y memoria, como en HU-32.
- Gestos de Compose y `semantics { customActions }`: a verificar en el código de androidx.

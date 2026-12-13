# Feature Spec: HU-29 · Recortar la foto antes de guardarla

- **Status**: `APPROVED` (Toms, 2026-12-13: solo cámara, marco libre, sin girar, pantalla propia, JPEG 95 y se guarda solo el recorte)
- **User Story & Branch**: `HU-29` → `HU-29-recortar-foto` (sale de `sprint/12`, PR hacia `sprint/12`). En paralelo con `chore-iconos-core-ui` (tocan archivos distintos salvo los `R.drawable` de las pantallas).
- **Slug**: `HU-29-recortar-foto`
- **Feature Footprint**: `FULL_STACK`
- **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`
- **Diseño**: `docs/design/mockups/HU-29.html` (aprobado)
- **Last Updated**: `2026-12-13`

---

## 1. Problema y objetivos

Con HU-23 la foto se guarda entera. Toms quiere recortarla antes de guardar para que solo se guarde lo que se quiere. Decisiones de Toms (2026-12-13): solo con fotos de la cámara (galería y archivos no cambian), marco libre, sin girar, pantalla de recorte propia (sin librería) y el escaneo va al sprint 13.

Flujo: «Hacer foto» → cámara → **recorte** → «Datos del documento» → guardar.

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: Al aceptar la foto en la cámara se abre la pantalla de recorte con la foto (ya derecha, según su orientación) y un marco que al empezar cubre toda la imagen. No se pasa a «Datos del documento» todavía.
- [ ] AC2: El marco se ajusta arrastrando cada esquina, cada borde o el interior (para moverlo). No puede salir de la imagen ni quedar más pequeño que el 10 % de cada lado. Lo de fuera del marco se ve atenuado.
- [ ] AC3: «Recortar» abre «Datos del documento» con la vista previa recortada (nombre «Foto <fecha>» como en HU-23); al guardar, la imagen guardada es exactamente la zona del marco, a la resolución original.
- [ ] AC4: «Sin recortar» abre «Datos del documento» con la foto entera. «Recortar» con el marco sin tocar da el mismo resultado.
- [ ] AC5: Atrás o «Cancelar» en el recorte vuelve a la biblioteca sin guardar nada y borra la foto temporal.
- [ ] AC6: La foto original se descarta al recortar: solo existe el recorte (y se cifra al guardar, como HU-23/HU-26). Nunca queda una copia sin cifrar tras guardar, cancelar o abandonar «Datos» (AC5 de HU-23 sigue valiendo).
- [ ] AC7: Si no se puede recortar (memoria, sin espacio, foto ilegible) sale el aviso «No se pudo recortar la foto»; sigues en el recorte y «Sin recortar» sigue funcionando.
- [ ] AC8: Girar el móvil o que Android mate la app con el recorte abierto conserva el marco, o vuelve a la biblioteca sin sobrantes.
- [ ] AC9: Accesibilidad: cada asa del marco mide al menos 48 dp; con TalkBack, el marco expone acciones personalizadas para mover cada borde hacia dentro o hacia fuera (pasos del 5 %) y anuncia el tamaño («Recorte: 80 % del ancho, 70 % del alto»).
- [ ] AC10: Galería y archivos siguen yendo directo a «Datos del documento», sin recorte.

### Fuera de alcance (YAGNI)
- Girar o voltear, proporciones fijas, detección automática de bordes, corrección de perspectiva y varias páginas (el escaneo del sprint 13).
- Recortar imágenes de galería o archivos, o editar la foto de un documento ya guardado.
- Ampliar con pellizco dentro de la pantalla de recorte (el marco se ajusta con las asas).

---

## 2. Aprobaciones YELLOW y decisiones para Toms
- **Sin YELLOW**: sin dependencias nuevas (se usan `BitmapRegionDecoder`, `Bitmap`, `android.media.ExifInterface`, API 24+, minSdk 26), sin manifiesto (el recorte se escribe en `cache/camera/`, ya expuesto por el `FileProvider` de HU-23, y no hace falta URI nueva), sin Gradle ni Room.
- **Decisión 1 (calidad)**: el recorte se guarda como JPEG de calidad 95 (la foto de la cámara ya es JPEG). Hay una recompresión mínima. ¿Te vale?
- **Decisión 2 (original)**: leí «guardar exactamente lo que se quiere» como que la foto original no se guarda. Confírmalo al aprobar.
- **Nuevo patrón de interfaz (regla de la retro del sprint 8)**: arrastrar asas sobre una imagen no existe en otra pantalla (el «≡» de reordenar categorías es otro control). Ninguna otra pantalla lleva este control.
- **Puntos**: 5 propuestos (pantalla de recorte con gestos y accesibilidad, recorte de la imagen sin pérdida de memoria, navegación y limpieza de temporales). Si prefieres partirla, el recorte sin accesibilidad personalizada sería 3 y la accesibilidad otro 2, pero la accesibilidad no se puede dejar para después (regla del proyecto).

---

## 3. `:domain`
```kotlin
data class CropRect(val left: Float, val top: Float, val right: Float, val bottom: Float) // 0f..1f sobre la imagen ya orientada
// Reglas puras (AC2, AC4): ≥ 10 % por lado, dentro de 0..1, FULL = (0,0,1,1), isFull
enum class CropHandle { TopLeft, Top, TopRight, Right, BottomRight, Bottom, BottomLeft, Left, Inside }
object CropMath { fun drag(rect: CropRect, handle: CropHandle, dx: Float, dy: Float): CropRect; fun nudge(rect: CropRect, edge: Edge, delta: Float): CropRect }

sealed interface CropPhotoError { data object Unreadable; data object OutOfMemory; data class Storage(val error: DataError.Local) }
interface PhotoCropper { suspend fun crop(sourceUri: String, rect: CropRect): Result<CaptureTarget, CropPhotoError> }   // escribe en cache/camera/ y borra el original
class CropPhotoUseCase(cropper, discardStore)   // rect.isFull → devuelve el mismo uri sin tocar nada (AC4)
```
## 4. `:data`
- `BitmapPhotoCropper`: lee la orientación EXIF; transforma el rectángulo normalizado a coordenadas del archivo; `BitmapRegionDecoder` decodifica solo esa zona; rota según EXIF; comprime JPEG 95 en un archivo nuevo de `cache/camera/` (vía `CameraCaptureStore`); borra el original con éxito. `OutOfMemoryError` → `OutOfMemory`; fallo de E/S → `Storage`. Con `safeLocalCall`.
- Koin: registrado en `libraryDataModule` (constructor DSL).

## 5. `:presentation` (MVI-Lite)
- `screens/crop/` (`CropScreen` + `CropContent`, `CropViewModel`, `interactions/`, `mappers/`, `components/` con una `@Composable` por archivo: `CropFrame`, `CropHandleSlot`) y `CropKey` en `navigation/`. Resultado hacia «Datos» por la misma `DocumentDetailsKey(sourceUri, suggestedName, categoryId)`.
- `LibraryUiEffect.NavigateToDocumentDetails` tras la cámara pasa a `NavigateToCrop(photoUri, suggestedName, categoryId)`; la ruta de galería y archivos no cambia (AC10).
- `CropUiState(photoUri, rect, isSaving, error)`; `CropUiAction`: `OnHandleDrag(handle, dx, dy)`, `OnNudge(edge, delta)`, `OnCropClick`, `OnSkipClick`, `OnCancelClick`. El marco vive en `SavedStateHandle` (AC8).
- El tamaño de la imagen en pantalla y la densidad (`Density`) se leen en `rememberCropState`, no en la pantalla (regla de Toms). El arrastre usa `detectDragGestures` por asa.
- Textos nuevos en `:core:ui` (`strings_library.xml`, es y en): `crop_title`, `crop_confirm`, `crop_skip`, `crop_cancel`, `crop_error`, `crop_frame_description`, `crop_move_edge_in/out` por borde.
- Descarte del temporal: ya lo hacen `DocumentDetailsViewModel` y el barrido de la biblioteca (HU-23); `CropViewModel` descarta al cancelar.

## 6. Pruebas
- Cloud (JVM): `CropMathTest` (arrastres, límites, mínimo 10 %, nudge), `CropPhotoUseCaseTest`, `CropViewModelTest` (AC1 a AC8 con un `PhotoCropper` simulado), `LibraryViewModelTest` (cámara va a recorte, galería no), Konsist (una `@Composable` por archivo).
- El recorte de píxeles (`BitmapPhotoCropper`), `BitmapRegionDecoder`, EXIF y los gestos solo se prueban en el móvil de Toms.
- Local (Toms, obligatorio antes de fusionar): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`; en el móvil: recorte vertical y horizontal, foto apaisada y con el móvil girado al hacerla (EXIF), recorte mínimo, mover el marco, «Sin recortar», cancelar, girar el móvil con el recorte abierto, TalkBack, y que `cache/camera/` quede vacío.
- QA (a) en `docs/pruebas/HU-29.md`, un caso por AC.

## 7. Riesgos
- Fotos de 12 a 50 MP: se decodifica solo la región y, para mostrarla, una versión reducida (`inSampleSize`); nunca la imagen completa en memoria.
- Orientación EXIF: error típico (recorte desplazado 90°). Se cubre con una prueba manual en el móvil con el dispositivo girado.
- Gestos de arrastre sobre las asas: APIs de Compose a verificar contra el código de androidx (`detectDragGestures`, `pointerInput`, `semantics { customActions }`), porque la nube no compila Compose.

## 8. Ajustes de implementación (sin cambiar el alcance)
- `PhotoCropper.crop` y `CropPhotoUseCase` devuelven el `uri` (`String`) del recorte, igual que `CameraCaptureStore`; no hay `CaptureTarget`. El recorte lo escribe `BitmapPhotoCropper` con `CameraCaptureStore.createTarget()` y descarta el original con `discard`, sin una `discardStore` aparte en el caso de uso.
- `CropRect.MIN_SIDE = 0,1`; `CropMath.NUDGE_STEP = 0,05`; `nudge` con delta positivo agranda el marco y negativo lo encoge.
- Añadida `CropUiAction.OnPhotoLoadFailed`: si el sistema borró la foto de la caché tras matar la app, el recorte se cierra y vuelve a la biblioteca (AC8).
- El área táctil de las asas y los tamaños salen de `MaterialTheme.sizes` (`cropTouchTarget` 48 dp) y el atenuado de `viewerColors.cropScrim`.
- Textos nuevos en `:core:ui` (`strings_library.xml`, es y en); «Cancelar» de la flecha reutiliza `action_cancel`.


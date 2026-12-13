# Feature Spec: HU-23 · Hacer una foto a un documento y guardarla

- **Status**: `DRAFT` (pendiente de aprobación de Toms)
- **User Story & Branch**: `HU-23` → `HU-23-foto-documento` (sale de `sprint/11`, PR hacia `sprint/11`). En paralelo con `chore-textos-core-ui`.
- **Slug**: `HU-23-foto-documento`
- **Feature Footprint**: `FULL_STACK`
- **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation` (manifiesto en `:feature:library:presentation`; sin cambios en Gradle ni en Room)
- **Diseño**: `docs/design/mockups/HU-23.html` (pendiente de aprobación)
- **Last Updated**: `2026-12-13`

---

## 1. Problema y objetivos

Hoy, para guardar un documento en papel hay que hacerle la foto con otra app e importarla. HU-23 añade «Hacer foto» a la hoja «Añadir»: abre la cámara del sistema, y la foto aceptada sigue el mismo camino que una imagen de la galería (HU-10): «Datos del documento» → guardar como imagen dentro de la app.

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: Biblioteca → «Añadir» → «Hacer foto» abre la cámara del sistema, sin pedir permisos propios.
- [ ] AC2: Con la foto aceptada, se abre «Datos del documento» con la vista previa de la foto y el nombre propuesto «Foto <fecha>» (por ejemplo «Foto 13 dic 2026»; en inglés «Photo Dec 13, 2026»). Se puede editar y sigue siendo obligatorio.
- [ ] AC3: Al guardar, la foto queda como imagen cifrada dentro de la app (igual que HU-10/HU-26) y su tarjeta aparece en la biblioteca.
- [ ] AC4: Si cancelo la cámara, vuelvo a la biblioteca sin cambios y sin archivos sobrantes.
- [ ] AC5: La foto no aparece en la galería del móvil. Tras guardar, cancelar o abandonar «Datos del documento», no queda ninguna copia temporal sin cifrar.
- [ ] AC6: Si el móvil no tiene cámara, la opción «Hacer foto» no aparece. Si tiene cámara pero no hay app de cámara que responda, se muestra el aviso «No se puede abrir la cámara» y no se guarda nada.
- [ ] AC7: Volver de la cámara no bloquea la app (misma regla que los selectores, DEF-11).

### Fuera de alcance (YAGNI)
- Recorte de bordes, corrección de perspectiva y PDF: es el escaneo (otra historia de INI-4).
- Cámara propia con CameraX, varias fotos seguidas, flash o enfoque propios: se usa la cámara del sistema.
- Cifrado de la foto durante la captura: la cámara del sistema escribe el archivo, no podemos cifrarlo antes (ver §2, riesgo aceptable pendiente de tu OK).

---

## 2. Aprobaciones YELLOW y decisiones para Toms

- **Manifiesto (YELLOW)**: se añaden en `:feature:library:presentation` (se fusionan en la app):
  - `<provider>` de `androidx.core.content.FileProvider` (`exported=false`, `grantUriPermissions=true`, autoridad `${applicationId}.camerafiles`) con `res/xml/camera_paths.xml` que expone solo `cache/camera/`.
  - `<uses-feature android:name="android.hardware.camera.any" android:required="false"/>` para que Play Store no oculte la app a móviles sin cámara.
  - **Sin** permiso `CAMERA` (la cámara del sistema hace la captura). `ManifestPolicyTest` se amplía para fijarlo: ningún `uses-permission` salvo los ya existentes.
- **Gradle / dependencias**: ninguna nueva. `FileProvider` ya viene en `androidx.core`.
- **Room**: sin cambios (versión 3).
- **Decisión 1 (privacidad)**: la cámara escribe la foto en claro en `cache/camera/` (almacenamiento privado de la app, no visible para otras apps ni en la galería). Se borra al guardar, al cancelar, al abandonar «Datos» y, por si la app muere a mitad, al abrir la biblioteca (barrido de `cache/camera/`). Hay unos segundos en que existe sin cifrar. Es la misma clase de excepción que la miniatura del PDF en HU-26. ¿Lo aceptas?
- **Decisión 2 (nombre)**: leí tu «sí» como «nombre sugerido «Foto <fecha>»». Confírmalo al aprobar.
- **Otras pantallas con el mismo control**: «Hacer foto» solo va en la hoja «Añadir» de la biblioteca. «Editar documento» (HU-14) no cambia el archivo. No hay otra pantalla afectada.

---

## 3. `:domain`

```kotlin
// Sin modelos nuevos: la foto entra como ImportSource (URI content://) de tipo IMAGE.
interface CameraCaptureStore {            // puerto
    fun createCaptureTarget(): Result<CaptureTarget, DataError.Local>   // crea el archivo vacío en cache/camera/
    suspend fun discard(target: String)                                 // borra uno
    suspend fun clearAll()                                              // barrido (AC5)
}
data class CaptureTarget(val uri: String)   // content:// del FileProvider
class PrepareCameraCaptureUseCase(store)    // devuelve el destino o error
class DiscardCameraCaptureUseCase(store)    // idem discard / clearAll
```
`ImportDocumentUseCase` no cambia: tras guardar con éxito la presentación pide descartar el temporal.

## 4. `:data`
- `FileProviderCameraCaptureStore`: `File(cacheDir, "camera").mkdirs()`, `File.createTempFile("photo_", ".jpg", dir)`, `FileProvider.getUriForFile(...)`, con `safeLocalCall`. `clearAll` borra el contenido de la carpeta.
- Koin: registrado en `libraryDataModule` (constructor DSL).
- `importDocument` ya copia a `.part`, cifra y renombra (HU-26): sin cambios.

## 5. `:presentation` (MVI-Lite)
- `LibraryUiAction`: `OnTakePhotoClick`, `OnPhotoTaken(success: Boolean)`.
- `LibraryUiEffect`: `LaunchCamera(uri: String)`; `NavigateToDocumentDetails(sourceUri, suggestedName = «Foto <fecha>», categoryId)` reutilizado.
- `LibraryState` guarda el destino pendiente en `SavedStateHandle` (sobrevive a que Android mate el proceso mientras la cámara está abierta).
- `LibraryScreen`: lanzador `ActivityResultContracts.TakePicture()` con `externalLaunches.beforeLaunch()` (AC7). La disponibilidad de cámara (`FEATURE_CAMERA_ANY`) y el `Locale` de la fecha viven en `rememberLibraryState`, no en la pantalla (regla de Toms).
- `ActivityNotFoundException` al lanzar → `ShowError(«No se puede abrir la cámara»)`.
- `AddDocumentSheet`: opción «Hacer foto» (icono nuevo `ic_camera`), primera de la lista, oculta si no hay cámara. Textos nuevos en es/en: `library_take_photo`, `library_camera_unavailable`, `document_default_photo_name`.
- «Datos del documento»: al cancelar o guardar con éxito pide descartar el temporal (`DiscardCameraCaptureUseCase`).

## 6. Pruebas
- Cloud (JVM): casos de uso, `LibraryViewModelTest` (AC1, AC2, AC4, AC6, AC7), Konsist, `ManifestPolicyTest` ampliada.
- Local (Toms, obligatorio antes de fusionar por el manifiesto): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`, y en el móvil: foto y guardar, cancelar cámara, que no salga en la galería, matar la app con la cámara abierta, biblioteca sin sobrantes.
- QA (a) en `docs/pruebas/HU-23.md`, un caso por AC.

## 7. Riesgos
- Cámaras de algunos fabricantes devuelven `RESULT_OK` sin escribir el archivo: se trata como cancelación si el archivo mide 0 bytes.
- API nuevas a verificar contra el código de androidx antes de fusionar: `TakePicture`, `FileProvider.getUriForFile`, `FEATURE_CAMERA_ANY` (API 17+, minSdk 26 ok).

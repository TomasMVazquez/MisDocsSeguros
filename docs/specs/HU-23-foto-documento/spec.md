# Feature Spec: HU-23 · Hacer una foto a un documento y guardarla

- **Status**: `APPROVED` v2 (Toms, 2026-12-13: «vale aprobado todo»; permiso de cámara dentro de HU-23)
- **User Story & Branch**: `HU-23` → `HU-23-foto-documento` (sale de `sprint/11`, PR hacia `sprint/11`). En paralelo con `chore-textos-core-ui`.
- **Slug**: `HU-23-foto-documento`
- **Feature Footprint**: `FULL_STACK`
- **Data Archetype**: `LOCAL_ONLY`
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation` (manifiesto en `:feature:library:presentation`; sin cambios en Gradle ni en Room)
- **Diseño**: `docs/design/mockups/HU-23.html` (aprobado)
- **Last Updated**: `2026-12-13`

---

## 1. Problema y objetivos

Hoy, para guardar un documento en papel hay que hacerle la foto con otra app e importarla. HU-23 añade «Hacer foto» a la hoja «Añadir»: abre la cámara del sistema, y la foto aceptada sigue el mismo camino que una imagen de la galería (HU-10): «Datos del documento» → guardar como imagen dentro de la app.

### Criterios de aceptación *(siembran las pruebas RED)*
- [ ] AC1: Biblioteca → «Añadir» → «Hacer foto» pide el permiso de cámara si aún no está concedido y, con el permiso, abre la cámara del sistema.
- [ ] AC2: Con la foto aceptada, se abre «Datos del documento» con la vista previa de la foto y el nombre propuesto «Foto <fecha>» (por ejemplo «Foto 13 dic 2026»; en inglés «Photo Dec 13, 2026»). Se puede editar y sigue siendo obligatorio.
- [ ] AC3: Al guardar, la foto queda como imagen cifrada dentro de la app (igual que HU-10/HU-26) y su tarjeta aparece en la biblioteca.
- [ ] AC4: Si cancelo la cámara, vuelvo a la biblioteca sin cambios y sin archivos sobrantes.
- [ ] AC5: La foto no aparece en la galería del móvil. Tras guardar, cancelar o abandonar «Datos del documento», no queda ninguna copia temporal sin cifrar.
- [ ] AC6: Si el móvil no tiene cámara, la opción «Hacer foto» no aparece. Si tiene cámara pero no hay app de cámara que responda, se muestra el aviso «No se puede abrir la cámara» y no se guarda nada.
- [ ] AC7: Volver de la cámara, del diálogo de permiso o de Ajustes no bloquea la app (misma regla que los selectores, DEF-11).
- [ ] AC8: Primera vez: «Hacer foto» muestra el diálogo del sistema de permiso de cámara. Si lo concedo, se abre la cámara directamente. Las veces siguientes, con el permiso ya concedido, no se vuelve a pedir.
- [ ] AC9: Si lo deniego, vuelvo a la biblioteca con el aviso «Necesito el permiso de cámara para hacer la foto» y no pasa nada más. Al tocar «Hacer foto» otra vez, se vuelve a pedir.
- [ ] AC10: Si lo denegué de forma permanente (el sistema ya no muestra el diálogo), «Hacer foto» muestra un diálogo «El permiso de cámara está desactivado» con «Abrir ajustes» y «Cancelar». «Abrir ajustes» lleva a la pantalla de la app en Ajustes del sistema; al volver sin concederlo no pasa nada.
- [ ] AC11: Si el permiso se concede desde Ajustes y vuelvo, tocar «Hacer foto» abre la cámara sin pedir nada.

### Fuera de alcance (YAGNI)
- Recorte de bordes, corrección de perspectiva y PDF: es el escaneo (otra historia de INI-4).
- Cámara propia con CameraX, varias fotos seguidas, flash o enfoque propios: se usa la cámara del sistema.
- Cifrado de la foto durante la captura: la cámara del sistema escribe el archivo, no podemos cifrarlo antes (ver §2, riesgo aceptable pendiente de tu OK).

---

## 2. Aprobaciones YELLOW y decisiones para Toms

- **Manifiesto (YELLOW)**: se añaden en `:feature:library:presentation` (se fusionan en la app):
  - `<uses-permission android:name="android.permission.CAMERA"/>` (decisión de Toms: el permiso se pide siempre). Importante: con `CAMERA` declarado en el manifiesto, `ACTION_IMAGE_CAPTURE` lanza `SecurityException` si la app no lo tiene concedido, así que la app nunca lanza la cámara sin comprobarlo antes.
  - `<provider>` de `androidx.core.content.FileProvider` (`exported=false`, `grantUriPermissions=true`, autoridad `${applicationId}.camerafiles`) con `res/xml/camera_paths.xml` que expone solo `cache/camera/`.
  - `<uses-feature android:name="android.hardware.camera.any" android:required="false"/>` para que Play Store no oculte la app a móviles sin cámara.
  - `ManifestPolicyTest` se amplía: el único `uses-permission` permitido es `CAMERA` (sigue sin `INTERNET`). El README y `docs/vision.md` (apartado de permisos) se actualizan: la app pasa de «sin permisos» a «solo cámara, pedido al hacer una foto».
- **Historia previa para el permiso**: no hace falta. El permiso solo se usa aquí, es parte del mismo flujo y no se puede probar sin él. Va dentro de HU-23, que sube a **3 puntos**.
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
- `LibraryUiAction`: `OnTakePhotoClick`, `OnCameraPermissionResult(granted: Boolean)`, `OnPhotoTaken(success: Boolean)`, `OnOpenAppSettingsClick`, `OnPermissionDialogDismiss`.
- `LibraryUiEffect`: `RequestCameraPermission`, `LaunchCamera(uri: String)`, `OpenAppSettings`; `NavigateToDocumentDetails(sourceUri, suggestedName = «Foto <fecha>», categoryId)` reutilizado.
- `LibraryState` guarda el destino pendiente en `SavedStateHandle` (sobrevive a que Android mate el proceso mientras la cámara está abierta).
- Flujo del permiso (en el ViewModel, lógica pura): `OnTakePhotoClick` → si está concedido, prepara el destino y emite `LaunchCamera`; si no, `RequestCameraPermission`. Resultado denegado: si el sistema aún permite pedirlo (`shouldShowRequestPermissionRationale`), aviso de AC9; si no, estado `showCameraSettingsDialog = true` (AC10). El estado del permiso lo lee `rememberLibraryState` (`checkSelfPermission`, `shouldShowRequestPermissionRationale`), no la pantalla.
- `LibraryScreen`: lanzadores `RequestPermission()` y `TakePicture()`, y `OpenAppSettings` con `Settings.ACTION_APPLICATION_DETAILS_SETTINGS` (`package:` de la app); los tres llaman a `externalLaunches.beforeLaunch()`. Lanzador `ActivityResultContracts.TakePicture()` con `externalLaunches.beforeLaunch()` (AC7). La disponibilidad de cámara (`FEATURE_CAMERA_ANY`) y el `Locale` de la fecha viven en `rememberLibraryState`, no en la pantalla (regla de Toms).
- `ActivityNotFoundException` al lanzar → `ShowError(«No se puede abrir la cámara»)`.
- `AddDocumentSheet`: opción «Hacer foto» (icono nuevo `ic_camera`), primera de la lista, oculta si no hay cámara. Textos nuevos en es/en: `library_take_photo`, `library_camera_unavailable`, `document_default_photo_name`, `camera_permission_denied`, `camera_permission_settings_title`, `camera_permission_settings_body`, `camera_open_settings`.
- «Datos del documento»: al cancelar o guardar con éxito pide descartar el temporal (`DiscardCameraCaptureUseCase`).

## 6. Pruebas
- Cloud (JVM): casos de uso, `LibraryViewModelTest` (AC1, AC2, AC4, AC6 a AC11, con un permiso simulado), Konsist, `ManifestPolicyTest` ampliada.
- Local (Toms, obligatorio antes de fusionar por el manifiesto): `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`, y en el móvil: primera vez con permiso concedido, denegado, denegado permanente y Abrir ajustes, foto y guardar, cancelar cámara, que no salga en la galería, matar la app con la cámara abierta, biblioteca sin sobrantes.
- QA (a) en `docs/pruebas/HU-23.md`, un caso por AC.

## 7. Riesgos
- Cámaras de algunos fabricantes devuelven `RESULT_OK` sin escribir el archivo: se trata como cancelación si el archivo mide 0 bytes.
- API nuevas a verificar contra el código de androidx antes de fusionar: `TakePicture`, `RequestPermission`, `Settings.ACTION_APPLICATION_DETAILS_SETTINGS`, `FileProvider.getUriForFile`, `FEATURE_CAMERA_ANY` (API 17+, minSdk 26 ok).

## 8. Ajustes de implementación (sin cambio de alcance)

- El manifiesto va en `:app` (no en `:feature:library:presentation`, que no tiene manifiesto propio): así `ManifestPolicyTest`, que lee el manifiesto de `:app`, vigila el permiso y el `FileProvider`. `camera_paths.xml` está en `app/src/main/res/xml/`.
- Gradle: `:feature:library:data` añade `libs.androidx.core.ktx` (ya está en el catálogo) para `FileProvider.getUriForFile`.
- «Datos del documento» descarta la foto temporal en el ViewModel (al guardar y al cerrar). El botón atrás pasa por «Cerrar» para que también la descarte.
- `externalLaunches.beforeLaunch()` se llama para la cámara y para Ajustes, que paran la actividad. No para el diálogo de permiso: es una ventana translúcida que no la para, y la marca de «vuelta de un selector» se quedaría puesta y saltaría un bloqueo real después. Si en el móvil de Toms ese diálogo bloquea la app al volver (AC7), se revisa en un DEF.
- «Hacer foto» se oculta con `LibraryUiState.canTakePhoto`, que rellena la pantalla desde `LibraryState` (`FEATURE_CAMERA_ANY`).
- Límites aceptados (Reviewer): `discard` borra un archivo pequeño en el hilo principal; y el barrido al crear la biblioteca no toca «Datos del documento» porque la biblioteca no se recrea mientras «Datos» está encima. README y `docs/vision.md` no mencionaban «sin permisos», así que solo cambia `docs/architecture.md`.

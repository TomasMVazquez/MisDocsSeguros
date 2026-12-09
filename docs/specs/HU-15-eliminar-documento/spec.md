# Feature Spec: HU-15 · Eliminar un documento

- **Status**: `APPROVED` (aprobada por Toms el 2026-12-09)
- **Slug**: `HU-15-eliminar-documento`
- **Historia**: HU-15 (épica EP-7, iniciativa INI-3) — `docs/historias/INI-3.md`
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY` (ADR-0002)
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`
- **Rama**: `HU-15-eliminar-documento` (sale de `sprint/06` en 2b2965e, PR hacia `sprint/06`). En paralelo con HU-19 y HU-12.
- **Diseño**: `docs/design/mockups/HU-15.html` (aprobado el 2026-12-09: el menú ⋮ solo tiene «Eliminar» hasta HU-14)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-compose-ui`, `compose-accessibility`, `android-error-handling`, `android-di-koin`, `android-testing` (AGENTS.md §6)
- **Last Updated**: `2026-12-09`

---

## 1. Problema y objetivos

Hoy un documento guardado no se puede quitar. HU-15 añade a cada tarjeta un menú ⋮ con «Eliminar» y una confirmación; al confirmar se borran la fila de Room y el archivo del almacenamiento interno.

### Criterios de aceptación (de HU-15) *(cada uno siembra pruebas RED)*
- [ ] AC1: Al abrir el menú de un documento y elegir «Eliminar» se ve una confirmación con su nombre que avisa de que no se puede deshacer.
- [ ] AC2: Al confirmar, el documento ya no aparece en la biblioteca y su archivo y su miniatura se han borrado del almacenamiento de la app.
- [ ] AC3: Al cancelar, se cierra la confirmación y no cambia nada.

Del mockup aprobado: si el borrado falla, aviso abajo («No se pudo eliminar el documento») y el documento sigue en la lista.

### Sobre la «miniatura»
La app no guarda una miniatura aparte: la tarjeta la dibuja Coil desde el propio archivo (imagen o primera página del PDF) y solo la guarda en su caché de memoria. Al borrar el archivo no queda ninguna miniatura en el almacenamiento (Coil no escribe en disco las imágenes de archivos locales). La copia en RAM desaparece al cerrar la app o cuando Coil necesita memoria, y ya no se puede ver porque la tarjeta no existe.

### Fuera de alcance (YAGNI)
- «Editar» en el menú (HU-14). Eliminar desde el visor.
- Deshacer, papelera o borrado de varios documentos a la vez.
- Pruebas de interfaz Compose (dependencias nuevas, como en HU-7, HU-10 y HU-18): el menú, el diálogo y la pulsación larga se prueban a mano en la prueba conjunta de `sprint/06`.

---

## 2. Aprobaciones YELLOW necesarias

- [x] Dependencias, módulos, `build-logic`, manifiesto: **ninguno**.
- [x] Room: **sin cambios de esquema**. Solo una consulta nueva en `DocumentDao` (`LibraryDatabase` sigue en la versión 1), así que no hace falta compilación local antes de fusionar.

---

## 3. Contratos de `:domain`

```kotlin
interface DocumentRepository {
    // … (HU-10, HU-11, HU-18)
    /** Removes the file and then the row. Deleting a document that no longer exists succeeds. */
    suspend fun deleteDocument(id: DocumentId): EmptyResult<DataError.Local>
}
```

| UseCase | Entrada | Salida | Responsabilidad |
| :--- | :--- | :--- | :--- |
| `DeleteDocumentUseCase` | `DocumentId` | `EmptyResult<DataError.Local>` | Borra el documento (AC2) |

No hace falta un error propio: la pantalla muestra el mismo aviso para cualquier fallo.

---

## 4. `:data`

- `DocumentDao.deleteById(id: String): Int` (`DELETE FROM documents WHERE id = :id`).
- `RoomDocumentRepository.deleteDocument(id)`:
  1. Busca la fila (`safeLocalCall`). Si no existe → `Success` (ya está borrado).
  2. Borra el archivo con `fileStorage.delete(filePath)`. Si falla → devuelve el error y **no toca la fila**: el documento sigue en la lista y se puede reintentar.
  3. Borra la fila (`safeLocalCall`). Si falla, la fila queda sin archivo (la tarjeta muestra el icono genérico) y un nuevo intento termina el borrado, porque borrar un archivo que ya no existe no es un error.
  - Orden elegido: archivo primero. El orden inverso podría dejar un archivo huérfano que el usuario ya no ve ni puede borrar, justo lo que la historia quiere evitar.
  - También borra el `.part` que pudiera quedar de una importación interrumpida con el mismo id (defensivo, sin coste).
- `Observe` ya emite la lista nueva desde Room, así que la tarjeta desaparece sola (AC2).
- Koin: `factoryOf(::DeleteDocumentUseCase)` en `libraryPresentationModule`; `KoinGraphVerificationTest` lo cubre.

---

## 5. `:presentation` (`screens/library/`)

### Estado y acciones (MVI-Lite)
```kotlin
@Immutable data class LibraryUiState(
    // … (actuales)
    val menuDocumentId: String? = null,                 // tarjeta con el menú ⋮ abierto
    val pendingDeletion: PendingDeletionUi? = null,     // confirmación visible (AC1)
    val isDeleting: Boolean = false,                    // botones desactivados mientras borra
)
@Immutable data class PendingDeletionUi(val id: String, val name: String)

sealed interface LibraryUiAction {
    // … (actuales)
    data class OnDocumentMenuClick(val id: String)   // botón ⋮ o pulsación larga
    data object OnDocumentMenuDismiss
    data class OnDeleteDocumentClick(val id: String) // «Eliminar» del menú
    data object OnDeleteConfirm
    data object OnDeleteCancel
}
// LibraryUiEffect.ShowError(UiText) ya existe y se reutiliza para el fallo.
```
- `LibraryViewModel` recibe `DeleteDocumentUseCase`:
  - `OnDocumentMenuClick(id)` → `menuDocumentId = id`; `OnDocumentMenuDismiss` → `null`.
  - `OnDeleteDocumentClick(id)` → cierra el menú y abre la confirmación con el nombre de esa tarjeta (AC1).
  - `OnDeleteCancel` → cierra la confirmación sin llamar al caso de uso (AC3).
  - `OnDeleteConfirm` → `isDeleting = true`, llama a `DeleteDocumentUseCase`; con éxito cierra la confirmación (AC2); con fallo cierra la confirmación y envía `ShowError("No se pudo eliminar el documento")`. Un segundo `OnDeleteConfirm` mientras borra se ignora.
  - Si el documento de la confirmación desaparece de la lista (por ejemplo, borrado por otra vía), la confirmación se cierra.

### Componentes
- `DocumentCard`: botón ⋮ a la derecha (`IconButton`, zona táctil de 48 dp) y pulsación larga sobre la tarjeta (`combinedClickable`), los dos abren el menú. Tocar el resto de la tarjeta sigue abriendo el visor (HU-18). Con HU-19 todas las tarjetas se abren, así que todas usan `combinedClickable`.
- `components/DocumentMenu.kt`: `DropdownMenu` anclado al ⋮ con un solo elemento «Eliminar» con icono de papelera, en el color de error.
- `components/DeleteDocumentDialog.kt`: `AlertDialog` con título «¿Eliminar «<nombre>»?», texto «Se borrará de este móvil y no se puede deshacer.», «Cancelar» y «Eliminar» (en `colorScheme.error`).
- `LibraryScreen` no cambia: el `ShowError` ya pasa por `LibraryState.showMessage` (Context dentro del state holder, como pidió Toms).

### Accesibilidad (HU-7)
- El ⋮ se anuncia «Más opciones de <nombre>»; la pulsación larga tiene etiqueta de acción «Más opciones» para TalkBack.
- El diálogo recibe el foco (comportamiento de `AlertDialog`) y «Cancelar» va primero.
- Nada de `maxLines = 1`: un nombre largo en el título del diálogo usa las líneas que necesite.

### Textos nuevos (es + en)
`document_card_more_options` («Más opciones de %1$s» / «More options for %1$s»), `document_menu_delete` («Eliminar» / «Delete»), `delete_document_title` («¿Eliminar «%1$s»?» / «Delete “%1$s”?»), `delete_document_message` («Se borrará de este móvil y no se puede deshacer.» / «It will be removed from this phone and can't be undone.»), `action_cancel` («Cancelar» / «Cancel»), `delete_document_error` («No se pudo eliminar el documento» / «The document couldn't be deleted»).

---

## 6. TDD y pruebas

RED primero, en commits separados (AGENTS.md regla 2), con `given …, when …, then …` y bloques `// Given`, `// When`, `// Then`, ejecutadas en la nube con `kotlinc` + JUnit:
- `:feature:library:domain`: `DeleteDocumentUseCase` delega en el repositorio (éxito y error).
- `:feature:library:data` (DAO falso y carpeta temporal): fila y archivo → los dos borrados; sin fila → éxito sin tocar nada; fallo al borrar el archivo (ruta fuera de la raíz) → error y la fila sigue; fila sin archivo → éxito y fila borrada; fallo del DAO al borrar la fila → error.
- `:feature:library:presentation` (Turbine): menú abre y cierra; «Eliminar» abre la confirmación con el nombre (AC1); cancelar no llama al caso de uso (AC3); confirmar llama al caso de uso y cierra (AC2); fallo → `ShowError` y el documento sigue; doble confirmación → un solo borrado.
- Kover: ≥ 80 % en `:feature:library:domain`, ≥ 70 % global.
- QA (a) en `docs/pruebas/HU-15.md`: evidencia automática y casos manuales en PENDIENTE para la prueba conjunta de `sprint/06` (menú por ⋮ y por pulsación larga, confirmación, cancelar, borrado con la app cerrada y abierta de nuevo, TalkBack, español e inglés).

## 7. Riesgos

- **Choque con HU-12** (en paralelo): las dos tocan `LibraryContent`, `LibraryViewModel`, `LibraryUiState`, `LibraryUiAction`, `DocumentCard` y los `strings.xml`. La segunda en fusionarse trae `sprint/06` y resuelve los choques.
- **Borrado a medias** (archivo borrado, fila no): improbable (fallo de SQLite); queda una tarjeta sin miniatura que se borra al reintentar.

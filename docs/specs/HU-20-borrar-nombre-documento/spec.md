# Feature Spec: HU-20 · Borrar de una vez el nombre del documento

- **Status**: `APPROVED` (Toms, 2026-12-10: «✕» con cualquier texto y toque en «✕» toma el foco)
- **Historia y rama**: HU-20 (épica EP-7, iniciativa INI-3, `docs/historias/INI-3.md`) → `HU-20-borrar-nombre-documento` (sale de `sprint/08` en 24363f7, PR hacia `sprint/08`). En paralelo con HU-21.
- **Slug**: `HU-20-borrar-nombre-documento`
- **Feature Footprint**: `UI_ONLY` dentro de la feature `library` (solo `:presentation`; sin cambios en `:domain`, `:data`, Room ni `:app`)
- **Data Archetype**: `N/A` (no toca datos)
- **Target Modules**: `:feature:library:presentation`
- **Diseño**: `docs/design/mockups/HU-20.html` (aprobado el 2026-12-10)
- **Skills**: `android-presentation-mvi`, `android-compose-ui`, `compose-accessibility`, `android-testing` (AGENTS.md §6)
- **Last Updated**: 2026-12-10

---

## 1. Problema y objetivos

Para cambiar el nombre propuesto («IMG_2026…») hay que borrarlo letra a letra. HU-20 añade una «✕» al final del campo «Nombre» de «Datos del documento» que lo vacía de un toque. La pantalla es la misma al importar y al editar (`DocumentDetailsForm`), así que el cambio sirve a las dos.

### Criterios de aceptación *(cada uno siembra pruebas RED o verificación manual)*
- [ ] AC1: Con texto en el campo del nombre (importar y editar), aparece un «✕» al final del campo.
- [ ] AC2: Al tocar «✕», el nombre queda vacío, el campo conserva el foco y se ve la validación «El nombre es obligatorio» con «Guardar» desactivado (HU-10 y HU-14).
- [ ] AC3: Con el campo vacío no aparece el «✕».
- [ ] AC4: TalkBack anuncia «Borrar nombre» al llegar al «✕».

### Decisiones de diseño
- **Sin acción nueva.** «✕» envía `OnNameChange("")`, que ya guarda el nombre en `SavedStateHandle`, muestra el error de obligatorio y desactiva «Guardar» en las dos pantallas (`DocumentDetailsViewModel` y `EditDocumentViewModel`). Una acción propia sería duplicar esa regla (YAGNI).
- **Visibilidad en `DocumentDetailsUiState`**: `canClearName = !name.isNullOrEmpty()` (como `canSave`), para que la regla se pruebe sin Compose.
- **«✕» como `trailingIcon` de `OutlinedTextField`** con `IconButton` (48 dp), icono `R.drawable.ic_close` (el de la búsqueda de HU-13) y texto nuevo `document_details_name_clear` («Borrar nombre» / «Clear name»).
- **Foco (decidido por Toms):** al tocar «✕» el campo toma el foco y abre el teclado, aunque no lo tuviera. Un `FocusRequester` local en `DocumentDetailsForm`, como en `SearchField` (HU-13).
- Sin cambios en el ancho ni en la fila de acciones; sin comentarios en el código.

### Preguntas para Toms (antes de aprobar)
1. **Texto de solo espacios.** Propuesta: el «✕» aparece con cualquier texto, aunque sean solo espacios (así se pueden borrar de un toque). ¿Vale, o solo con texto visible?
2. **Teclado.** Si el campo no tenía el foco (por ejemplo, tras tocar «Cancelar» y volver), al tocar «✕» propongo que el campo tome el foco y abra el teclado, como en la búsqueda de HU-13. ¿Vale? (Es lo que el criterio pide: «con el foco».)

### Fuera de alcance (YAGNI)
- «✕» en otros campos (nombre de categoría, búsqueda ya lo tiene).
- Deshacer el borrado.
- Pruebas de interfaz Compose (dependencias nuevas, como en HU-7, HU-10 y HU-12).

---

## 2. Aprobaciones YELLOW necesarias
- [x] Dependencias: **ninguna**
- [x] Módulos Gradle / `build-logic`: **ninguno**
- [x] Esquema de Room: **ninguno**
- [x] `AndroidManifest.xml`: **ninguno**

## 3. `:domain` y 4. `:data`
Sin cambios.

## 5. `:presentation`
- `DocumentDetailsUiState`: `val canClearName: Boolean get() = !name.isNullOrEmpty()`.
- `DocumentDetailsForm`: `trailingIcon = if (state.canClearName) { IconButton(onClick = { onAction(OnNameChange("")) }) { Icon(ic_close, contentDescription = «Borrar nombre») } } else null`.
- `strings.xml` (en) y `values-es/strings.xml`: `document_details_name_clear`.
- No se cambian `UiAction`, `UiEffect` ni los ViewModel.

## 6. Pruebas (RED → GREEN, `given …, when …, then …`)
- `DocumentDetailsUiStateTest` (nuevo): con nombre, `canClearName` es true; con nombre vacío o `null`, false; con solo espacios, true.
- `DocumentDetailsViewModelTest` y `EditDocumentViewModelTest`: dado un nombre, al enviar `OnNameChange("")` (lo que hace «✕»), el nombre queda vacío, sale el error de obligatorio, `canClearName` es false y no se puede guardar.
- Verificación del «✕» en la composición, foco y TalkBack: manual, junta en `sprint/08` (QA (a) en `docs/pruebas/HU-20.md`).
- Se comprueba además `AccessibilityPolicyTest`, `HardcodedTextPolicyTest` y `TranslationsPolicyTest` de Konsist, y la API `OutlinedTextField.trailingIcon` / `IconButton` contra el código fuente de androidx.

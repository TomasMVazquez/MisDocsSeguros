# Revisión: PR #27 · HU-15

- Fecha: 2026-12-09
- Rama: `HU-15-eliminar-documento` → `sprint/06` (cabeza revisada: 4a5ca47).
- Reviewer: subagente de contexto limpio. Revisión estática del diff `origin/sprint/06...HEAD`, porque aquí no hay SDK de Android. He vuelto a ejecutar las pruebas JVM con `kotlinc` + JUnit (`/opt/jvmt/run.sh`) y pasan **103/103**: dominio, repositorio con DAO falso y carpeta temporal, y `LibraryViewModel` con stubs de lifecycle. He aplicado a mano las reglas de `ThemeTokensPolicyTest`, `AccessibilityPolicyTest`, `HardcodedTextPolicyTest` y `TranslationsPolicyTest` a los archivos cambiados y no hay infracciones: no hay colores ni `dp`/`sp` escritos a mano, ni `maxLines = 1`, `Ellipsis` o `contentDescription = ""`, ni textos literales fuera de las previews. Las 7 claves nuevas están en `values` y en `values-es`, sin duplicados.
- Veredicto: **SIN BLOQUEANTES** (0 bloqueantes y 6 mejoras)

## Puertas del framework (`.agents/skills/multi-agent-workflow/SKILL.md` §4)

1. Fidelidad al spec: OK, con una mejora (M1).
   - AC1: «Eliminar» abre la confirmación con el nombre y el aviso de que no se puede deshacer.
   - AC2: se borran el archivo (y el `.part`) y después la fila. Room emite la lista nueva, así que la tarjeta desaparece.
   - AC3: al cancelar, no se llama al caso de uso.
   - Si el borrado falla, aparece el aviso abajo (`ShowError` → `LibraryState.showMessage`) y el documento sigue en la lista.
   - El fuera de alcance se respeta: sin «Editar», sin deshacer, sin borrado múltiple, sin cambios de esquema ni dependencias.
   - Los textos coinciden con el mockup aprobado.
2. Pureza Onion: OK. `DeleteDocumentUseCase` y `DocumentRepository.deleteDocument` son Kotlin puro. La presentación no importa nada de `:data`.
3. UseCases obligatorios: OK. `LibraryViewModel` recibe `DeleteDocumentUseCase`.
4. Arquetipo `LOCAL_ONLY`: OK. Solo hay una consulta nueva en `DocumentDao`, `LibraryDatabase` sigue en la versión 1 y no hay red ni outbox.
5. Manejo de errores: OK. El repositorio usa `safeLocalCall` (que conserva `CancellationException`) y `FileStorage.delete`. Ningún error crudo llega a la presentación: el fallo se muestra como `UiText.StringResource(R.string.delete_document_error)`.
6. Compose, tema y accesibilidad: OK, con mejoras (M2, M3).
   - Hay un Composable por archivo (`DocumentMenu.kt`, `DeleteDocumentDialog.kt`).
   - Los colores salen de `colorScheme.error` y `onSurfaceVariant`.
   - El ⋮ es un `IconButton` de 48 dp con «Más opciones de <nombre>».
   - La pulsación larga tiene la etiqueta «Más opciones» para TalkBack, por `combinedClickable` o por `semantics { onLongClick }`.
   - «Cancelar» va antes que «Eliminar» en el `AlertDialog`, y el título no se recorta.
   - Ninguna pantalla lee `Context` ni `Locale`: `LibraryScreen` no cambia y el `Context` sigue en `LibraryState` (regla de Toms).
7. Grafo de Koin: OK. `factoryOf(::DeleteDocumentUseCase)` y `viewModelOf(::LibraryViewModel)` resuelven el parámetro nuevo. `KoinGraphVerificationTest` queda para la compilación local.
8. TDD, GIVEN-WHEN-THEN y cobertura: OK, con una mejora (M4).
   - El commit RED (6691e2f) va antes del GREEN (d403faa): 15 pruebas nuevas que fallaban por `TODO`.
   - Todas siguen el formato `given …, when …, then …` con bloques `// Given`, `// When`, `// Then`.
   - Se usan fakes escritos a mano, sin mocks.
   - Están cubiertos el caso feliz, «sin fila», ruta fuera de la raíz, fila sin archivo, fallo del DAO con reintento, `.part`, doble confirmación y desaparición del documento.
9. Seguridad: OK. `FileStorage.resolve` bloquea `../` (con prueba). No hay logs de rutas ni cambios en el manifiesto.

## Hallazgos

| Tipo | Archivo:línea | Problema | Propuesta |
| --- | --- | --- | --- |
| MEJORA (M1) | `core/data/…/storage/FileStorage.kt:89-95`, usado en `feature/library/data/…/repository/RoomDocumentRepository.kt:133-134` | `FileStorage.delete` ignora el `false` de `File.delete()`. Solo devuelve `Failure` si se lanza una excepción, por ejemplo con una ruta fuera de la raíz. Si el archivo no se puede borrar por un fallo real de E/S, `deleteDocument` recibe `Success` y borra la fila. Queda un archivo huérfano que nadie ve, justo lo que el spec §4.2 («Si falla → devuelve el error y no toca la fila») y AC2 quieren evitar. El riesgo es bajo en el almacenamiento interno, pero la garantía del spec solo se cumple hoy para `PERMISSION_DENIED`. | Con TDD, en `FileStorage.delete`: `val file = resolve(relativePath); if (!file.delete() && file.exists()) throw IOException("Delete failed")`. Un archivo que ya no existe sigue siendo éxito, como pide el spec para el reintento. Prueba RED en `RoomDocumentRepositoryTest`: `documents/abc.jpg` es una carpeta no vacía (`File.delete()` devuelve `false`) → `Failure` y la fila sigue. Los demás usos de `delete` (limpieza de la importación, líneas 86, 105, 113 y 114) ignoran el resultado, así que no les afecta. |
| MEJORA (M2) | `screens/library/components/DocumentCard.kt:70-79` | En las tarjetas que aún no se abren (PDF hasta HU-19), la pulsación larga usa `pointerInput { detectTapGestures(onLongPress) }`. A diferencia de `combinedClickable`, no hay vibración ni ondulación, así que el usuario no nota que la pulsación larga funcionó hasta que aparece el menú. Las tarjetas de imagen y las de PDF se comportan distinto. | Añadir `LocalHapticFeedback.current.performHapticFeedback(HapticFeedbackType.LongPress)` en `onLongPress`. Otra opción es usar `combinedClickable` también ahí cuando llegue HU-19 y desaparezca la rama. Revisarlo en la prueba manual conjunta. |
| MEJORA (M3) | `screens/library/components/DeleteDocumentDialog.kt:43-47`, `components/DocumentMenu.kt`, `LibraryContent.kt:127-150` | La puerta 6 pide `@PreviewLightDark` + `@FontScalePreviews`. `DeleteDocumentDialog` solo tiene `@PreviewLightDark`, y es justo donde un nombre largo con fuente grande debe usar varias líneas. `DocumentMenu` no tiene preview, y `LibraryContent` no tiene ninguna con `pendingDeletion` o `menuDocumentId`. | Añadir `@FontScalePreviews` a la preview del diálogo con un nombre largo, y una preview de `LibraryContent` con `pendingDeletion = PendingDeletionUi("a", "Carnet de conducir internacional")` y otra con `menuDocumentId = "a"`. |
| MEJORA (M4) | `LibraryViewModelTest.kt`, prueba `given the confirmation, when confirming, then that document is deleted and the confirmation closes` | La prueba emite ella misma la lista sin el documento antes del `Then`. Así, `pendingDeletion == null` puede venir del filtro del `combine` (`LibraryViewModel.kt:60`) y no de que el ViewModel cierre la confirmación tras el éxito (`LibraryViewModel.kt:111`). Si se quitara esa línea, la prueba seguiría en verde. | Separar los dos casos. Confirmar sin emitir una lista nueva y comprobar `pendingDeletion == null` e `isDeleting == false`. La desaparición de la tarjeta ya la cubre la última prueba. |
| MEJORA (M5) | `values/strings.xml:43` y `values-es/strings.xml:43` | `action_cancel` repite `document_details_cancel` (línea 15, «Cancel» / «Cancelar»). El spec pide la clave nueva, así que no es un desvío, pero hay dos textos iguales que se pueden traducir distinto con el tiempo. | En un `refactor-…` posterior, o al tocar `DocumentDetails`, usar solo `action_cancel` y borrar `document_details_cancel`. No hace falta en este PR. |
| MEJORA (M6) | `RoomDocumentRepository.kt:128-142`; `LibraryViewModel.kt:105-117` | El borrado corre en `viewModelScope`. Si se cancela entre el borrado del archivo y el de la fila (proceso o ViewModel destruidos), la fila queda sin archivo. El spec §7 acepta este caso porque reintentar lo termina. Aun así, la importación ya protege su limpieza con `NonCancellable`, y aquí sería igual de barato. | Opcional: envolver el borrado de la fila en `withContext(NonCancellable + dispatchers.io)`. Si no, dejarlo como está, ya anotado en el spec §7. |

### Notas sin hallazgo

- He revisado a mano los Composables contra Compose Material3 (BOM 2026.12.00) y no he encontrado errores de compilación:
  - `combinedClickable(role, onClickLabel, onClick, onLongClickLabel, onLongClick)` usa parámetros con nombre que existen.
  - `pointerInput(key) { detectTapGestures(onLongPress = …) }` es correcto.
  - `semantics { onLongClick(label) { …; true } }` usa la sobrecarga `(String?, (() -> Boolean)?)`.
  - `DropdownMenu(expanded, onDismissRequest)` está anclado al ⋮ dentro de un `Box`.
  - En `DropdownMenuItem(text, onClick, leadingIcon, colors = MenuDefaults.itemColors(textColor, leadingIconColor))`, los parámetros existen.
  - En `AlertDialog(onDismissRequest, title, text, dismissButton, confirmButton)`, los parámetros existen.
  - `ButtonDefaults.textButtonColors(contentColor = …)` existe.
  - `Icon(painter, contentDescription)` existe.
  - El único que llama a `DocumentCard` (`LibraryContent`) y el constructor de `LibraryViewModel` (prueba y Koin) ya usan la firma nueva.
- `@OptIn(ExperimentalFoundationApi::class)` en `DocumentCard.kt:41` probablemente sobra, porque `combinedClickable` es estable en las versiones recientes de Foundation. No hace daño. Se puede quitar si la compilación local no da aviso.
- Dentro de la tarjeta, el ⋮ sigue siendo un nodo propio para TalkBack. `IconButton` se fusiona por su cuenta, así que el `accessibilityBlock()` de la tarjeta no lo absorbe. Hay que confirmarlo con TalkBack en la prueba conjunta.
- `DocumentCard.kt:52` lee `LocalConfiguration.current.locales[0]`. No es de este PR (viene de HU-10) y es un componente, no una pantalla, así que queda fuera de la regla de Toms sobre `<Screen>State`. Si Toms quiere aplicar la regla también a los componentes, se puede pasar la fecha ya formateada en `DocumentCardUi`, o el `Locale` desde `LibraryState`.
- Mientras se borra, el diálogo ignora «Atrás» y la pulsación fuera (`OnDeleteCancel` no hace nada si `isDeleting`), y los dos botones se desactivan. Es correcto.
- Pendiente del proceso, no del código: QA (a) en `docs/pruebas/HU-15.md`, y la compilación local conjunta de `sprint/06`, que sigue sin marcar en `tasks.md` como está previsto.

- Recomendación: **pasar a QA (a)**. M1 es la más importante: conviene corregirla en este mismo ciclo con TDD (RED con una carpeta no vacía en lugar del archivo), porque es la garantía central del spec §4. M3 y M4 son baratas y se pueden hacer a la vez. M2, M5 y M6 se pueden pasar al backlog con el OK de Toms. Este informe falta copiarlo como comentario en el PR #27.

## Correcciones (desarrollador, 2026-12-09)

- M1: corregida con TDD. RED en un commit aparte (2 pruebas: `FileStorageTest` y `RoomDocumentRepositoryTest`, con una carpeta no vacía que `delete()` no puede borrar), GREEN: `FileStorage.delete` falla si el archivo sigue existiendo; un archivo que no existe sigue siendo éxito. 130/130 en la nube (ahora también corre `:core:data`).
- M2: resuelta al integrar HU-19: todas las tarjetas se pueden abrir, así que todas usan `combinedClickable` (con vibración y ondulación del sistema) y desaparece la rama de `pointerInput`.
- M3: `@FontScalePreviews` en `DeleteDocumentDialog` y preview de `DocumentMenu`.
- M4: la prueba de confirmar ya no emite la lista nueva; comprueba que el ViewModel cierra la confirmación por sí mismo.
- M5: se deja para un refactor posterior (el spec pide la clave `action_cancel`).
- M6: el `.part` y la fila se borran en `NonCancellable` una vez borrado el archivo.

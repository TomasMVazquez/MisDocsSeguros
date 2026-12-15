# Revisión: HU-17 · Renombrar y eliminar categorías propias

- Fecha: 2026-12-09
- Rama: `HU-17-renombrar-eliminar-categorias` → `sprint/07` (cabeza revisada: 1e4eff2, 11 commits sobre `origin/sprint/07`).
- Reviewer: subagente de contexto limpio. Revisión estática del diff `origin/sprint/07...HEAD`, ejecución de las pruebas JVM de la nube y contraste de las APIs de Compose con el código de androidx (`androidx-main`).
- Veredicto: **SIN BLOQUEANTES** (0 bloqueantes y 7 mejoras). Recomiendo pasar a QA.
- Pruebas (re-ejecutadas por el Reviewer): dominio 57/57, datos 49/49, presentación 110/110 (112/112 tras los arreglos), Konsist y políticas 24/24.

## Puertas del framework
1. Fidelidad al spec: OK. AC1 (renombrar con las mismas validaciones, sin contarse contra sí misma; nombre visible por el flujo de Room; documentos intactos porque solo cambia `name` e `icon_key`), AC2 (mover a «Otros» y borrar, con aviso con 0/1/N) y AC3 (sin menú, y dominio y SQL lo rechazan). Decisiones 1–7 y fuera de alcance respetados.
2. Pureza Onion: OK. `:domain` sin `android.*`/`androidx.*`/Room; `:presentation` solo inyecta UseCases; `RoomCategoryRepository` recibe `DocumentDao` (solo `:data`).
3. UseCases obligatorios: OK (`UpdateCategoryUseCase`, `DeleteCategoryUseCase` y registrados en Koin con `factoryOf`).
4. `LOCAL_ONLY` / Room: OK, sin cambios de esquema ni de versión (2), sin `3.json`. Consultas nuevas con `predefined_key IS NULL` en `updateCustom` y `deleteCustom`; columnas (`name`, `icon_key`, `category_id`, `id`, `predefined_key`) coinciden con las entidades. Room las validará en la compilación conjunta.
5. Errores: OK. `safeLocalCall`, NOT_FOUND → `SaveCategoryError.NotFound`/`DeleteCategoryError`, errores traducidos a `UiText` en `mappers/`, sin excepciones hacia `:presentation`.
6. Compose, tema y composables: OK. Ningún `@Composable` supera 3 datos ni 3 lambdas (`CategoryRow`: 4 parámetros con `modifier` y una sola `onAction`; `CategoriesList` pasó de 2 listas a `state` + `onAction`). Sin colores ni textos fijos.
7. Accesibilidad: OK con matices (M2). Paridad de strings es/en: 11/11 claves nuevas en ambos archivos, con los mismos marcadores (`%1$s`, `%1$d`).
8. Koin: OK (`RoomCategoryRepository` por `singleOf` y `DocumentDao` ya estaba disponible; `KoinGraphVerificationTest` queda para la compilación local).
9. TDD y given-when-then: OK. RED antes de GREEN en dominio, datos y presentación (`ca74dbc`→`2a8a0ee`, `fc2c72c`→`a430059`, `249a189`→`4ea80cb`). Todas las pruebas nuevas usan `` `given …, when …, then …` `` y `// Given`/`// When`/`// Then`.
10. Seguridad: OK. Sin datos sensibles en logs ni mensajes.

Referencias antiguas: `grep` de `CreateCategoryError`, `CreateCategoryDialog(Ui)`, `OnCreateConfirm`, `OnCreateDismiss` y `createDialog` en `*.kt`/`*.xml`: sin restos (solo aparecen en la spec histórica de HU-16 y en la descripción del renombrado de la de HU-17). `categoryNameKey` sigue existiendo como envoltorio de `nameKey`.

## APIs de Compose contrastadas con androidx-main
Verificadas: `Modifier.combinedClickable(enabled, onClickLabel, role, onLongClickLabel, onLongClick, …, onClick)` (existe `onLongClickLabel`; la sobrecarga pública no lleva `@ExperimentalFoundationApi`), `DropdownMenu(expanded, onDismissRequest, …, content: ColumnScope)`, `DropdownMenuItem(text, onClick, modifier, leadingIcon, trailingIcon, enabled, colors, …)`, `MenuDefaults.itemColors(textColor, leadingIconColor, …)`, `AlertDialog(onDismissRequest, confirmButton, modifier, dismissButton, icon, title, text, …)`, `ButtonDefaults.textButtonColors(containerColor, contentColor, …)` y `Modifier.weight(weight, fill)` en `RowScope` (se usa dentro de `Row`).
No verificado: el comportamiento en ejecución (anclaje del `DropdownMenu` al `Box` tras pulsación larga en la fila, y cómo TalkBack combina la fila clicable con el `IconButton` hijo). Son comprobaciones de la prueba manual TC-8/TC-10.

## Hallazgos (todas MEJORA)
| # | Hallazgo | Archivo:línea |
| --- | --- | --- |
| M1 | Al confirmar el borrado, el aviso cambia a «No tiene documentos.» a mitad de la operación: el `moveToCategory` actualiza el flujo de documentos antes de que se borre la categoría, y el recuento es en vivo. Es solo visual y breve (además, tras un fallo y reintento el 0 es verdad). Opción: congelar `documentCount` en `DeletionRequest` cuando `isDeleting` es true. | `CategoriesViewModel.kt:70` |
| M2 | Accesibilidad: la fila entera es clicable (`combinedClickable` + `accessibilityBlock`) y además contiene un `IconButton` que hace lo mismo. En TalkBack puede quedar el menú anunciado dos veces («Más opciones» de la fila y «Más opciones de Hogar» del botón). Confirmar en TC-10; si molesta, dejar el toque corto solo en el ⋮ y la pulsación larga en la fila. | `CategoryRow.kt:43-49, 69` |
| M3 | `@OptIn(ExperimentalFoundationApi::class)` innecesario: la sobrecarga de `combinedClickable` usada ya no es experimental en androidx-main (igual que en `DocumentCard.kt:38`, que arrastra lo mismo). | `CategoryRow.kt:32` |
| M4 | Estado obsoleto retenido: `OnCategoryMenuClick` acepta cualquier id (incluso una predefinida o inexistente) y `dialog`/`menuCategoryId`/`deletion` conservan el valor aunque `uiState` los oculte con `takeIf`. No es visible ni hay ruta que lo dispare desde la UI (las predefinidas no tienen menú), pero «se cierran» del spec se cumple solo en el estado derivado. Valorar validar con `customCategory(id)` en `OnCategoryMenuClick`, como ya hacen `startRename`/`startDeletion`. | `CategoriesViewModel.kt:63-64, 91` |
| M5 | `observeCategories().first()` fuera de `safeLocalCall` en los dos UseCases nuevos (el mismo caso aceptado como M4 en HU-16: lectura local, riesgo muy bajo). | `UpdateCategoryUseCase.kt:23`, `DeleteCategoryUseCase.kt:13` |
| M6 | Hueco de pruebas menor: no hay prueba de `OnDeleteDismiss` mientras se borra (se ignora) ni de `OnCategoryMenuClick` con un id predefinido. Nombre de prueba sin coma tras «gone»: ``given the category is gone when confirming a rename, then …``. | `CategoriesViewModelTest.kt:511` |
| M7 | Comentarios: los KDoc nuevos (`CategoryDialogUi.editingId`, `SaveCategoryError.NotFound`, `DeleteCategoryError.NotCustom`, `reservedNames`, los del repositorio) explican decisiones o semántica no evidente: sin hallazgos. Solo el KDoc de `DeleteCategoryError.NotCustom` repite en parte el nombre y podría quitarse. | `DeleteCategoryError.kt:7` |

## Revisión de la lógica pedida
- Orden mover→borrar: correcto y reintentable. `deleteCategory` comprueba que es propia (`findById`) y que existe «Otros» antes de mover; si no, `NOT_FOUND` sin tocar nada. Un fallo del `DELETE` tras mover deja los documentos en «Otros» y la categoría intacta; la FK `RESTRICT` es la red de seguridad. Todo dentro de un solo `safeLocalCall` en `dispatchers.io`.
- Predefinida o inexistente: `UpdateCategoryUseCase` → `NotFound`; `DeleteCategoryUseCase` → `NotCustom` sin llamar al repositorio; y el SQL con `predefined_key IS NULL` lo rechaza igualmente (0 filas).
- ViewModel: doble confirmación ignorada (`isSaving`/`isDeleting`, comprobación y asignación en el hilo principal); cerrar con «Atrás» o tocar fuera se ignora mientras guarda o borra; la categoría desaparecida cierra menú, diálogo y aviso en el estado; el error de borrado conserva el aviso para reintentar; el recuento sigue a los documentos. Salvedades: M1 y M4.
- LibraryViewModel: la regla de HU-12 (filtro a «Todos») queda fijada con una prueba nueva.

## Estado de las mejoras (desarrollador)
- M1: corregida con TDD (RED `test(HU-17): RED el aviso de eliminar conserva el recuento` → GREEN): el recuento se congela al confirmar.
- M2: abierta, a confirmar en TC-8/TC-10.
- M3: quitado en `CategoryRow.kt`; el de `DocumentCard.kt` queda fuera del alcance de la historia.
- M4: `OnCategoryMenuClick` valida el id con `customCategory(id)`; nueva prueba.
- M5: aceptada (igual que HU-16).
- M6: coma añadida y prueba del menú de una predefinida; la de `OnDeleteDismiss` mientras borra queda cubierta por la guarda `isDeleting` (sin prueba propia).
- M7: KDoc de `NotCustom` quitado.

## Pendiente fuera de esta revisión
- Casos manuales TC-1 a TC-8 y TC-10 de `docs/pruebas/HU-17.md` y la validación de las consultas de Room en la compilación conjunta de `sprint/07`.
- Tarea 6 del `tasks.md` (esta revisión) y tarea 7 (PR) siguen abiertas.

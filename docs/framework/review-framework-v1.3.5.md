# Revisión (Reviewer) · `chore-revisar-framework-2` → `sprint/07`

- Fecha: 2026-12-09
- Rama: `chore-revisar-framework-2` (diff revisado: `d8f6ab3..f0d9afd`, commits ee72bb5 y f0d9afd).
- Reviewer: subagente de contexto limpio. Es una revisión estática, porque aquí no hay SDK de Android. Sí he ejecutado `ArchitectureBoundaryTest` con `kotlinc` + Konsist 0.18.1 + JUnit (`/tmp/kt/runkonsist.sh`):
  - Sobre f0d9afd: **5/5 en verde**.
  - Sobre el código de d8f6ab3 con la prueba nueva (copia en `/tmp`, el repositorio no se ha tocado): **1 fallo**. La regla nueva señala exactamente `DocumentList`, `AddDocumentSheet`, `DocumentCard`, `PdfPages` y `PdfPage`. Así se confirma el RED que describe `revision-v1.3.5.md`.
- Alcance aprobado por Toms (2026-12-09, «Aprobar todo y migrar ahora»): los 4 puntos de `docs/framework/revision-v1.3.5.md`.
- Veredicto: **SIN BLOQUEANTES** (0 bloqueantes, 5 mejoras y 5 notas).

## Puertas del framework (`.agents/skills/multi-agent-workflow/SKILL.md` §4)

1. Fidelidad a lo aprobado: OK. Se adoptaron los 4 puntos sin tocar Gradle, el manifiesto, Room ni CI. Hay dos mejoras de documentación (M3, M4).
2. Pureza Onion: OK. No hay imports nuevos de `:data` ni de framework en `:domain`.
3. UseCases obligatorios: no aplica, porque no cambia ningún ViewModel.
4. Arquetipo `LOCAL_ONLY`: no aplica.
5. Manejo de errores: OK. El fallo al pintar una página sigue llegando como `DocumentViewerUiAction.OnContentLoadFailed`.
6. Compose, tema y accesibilidad: OK. Comportamiento de los 5 componentes migrados:
   - **`AddDocumentSheet`**: galería → `OnImportFromGalleryClick`, archivos → `OnImportFromFilesClick` y cerrar → `OnAddSheetDismiss`. Son las mismas acciones que enviaba `LibraryContent` (`AddDocumentSheet.kt:21,32,37`).
   - **`DocumentCard`**:
     - El toque envía `OnDocumentClick(document.id)` (`DocumentCard.kt:59`).
     - El ⋮ y la pulsación larga comparten `onMoreClick` → `OnDocumentMenuClick(document.id)` (`:51,61,96`).
     - Cerrar el menú envía `OnDocumentMenuDismiss` y eliminar envía `OnDeleteDocumentClick(document.id)` (`:105-106`).
     - El id sale de la propia tarjeta. Antes lo ponía `DocumentList` con el mismo `document.id`, así que no se pierde ni se cruza ningún id.
   - **`DocumentList`**: pasa `onAction` tal cual, e `isMenuOpen` se sigue calculando con `menuDocumentId == document.id` (`DocumentList.kt:35-39`).
   - **`PdfPages`**:
     - `rememberUpdatedState(onAction)` sustituye a los dos `rememberUpdatedState` anteriores.
     - El gesto de zoom, el toque y el `onDispose` usan `currentOnAction`, así que no hay lambdas caducadas en efectos ni en gestos (`PdfPages.kt:42,44,59,61`).
     - Las lambdas de `PdfPage` capturan `onAction` directamente, igual que antes con `onTap`/`onRenderFailed`. No es un problema, porque `PdfPage` las envuelve en su propio `rememberUpdatedState` (`PdfPage.kt:41-42`).
   - **`PdfPage`**:
     - `renderer.pageSizes[index]` es seguro. `index` viene de `items(renderer.pageSizes.size)` sobre el mismo `renderer`, y `pageSizes` es un `val List<PageSize>` (`PdfPageRenderer.kt:23`).
     - Es equivalente al `itemsIndexed(renderer.pageSizes)` anterior. La descripción de TalkBack sigue usando el total de páginas (`PdfPage.kt:50-51`).
   - **`DocumentViewerContent`**: `onTap` y `onLoadFailed` se siguen usando en `ZoomableImage` (`:38`), así que no quedan variables sin uso.
7. Grafo de Koin: no aplica.
8. TDD, GIVEN-WHEN-THEN y cobertura:
   - La prueba nueva sigue el formato `given …, when …, then …`.
   - Usa `// Given` + `// When / Then`, igual que el resto del archivo y que la plantilla Konsist del skill `android-testing` (N3).
   - RED y GREEN están comprobados (ver arriba), pero no se ven en el historial (M2).
9. Seguridad: no aplica.

### APIs comprobadas contra el código fuente

- **Compose**: `LazyListScope.items(count: Int, …)` es miembro de `LazyListScope` (`androidx-main`, `compose/foundation/foundation/src/commonMain/kotlin/androidx/compose/foundation/lazy/LazyDsl.kt`). No necesita import y por eso se quita bien el de `itemsIndexed` en `PdfPages.kt`. No hay más APIs de Compose nuevas.
- **Konsist 0.18.1** (tag `v0.18.1` de `LemonAppDev/konsist`):
  - `KoScope.functions(includeNested = true, includeLocal = true)` existe.
  - `List<KoAnnotationProvider>.withAnnotationNamed(String, vararg String)` existe en `ext.list` y compara el nombre corto o el FQN, así que `"Composable"` encaja.
  - `List<KoNameProvider>.withoutNameStartingWith` existe en `ext.list`.
  - `KoFunctionDeclaration.resideInPackage(String)` existe.
  - `KoParameterDeclaration.parameters`, `.name`, `.text` y `.type` existen.
  - `KoTypeDeclaration.isFunctionType` existe. Mira si el nombre del tipo contiene `->`, así que cuenta también las lambdas anulables y los typealias de función.
- **Imports de los 7 `.kt` cambiados**: los he leído uno a uno contra su uso. No falta ninguno y no sobra ninguno. `PageSize` se quita bien de `PdfPage.kt`, porque el tipo se infiere. `LibraryUiAction` y `DocumentViewerUiAction` se añaden donde hacen falta. `items` sigue importado en `DocumentList.kt`, donde se usa la sobrecarga de lista.
- **Resto de `@Composable`**: he hecho un recuento manual de todos los de `:feature:library:presentation` y `:core:ui`. Ninguno supera los límites tras la migración.
- **Comentarios**: en el diff no hay comentarios nuevos en el código. Los de `PdfPages.kt` y `AddDocumentSheet.kt` ya existían y explican un porqué. No hay hallazgos de la regla del sprint 6.

## Hallazgos

| Tipo | Archivo:línea | Problema | Propuesta |
| --- | --- | --- | --- |
| MEJORA (M1) | `app/src/test/…/architecture/ArchitectureBoundaryTest.kt:65,72,83` | Las exclusiones de la prueba son más amplias que la excepción aprobada. `withoutNameStartingWith("remember")` deja fuera cualquier `@Composable` cuyo nombre empiece por `remember`, no solo las fábricas `remember<Pantalla>State`. `INJECTED_PARAMETERS` descuenta `screenState` y `viewModel` en cualquier Composable, no solo en `<Pantalla>Screen`. Hoy no esconde ninguna infracción, pero la herramienta que «ya lo comprueba» (reviewer.md) aceptaría casos que la regla no permite. | Usar `.withoutNameMatching(Regex("remember\\w+State"))` (existe en Konsist 0.18.1). Descontar `screenState`/`viewModel` solo cuando `composable.name.endsWith("Screen")`. |
| MEJORA (M2) | `ArchitectureBoundaryTest.kt:76,82` | `MAX_EVENT_LAMBDAS = 3` se compara con `<`, así que el máximo real es 2. El nombre de la constante dice lo contrario que el código. El título de la prueba («more than 3 data parameters or 3 event lambdas») también se puede leer como «más de 3 lambdas». | Renombrar a `EVENT_LAMBDAS_LIMIT` (o poner `MAX_EVENT_LAMBDAS = 2` y comparar con `<=`). En el título: `…then none has more than 3 data parameters or 3 or more event lambdas`. |
| MEJORA (M3) | Historial de la rama (f0d9afd) | La prueba Konsist se confirmó en el mismo commit que la migración. AGENTS.md regla 2 («Tests are committed before the production code that makes them pass, so the order is visible in the history») pide que el orden RED → GREEN se vea en los commits. He comprobado el RED a mano, pero el historial no lo muestra. | En próximas adopciones, primero un commit con la prueba (RED) y después otro con la migración. Para esta rama basta con anotarlo en `revision-v1.3.5.md`, sin reescribir el historial. |
| MEJORA (M4) | `docs/templates/module-rules/presentation.AGENTS.md` (§2, tras la regla 4) y `core/ui/AGENTS.md:45` | `revision-v1.3.5.md:15,35` dice que se adopta la plantilla `presentation.AGENTS.md` v1.3.5. Sin embargo, la regla 5 solo se añadió a `feature/library/presentation/AGENTS.md`. La copia de la plantilla en `docs/templates/` y `core/ui/AGENTS.md` (que es la misma plantilla y se declara para `:core:ui`) siguen en v1.3.4. Es el mismo caso que la M1 de la revisión de v1.3.4. | Copiar la regla 5 de la plantilla v1.3.5 sin cambios en `docs/templates/module-rules/presentation.AGENTS.md` y en `core/ui/AGENTS.md`. La excepción del proyecto puede quedarse solo en la de la feature. |
| MEJORA (M5) | `docs/prompts/reviewer.md:11`; `feature/library/presentation/AGENTS.md:49`; `docs/context/PROJECT_STATE.md:27` | Hay tres desajustes de documentación. (a) `reviewer.md` solo cita la excepción de las fábricas `remember<Pantalla>State`, no la de `screenState`/`viewModel`, que sí está en AGENTS.md 1d y en la regla 5. (b) La regla 5 pide un `sealed class` propio (`On<Componente>Action`), pero la migración reutiliza el `<Pantalla>UiAction` de la pantalla. La decisión solo está explicada en `revision-v1.3.5.md:46`, y un Reviewer futuro que lea solo AGENTS.md podría marcarlo. (c) En «Estado del proceso», `PROJECT_STATE.md` sigue con «Pendiente: tareas del sprint 7», mientras `sprint-07.md:13` ya pone la tarea en «En revisión». | (a) Añadir a `reviewer.md` «ni `screenState`/`viewModel` de `<Pantalla>Screen`». (b) Añadir a la excepción de la regla 5: «los componentes internos de una pantalla pueden recibir `onAction: (<Pantalla>UiAction) -> Unit` cuando sus eventos son acciones de esa pantalla». (c) Anotar en «Estado del proceso» la tarea del framework v1.3.5 en revisión. |
| NOTA (N1) | `PdfPages.kt:44` | La línea del `DisposableEffect` mide unos 140 caracteres. No hay `.editorconfig` ni detekt que lo limite y hay líneas parecidas en el módulo, así que no es un hallazgo. | Opcional: partirla si `lintDebug` o el IDE avisan. |
| NOTA (N2) | `DocumentCard.kt:51,59,105-106` | Las lambdas que envían acciones se crean en cada recomposición. Con Kotlin 2.5 (strong skipping activo por defecto) el compilador las memoriza, así que no afecta al rendimiento. | Nada. |
| NOTA (N3) | `ArchitectureBoundaryTest.kt:69` | Usa `// When / Then` juntos. Coincide con las otras 4 pruebas del archivo y con la plantilla Konsist de `android-testing/SKILL.md:324`, así que no lo cuento como mejora. Ojo: la revisión de HU-10 (M6) sí lo marcó en pruebas de comportamiento. | Ninguna para las pruebas Konsist. |
| NOTA (N4) | `.agents/skills/android-compose-ui`, `android-presentation-mvi`, `multi-agent-workflow` | No he podido comprobar la copia «sin cambios» desde 2ef384f, porque el framework está en el equipo de Toms. El contenido coincide con lo que describe `revision-v1.3.5.md`. | Toms puede confirmarlo con un `diff` local si quiere. |
| NOTA (N5) | Build local | El cambio no toca Gradle, el manifiesto ni Room, así que según la regla 1b no necesita build local antes de fusionar. Los Composables solo se han revisado de forma estática. | Entra en la prueba conjunta de `sprint/07` con `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`. Recomiendo probar a mano: abrir y cerrar el sheet de añadir, el ⋮ y la pulsación larga, eliminar desde el menú, y en el visor PDF el toque, el zoom y la rotación con zoom. |

## Veredicto

**Sin bloqueantes.** La migración conserva el comportamiento: cada callback antiguo envía la misma acción con el mismo id. No hay lambdas caducadas, las APIs existen y los imports están bien. La regla Konsist es correcta y pasa de RED a GREEN. Las mejoras M1–M5 son de precisión de la prueba y de coherencia documental. Recomiendo aplicarlas en esta misma rama antes de abrir el PR a `sprint/07`.

# Revisión: HU-22 · Reordenar las categorías

- Fecha: 2026-12-10
- Rama: `HU-22-reordenar-categorias` → `sprint/08` (11 commits sobre `origin/sprint/08`, cabeza 2556e93; 34 archivos).
- Reviewer: subagente de contexto limpio. Revisión estática del diff `origin/sprint/08...HEAD`, ejecución de las pruebas JVM de la nube y contraste de las APIs de Compose con androidx-main.
- Veredicto: **1 BLOQUEANTE** y 7 mejoras. Devolver la tarjeta a «En curso» hasta resolver B1 (o decidir con Toms que se acepta y se prueba en la prueba conjunta).
- Pruebas (cada suite ejecutada una vez con `/tmp/jvm/{dom,data,pres,kon}.sh 30`): dominio 86/86, datos 64/64, presentación 203/203, Konsist 15/15.

## Puertas del framework
1. Fidelidad al spec: OK en lógica. AC1 (arrastre → `OnCategoryMoved` → guardado al soltar), AC2 (sin cambios en biblioteca; `observeAll` ya ordena por `position`), AC3 (el orden sale de Room, prueba en datos), AC4 (acciones «Subir»/«Bajar» con `customActions`, no en los extremos, `stateDescription` «Posición X de N»). Decisiones 1–6 y las 7 propuestas implementadas. Fuera de alcance respetado (sin librería de arrastre, sin deshacer, sin pruebas Compose). Ver B1 para la propuesta 7 (lista larga).
2. Sin migración ni build: OK. `git diff --name-only` no toca Gradle, manifiesto, `LibraryDatabase`, `Migrations` ni `schemas/`. Solo `CategoryDao` gana `findAll` y `@Update updateAll`.
3. Pureza Onion: OK. `MoveCategoryUseCase` y `ReorderCategoryError` en Kotlin puro; el ViewModel solo inyecta el UseCase; `AppSizes` en `core:ui`.
4. Errores: OK. `reorderCategories` entero dentro de `safeLocalCall` en `dispatchers.io`; `NOT_FOUND` (conjunto distinto o repetidos) sin escribir; `updateAll` en una sola transacción de Room.
5. Compose (puerta 6): OK en el límite. `CategoriesList` 3 datos + `onAction`; `CategoryRow` 3 datos (`category`, `isMenuOpen`, `dragHandleModifier`) + `onAction`; `CategoriesContent` 3 datos (`state`, `snackbarHostState`, `dragState`) + `onAction`; `CategoryDragHandle` 0. Konsist en verde. Sin colores, textos ni dp fijos (`dragElevation`, `dragEdgeScrollZone`, `dragEdgeScrollStep` en `AppSizes`).
6. Strings: OK. `values` y `values-es` con las mismas 4 claves y marcadores `%1$d`/`%2$d` en `category_position`.
7. TDD y given-when-then: OK. RED antes de GREEN en los tres bloques (`fb9a4d9`→`a4fdbed`, `8a28d5a`→`bfa6598`, `6718876`→`9a4ac52`, `21d96b8`→`5e7d7ae`). Las 49 pruebas nuevas llevan `given …, when …, then …` y `// Given`/`// When`/`// Then`; sin comentarios sueltos en las pruebas.
8. Seguridad: OK. Sin logs ni datos sensibles.
9. Koin: OK por inspección (`factoryOf(::MoveCategoryUseCase)`); `KoinGraphVerificationTest` queda para la compilación local.

## APIs de Compose contrastadas con androidx-main
Verificadas contra el código fuente (`/tmp/ax`): `PointerInputScope.detectDragGestures(onDragStart: (Offset)->Unit, onDragEnd, onDragCancel, onDrag: (PointerInputChange, Offset)->Unit)` (paquete `foundation.gestures`, nombres usados correctos); `LazyListScope.itemsIndexed(items, key: ((Int, T)->Any)?, itemContent)` (`androidx.compose.foundation.lazy`); `LazyListState.layoutInfo` con `visibleItemsInfo`, `viewportStartOffset`, `viewportEndOffset`; `LazyListItemInfo.index/key/offset/size`; `ScrollableState.dispatchRawDelta(Float): Float`; `Modifier.zIndex(Float)` en `androidx.compose.ui` (import correcto); `graphicsLayer { translationY; shadowElevation }` (`GraphicsLayerScope`); `SemanticsPropertyReceiver.customActions: List<CustomAccessibilityAction>` y `stateDescription: String` (paquete `semantics`); `HapticFeedbackType.LongPress` y `HapticFeedback.performHapticFeedback` (`ui.hapticfeedback`); `animateFloatAsState(targetValue)` (`animation.core`); `withFrameNanos` (`runtime`); `rememberLazyListState`, `LocalHapticFeedback` (`ui.platform`). Imports de los siete archivos sin faltantes ni sobrantes; las funciones `internal` de `CategoryDragState` solo se usan dentro del módulo; la clase pública solo expone tipos públicos (`CategoryMove` es `internal` y solo la devuelven funciones `internal`). Ninguna API requiere `@OptIn`.
No verificado (solo en ejecución): sensación del arrastre, vibración, desplazamiento en los bordes, lectura de TalkBack.

## Hallazgos
| # | Tipo | Hallazgo | Archivo:línea |
| --- | --- | --- | --- |
| B1 | BLOQUEANTE | Lista larga (propuesta 7): el `pointerInput` vive en la fila arrastrada. Al desplazar por el borde, `dragOffset` compensa el scroll, pero la posición de diseño de la fila sale del viewport y `LazyColumn` la descompone. El gesto se cancela por `CancellationException` (no llama a `onDragCancel`) y `CategoryDragState` se queda con `draggedId != null`: `scrollNearEdge` devuelve 0, el bucle de `withFrameNanos` no termina y nunca se llama a `drop()`, así que la lista queda atascada en modo arrastre. Mover el detector a un nivel que no se descomponga (p. ej. `pointerInput` sobre la lista que consulte el item bajo el puntero) o mantener la fila fijada, y hacer `cancel()` al desaparecer la fila (`DisposableEffect`). Comprobar en el dispositivo con 12+ categorías. | `CategoriesList.kt:224-235`, `CategoryDragState.kt:53-65` |
| M1 | MEJORA | Parpadeo al éxito: `shownOrder` se limpia al volver el guardado, pero el `Flow` de Room puede emitir el orden nuevo un instante después; en ese hueco `categories` aún tiene el orden viejo y la lista salta atrás. Limpiar `shownOrder` cuando el orden guardado coincida con el mostrado. | `CategoriesViewModel.kt:218-219` |
| M2 | MEJORA | Fallo del primer movimiento con otro en cola: se borra `shownOrder` y el segundo, calculado sobre el orden optimista, se aplica a otro orden (índice relativo a una lista que ya no existe). Al fallar, descartar también los pendientes o recalcular. Sin prueba. | `CategoriesViewModel.kt:216-221` |
| M3 | MEJORA | Un fotograma incorrecto al soltar: `settle()` se llama desde `LaunchedEffect(order)` (tras la composición), así que la fila ya está en su índice nuevo y aún lleva `translationY = dragOffset`; se ve desplazada el doble un fotograma. Llamar a `settle()` en la misma composición (p. ej. `SideEffect`) o poner `dragOffset` a 0 en `drop()` con el índice nuevo. | `CategoriesList.kt:196-203`, `CategoryDragState.kt:68-76` |
| M4 | MEJORA | `pointerInput(category.id, onAction)`: si cambia la identidad de `onAction` durante el arrastre, el bloque se reinicia sin llamar a `onDragCancel` y deja el estado atascado (misma causa que B1). Usar solo `category.id` y `rememberUpdatedState(onAction)`. | `CategoriesList.kt:225` |
| M5 | MEJORA | Dos creadores de `CategoryDragState`: `rememberCategoriesState` y el valor por defecto `rememberCategoryDragState()` de `CategoriesContent` (solo lo usan las previews). Duplicación; quitar el valor por defecto o hacer que `CategoriesState` use `rememberCategoryDragState`. | `CategoriesContent.kt:482`, `CategoriesState.kt:427`, `CategoryDragState.kt:105-109` |
| M6 | MEJORA | Estilo: en `CategoriesContent.kt` el import `PendingCategoryDeletionUi` va antes de `CategoryDialogUi` (fuera de orden alfabético). | `CategoriesContent.kt:472-473` |
| M7 | MEJORA | Documentación: `PROJECT_STATE.md` y la spec dicen «Konsist 15» (coincide con la ejecución actual de `kon.sh`, pero HU-21 documentó 24); alinear la cifra. El estado de la spec es `IMPLEMENTED` con las tareas 6 y 7 abiertas. Además, `onDragEnd` en una sola línea de más de 130 caracteres y `CategoryRow` con dos lambdas de TalkBack en una línea (`CategoryRow.kt:354,357`): extraer a funciones pequeñas por legibilidad. | `PROJECT_STATE.md:28`, `CategoriesList.kt:232`, `CategoryRow.kt:354-357` |

Comentarios nuevos: el KDoc de `CategoryDragState.drop()` explica un porqué (evitar el salto atrás) y es correcto; sin hallazgos de comentarios que repitan el código.

## Revisión de la lógica pedida
- `CategoriesViewModel.move`: orden optimista correcto, `id` ausente ignorado, misma posición sin efecto, `Mutex` justo (FIFO) para un solo guardado a la vez, fallo revierte y emite `category_reorder_error`. Reservas: M1 y M2.
- `CategoryDragState`: `start` ignora un segundo arrastre; `dragBy`/`scrollNearEdge` se ignoran en `isSettling`; `cancel` limpia todo; tiempo máximo de asentamiento de 1 s. Cancelación de puntero cubierta, pero no la descomposición de la fila (B1) ni el cambio de `onAction` (M4).
- `DragReorderMath` es puro y está probado (`DragReorderMathTest`).

## Pendiente fuera de esta revisión
- Casos manuales de `docs/pruebas/HU-22.md` (arrastre arriba/abajo/al borde con 12+ categorías y letra grande, TalkBack, modo oscuro, inglés) y compilación de Room/Compose en la prueba conjunta de `sprint/08`.
- Tareas 6 (QA) y 7 (PR) de `tasks.md`.

## Resolución (Desarrollador)
- **B1 corregido**: el `pointerInput` del asa limpia el arrastre con `try/finally` (`CategoryDragState.cancel(id)`, que no toca una fila ya soltada y esperando el orden nuevo), de modo que si `LazyColumn` descompone la fila arrastrada el arrastre no queda atascado. Con listas muy largas el gesto se cancela al salir la fila de la pantalla; hay que confirmarlo en el móvil (caso TC-8 de QA).
- **M4 corregido**: `onAction` se lee con `rememberUpdatedState`, así que ya no reinicia el gesto.
- M1, M2, M3, M5 y M6 aceptadas sin cambio (parpadeo posible de un fotograma, caso raro de dos fallos seguidos, imports ya desordenados antes de la historia); se confirman en la prueba conjunta.
- M7: la cifra de Konsist es 15 (la ejecutan `kon.sh`: arquitectura, accesibilidad, textos, traducciones y tema).

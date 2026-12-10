# Feature Spec: HU-22 · Reordenar las categorías

- **Status**: `IMPLEMENTED` (aprobada por Toms el 2026-12-10, por voz: «Apruebo las PEC», con las 7 propuestas de la spec)
- **Slug**: `HU-22-reordenar-categorias`
- **Historia**: HU-22 (épica EP-7, iniciativa INI-3) — `docs/historias/INI-3.md`
- **Feature Footprint**: `FULL_STACK` · **Data Archetype**: `LOCAL_ONLY` (ADR-0002)
- **Target Modules**: `:feature:library:domain`, `:feature:library:data`, `:feature:library:presentation`
- **Rama**: `HU-22-reordenar-categorias` (sale de `sprint/08` en 87a5dfe, con HU-21 fusionada; PR hacia `sprint/08`)
- **Diseño**: `docs/design/mockups/HU-22.html` (aprobado el 2026-12-10)
- **Skills**: `spec-driven-development`, `android-presentation-mvi`, `android-compose-ui`, `compose-accessibility`, `android-error-handling`, `android-room`, `android-testing`
- **Last Updated**: `2026-12-10`

---

## 1. Problema y objetivos

Las categorías salen en el orden en que se crearon. El usuario quiere tener primero las que más usa. En la lista única de «Categorías» (HU-21) cada fila tiene un asa «≡» para arrastrarla; el orden se guarda al soltar y lo siguen los chips de la biblioteca y las opciones de «Datos del documento».

### Criterios de aceptación (de HU-22) *(cada uno siembra pruebas RED)*
- [ ] AC1: Arrastrar una categoría por su asa la deja en la nueva posición y el orden se guarda al soltar.
- [ ] AC2: La biblioteca (chips, «Todos» el primero) y «Datos del documento» siguen ese orden.
- [ ] AC3: Al cerrar y abrir la app se mantiene el orden.
- [ ] AC4: Con TalkBack, cada categoría ofrece las acciones «Subir» y «Bajar».

### Decisiones de Toms ya tomadas (2026-12-10)
Asa «≡» para arrastrar, guardado al soltar y acciones «Subir»/«Bajar» para TalkBack (pregunta 4 de la planning). La lista es la única de HU-21; no hay secciones.

### Preguntas para Toms (comportamiento visible que la spec NO da por supuesto)
Cada una lleva mi propuesta; la spec se escribe con ella y la cambio si dices otra cosa.

1. **¿Subir/Bajar solo para TalkBack?** Propuesta: sí, como aprobaste. El menú ⋮ no cambia. Alternativa: añadirlas también al menú ⋮ para quien no pueda arrastrar (más 1 línea de código, sin coste de diseño).
2. **Extremos.** Propuesta: la primera fila no ofrece «Subir» y la última no ofrece «Bajar» (en lugar de ofrecerlas y no hacer nada).
3. **Aviso de TalkBack tras mover.** Propuesta: al usar «Subir»/«Bajar», TalkBack lee la nueva posición: «Hogar, posición 2 de 6». Implementado como descripción de estado de la fila («Posición 2 de 6»): TalkBack la lee con la fila y la vuelve a anunciar cuando cambia, sin API de anuncios obsoletas.
4. **Si no se puede guardar el orden.** Propuesta: la lista vuelve al orden anterior y sale el aviso «No se pudo guardar el nuevo orden».
5. **Una sola categoría.** Propuesta: no se muestra el asa (no hay nada que ordenar).
6. **Cómo empieza el arrastre.** Propuesta: al tocar el asa y mover el dedo (sin mantener pulsado); el resto de la fila sigue como hoy (toque o pulsación larga abre el menú ⋮). La fila arrastrada se eleva y el móvil vibra un instante al cogerla.
7. **Lista larga.** Propuesta: si arrastras cerca del borde superior o inferior de la pantalla, la lista se desplaza sola, para llegar a categorías que no caben (letra grande, muchas categorías propias).

### Decisiones de la spec (ambigüedades resueltas; **avisa si alguna no te encaja**)
1. **Sin migración de Room.** `categories.position` ya existe y `observeAll()` ya ordena por ella, así que los chips y «Datos del documento» siguen el orden sin tocar su código (AC2). La base se queda en la versión 2, sin `3.json`.
2. **Posiciones consecutivas.** Al soltar se reescriben las posiciones como 0…n-1 en una sola operación de Room (`@Update` con lista, que Room ejecuta en una transacción), así un fallo nunca deja el orden a medias. Las posiciones de hoy pueden tener huecos (por categorías eliminadas): da igual, se compactan.
3. **Una sola ruta de movimiento.** Arrastrar y «Subir»/«Bajar» envían la misma acción `OnCategoryMoved(id, toIndex)`; el dominio calcula el orden nuevo. Un `toIndex` fuera de rango se ajusta al extremo; mover a la misma posición no escribe nada.
4. **Orden optimista.** Mientras se guarda, la lista muestra el orden nuevo (no vuelve un instante al anterior); si falla, vuelve al anterior (pregunta 4).
5. **«Otros» no es especial.** Puede ir en cualquier posición; la que se recrea (HU-21) sigue yendo al final.
6. **Categoría creada después** va al final, como hoy.

### Fuera de alcance (YAGNI)
- Ordenar con botones visibles en cada fila; ordenar alfabéticamente o por uso; deshacer; ordenar los documentos.
- Librería de arrastre de terceros: sería una dependencia nueva (YELLOW); el arrastre se escribe con `foundation`.
- Pruebas de interfaz Compose (sin dependencias nuevas): el arrastre y TalkBack se prueban a mano en la prueba conjunta de `sprint/08`.

---

## 2. Aprobaciones YELLOW necesarias

- [x] **Room: ninguna.** Solo una consulta y un `@Update` nuevos en `CategoryDao`, sin columnas, tablas ni versión nueva; Room los valida en la compilación conjunta de `sprint/08`.
- [x] Dependencias, módulos, `build-logic`, manifiesto: **ninguno**.

---

## 3. `:domain` (Kotlin puro)

```kotlin
interface CategoryRepository {
    // existentes sin cambios, y:
    /** Stores [orderedIds] as the new order of every category; NOT_FOUND if it does not list exactly the stored ones. */
    suspend fun reorderCategories(orderedIds: List<CategoryId>): EmptyResult<DataError.Local>
}

sealed interface ReorderCategoryError { data object NotFound; data class Storage(val error: DataError.Local) }
```

| UseCase | Input | Output | Responsabilidad |
| :--- | :--- | :--- | :--- |
| `MoveCategoryUseCase(categoryRepository)` | `id: CategoryId`, `toIndex: Int` | `EmptyResult<ReorderCategoryError>` | Lee el orden actual, `NotFound` si `id` no existe, ajusta `toIndex` a `0..lastIndex`, no escribe si no cambia nada, si no entrega al repositorio el orden nuevo completo; el fallo de almacenamiento pasa a `Storage` |

`NOT_FOUND` del repositorio cubre la carrera «se eliminó o se creó otra categoría mientras se arrastraba»: la lista se recarga con el orden real y se avisa.

---

## 4. `:data`

- `CategoryDao`: `@Query("SELECT * FROM categories ORDER BY position ASC") suspend fun findAll()` y `@Update suspend fun updateAll(categories: List<CategoryEntity>)`.
- `RoomCategoryRepository.reorderCategories`: lee `findAll()`; si los ids pedidos no son exactamente los guardados (mismo conjunto, sin repetidos) → `NOT_FOUND` sin escribir; si sí, `updateAll` con `position = índice` y el resto de columnas tal cual; errores por `safeLocalCall` como el resto.
- Koin: `MoveCategoryUseCase` se registra como los demás; `KoinGraphVerificationTest` lo cubre.

---

## 5. `:presentation` (`screens/categories/`)

```kotlin
sealed interface CategoriesUiAction { /* + */ data class OnCategoryMoved(val id: Long, val toIndex: Int) : CategoriesUiAction }
```

- `CategoriesViewModel(…, moveCategory: MoveCategoryUseCase)`: `OnCategoryMoved` fija un orden optimista (lista de ids) que se muestra en `uiState.categories` hasta que llegue el resultado; éxito → lo suelta y manda la lista real del repositorio; fallo (`Storage`/`NotFound`) → lo suelta y emite `ShowError("No se pudo guardar el nuevo orden")`. Un movimiento mientras otro se guarda se encola tras el resultado del anterior (un solo guardado a la vez). Un `id` que ya no está en la lista se ignora sin error: la fila ya no existe. El resto de estados (menú, diálogo, borrado) no cambian.
- `CategoryRowUi` gana `moveUpAvailable`/`moveDownAvailable` (no hay «Subir» en la primera ni «Bajar» en la última, pregunta 2) y `position`/`count` (para «Posición 2 de 6»); `CategoriesUiState` gana `canReorder` (más de una categoría, pregunta 5).
- `components/`: `CategoryRow` añade al principio el asa `DragHandle` (nuevo `components/CategoryDragHandle.kt`, icono nuevo `ic_drag_handle.xml`, zona táctil de 48 dp) y las acciones de accesibilidad «Subir»/«Bajar» (`semantics { customActions }`) que mandan `OnCategoryMoved(id, índice ∓ 1)`, con `stateDescription` «Posición X de N» (pregunta 3; solo con más de una categoría). El asa queda fuera del foco de TalkBack (`clearAndSetSemantics`): lo cubren las acciones.
- Arrastre: `CategoriesState` (el `remember…State`, regla de Toms: controladores de UI dentro del State) crea un `CategoryDragState` con el `LazyListState` y el `HapticFeedback` (id arrastrado, desplazamiento, índice destino). `CategoriesList` usa ese `LazyListState`, eleva y desplaza la fila arrastrada (`graphicsLayer` + `zIndex`), desplaza con animación las filas que va pasando (`neighbourShift`) y al soltar manda `OnCategoryMoved(id, índiceDestino)`; la fila soltada se queda donde cayó hasta que llega el orden nuevo, para que no salte atrás un instante. La aritmética pura (qué índice corresponde a un desplazamiento y cuánto desplazar al llegar al borde) va en `DragReorderMath.kt`, sin Android, para probarla en la nube como `ZoomMath`.
- Vibración al coger la fila: `HapticFeedback` del `CategoriesState`.
- Se verifican contra androidx antes de fusionar (retro del sprint 6), con constancia en el PR: `detectDragGestures`, `PointerInputChange.consume`, `LazyListLayoutInfo.visibleItemsInfo`/`viewportStartOffset`/`viewportEndOffset`, `LazyListItemInfo.index/key/offset/size`, `itemsIndexed(key)`, `ScrollableState.dispatchRawDelta`, `withFrameNanos`, `animateFloatAsState`, `Modifier.zIndex`, `graphicsLayer { translationY, shadowElevation }`, `CustomAccessibilityAction`/`customActions`/`stateDescription`, `clearAndSetSemantics`, `LocalHapticFeedback`/`HapticFeedbackType.LongPress`.

### Accesibilidad (HU-7)
- Acciones «Subir» y «Bajar» en cada fila (AC4), con la posición como descripción de estado; el asa no estorba al foco de TalkBack y ocupa 48 dp. Letra grande: la fila crece, el asa no se solapa con el texto.

### Textos nuevos (es + en)
`category_move_up` («Subir» / «Move up»), `category_move_down` («Bajar» / «Move down»), `category_position` («Posición %1$d de %2$d» / «Position %1$d of %2$d»), `category_reorder_error` («No se pudo guardar el nuevo orden» / «The new order couldn't be saved»).

---

## 6. TDD y pruebas

RED primero, en commits separados, con `given …, when …, then …` y `// Given`, `// When`, `// Then`, en la nube módulo a módulo (retro del sprint 7):
- `:feature:library:domain` · `MoveCategoryUseCaseTest` (10): subir y bajar una posición, mover a cualquier índice, `toIndex` fuera de rango se ajusta, misma posición no escribe, id inexistente → `NotFound`, fallo de almacenamiento → `Storage`, `NOT_FOUND` del repositorio → `NotFound`.
- `:feature:library:data` · `RoomCategoryRepositoryTest`: el orden nuevo se guarda con posiciones 0…n-1 y se observa en ese orden; los huecos se compactan; nombre, icono y clave predefinida no cambian; ids de más, de menos o repetidos → `NOT_FOUND` sin escribir; fallo de almacenamiento → `Failure` sin cambios (AC3: el orden sale de la base, no de memoria).
- `:feature:library:presentation` · `CategoriesViewModelTest` (Turbine): el movimiento muestra el orden nuevo al momento, éxito lo mantiene, fallo lo revierte y emite el error, dos movimientos seguidos se aplican en orden, flags `moveUp/DownAvailable` en los extremos, `canReorder` con una sola categoría, el movimiento no cierra menús ni diálogos; `DragReorderMathTest`: índice destino por desplazamiento (hacia arriba, hacia abajo, filas de distinta altura, fuera de la lista), desplazamiento automático en los bordes.
- AC2 se cubre sin código nuevo en biblioteca ni «Datos del documento» (ya ordenan por la lista del repositorio); se añade una prueba en `RoomCategoryRepositoryTest` que fija ese contrato (lo que se observa sigue la posición).
- Konsist (arquitectura y políticas) en la nube; Kover ≥ 80 % dominio, ≥ 70 % global.
- Sin comentarios que expliquen lo obvio (retro del sprint 6).
- QA (a) en `docs/pruebas/HU-22.md` (un caso por criterio). Manuales PENDIENTE para la prueba conjunta: arrastrar arriba/abajo/al borde con 6 categorías y con letra grande; ver el orden en biblioteca y «Datos del documento»; cerrar y abrir la app; TalkBack «Subir»/«Bajar» y su aviso; primera y última; modo oscuro; inglés.

## 7. Riesgos

- **El arrastre en Compose no se compila en la nube**: puede haber errores de API que solo ve la compilación local (como DEF-1). Mitigación: contrastar cada API con androidx y mantener la lógica en `DragReorderMath` (probada).
- **Reordenar mientras se renombra**: `updateAll` reescribe filas leídas un instante antes; un cambio de nombre en esos milisegundos se perdería. Improbable (una sola persona y una sola pantalla); se asume.
- **Choque con HU-20** (`strings.xml`): el segundo en fusionar integra `sprint/08`.

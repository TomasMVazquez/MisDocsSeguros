---
name: android-compose-ui
description: >-
  Jetpack Compose UI architecture and performance rules for Native Android —
  strict MaterialTheme token usage (:core:ui), Composable parameter (> 3 variables ->
  data class model) & event lambda (>= 3 lambdas -> sealed class + single callback)
  caps, stability & recomposition skipping,
  state ownership, side effects, LazyColumn keys, draw/layout-phase animations,
  Modifier factories, Slot APIs, TextField UDF, and multi-state/font-scale previews.
  Trigger on phrases like "composable", "MaterialTheme", "recomposition",
  "LaunchedEffect", "Modifier", "LazyColumn", "preview", "animation", "design system",
  "stability", "graphicsLayer", "slot API", or "Compose performance".
---

# Native Android Jetpack Compose UI Standards

## 1. Core Principle: Dumb UI + Strict `MaterialTheme`

1. **Zero Business Logic in Compose & 1 File Per Composable**: Every `@Composable` function MUST live in its own `.kt` file (`<Screen>Screen.kt`, `<Screen>Content.kt`, `components/<Screen>EmptyState.kt`). Stateless `*Content` and sub-composables render `UiState` and forward `UiAction`s — nothing more. All state derivation and domain orchestration live in `ViewModel`s and `UseCase`s.
2. **100% `MaterialTheme` Construction (`:core:ui`)**:
   - Colors: `MaterialTheme.colorScheme.*` ONLY (never hardcode `Color(0xFF...)` or `Color.Red` inside `:feature:*:presentation`).
   - Typography: `MaterialTheme.typography.*` ONLY (never hardcode raw `fontSize = 14.sp` in feature screens).
   - Shapes & Spacing: `MaterialTheme.shapes.*` and `MaterialTheme.spacing.*` tokens exposed from `:core:ui`.
3. **Accessibility First**: Always pair this skill with `.agents/skills/compose-accessibility/SKILL.md` for non-truncated text scaling, TalkBack semantics, and `48.dp` touch targets.

---

## 2. Stability & Recomposition

Strong skipping mode is active by default in Kotlin 2.x Compose Compiler.
- Annotate a `UiState` or `*Ui` data class with `@Stable` or `@Immutable` **when** it holds fields the compiler treats as potentially unstable (`List`, `Set`, `Map`, or interfaces such as `UiText`).
- When all properties are primitives, `String`, or already-stable classes, no annotation is needed:

```kotlin
// Needs @Stable / @Immutable — holds List<NoteUi> and UiText interface
@Immutable
data class NoteListUiState(
    val notes: List<NoteUi> = emptyList(),
    val error: UiText? = null,
    val isLoading: Boolean = false
)

// No annotation needed — primitives and Strings only
data class NoteDetailUiState(
    val title: String = "",
    val body: String = "",
    val isSaving: Boolean = false
)
```

---

## 3. State Ownership & `derivedStateOf`

- **Application & Screen State**: Owned exclusively by the `ViewModel`'s `StateFlow` and observed in `*Screen` via `collectAsStateWithLifecycle()`, then passed into stateless `*Content`. Never store domain or form state in `remember` / `rememberSaveable` inside composables.
- **Compose-Internal Widget State & `<Screen>State` (`screenState`)**: Only UI-scroll/gesture/sheet/keyboard controllers (`LazyListState`, `PagerState`, `ScrollState`, `SheetState`, `SoftwareKeyboardController`, `SnackbarHostState`) use `remember*`. When a screen coordinates multiple UI controllers or platform contexts, group them into a dedicated `<Screen>State` class + `remember<Screen>State()` in `<Screen>State.kt` and pass it into `<Screen>Screen` via `screenState: <Screen>State = remember<Screen>State()`.
- Reserve `derivedStateOf` strictly for high-frequency Compose widget state (such as scroll offsets) driving boolean thresholds:

```kotlin
val lazyListState = rememberLazyListState()
val showScrollToTop by remember {
    derivedStateOf { lazyListState.firstVisibleItemIndex > 5 }
}
```

---

## 4. Side Effects

Prefer handling behavior via `ViewModel.onAction(...)` over composable side effects. When an Android UI/lifecycle bridge genuinely has no `ViewModel` equivalent, isolate it into a dedicated small helper composable:

```kotlin
@Composable
fun ObserveLifecycle(onStart: () -> Unit, onStop: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> onStart()
                Lifecycle.Event.ON_STOP -> onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}
```

**CompositionLocal Rule**: Never define custom `CompositionLocal`s inside `:feature:*:presentation` modules. Only `:core:ui`'s `AppTheme` defines design-system tokens (e.g., `LocalAppSpacing`).

---

## 5. Lazy Layouts

Always provide stable `key`s (and `contentType` when mixing heterogeneous item types) on `LazyColumn` / `LazyRow` items with unique IDs:

```kotlin
LazyColumn(
    contentPadding = PaddingValues(MaterialTheme.spacing.medium),
    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
) {
    items(
        items = state.notes,
        key = { it.id }
    ) { note ->
        NoteCard(
            note = note,
            onClick = { onAction(NoteListUiAction.OnNoteClick(note.id)) }
        )
    }
}
```

---

## 6. Recomposition-Free Animations & Deferred Reads

Animate in the **layout or draw phase** instead of triggering per-frame composition:
- **`Modifier.graphicsLayer { ... }`** for alpha, scale, rotation, and translation.
- **Lambda-based `Modifier.offset { ... }`** for positional changes.
- **Pass state providers `() -> T`** rather than raw values into animated helpers to defer reads past composition:

```kotlin
// Good — reads animated float inside draw phase only (zero recomposition)
val alpha by animateFloatAsState(
    targetValue = if (state.isVisible) 1f else 0f,
    label = "card_alpha"
)
Box(modifier = Modifier.graphicsLayer { this.alpha = alpha })

// Good — deferred lambda read in layout phase
fun Modifier.animatedOffset(offsetProvider: () -> IntOffset): Modifier =
    offset { offsetProvider() }
```

---

## 7. Modifier Extensions

Write plain `Modifier` factory chains or `Modifier.Node` implementations. Avoid `@Composable fun Modifier.*` extensions:

```kotlin
fun Modifier.cardContainer(
    containerColor: Color,
    shape: Shape
): Modifier = clip(shape).background(containerColor, shape)
```

---

## 8. Design System (`:core:ui` → `designsystem` Package) & Slot APIs

Inside `:core:ui`, organize all design-system tokens and reusable UI primitives under the **`designsystem` package** (`<basePackage>.core.ui.designsystem` — written without a hyphen so Kotlin `package`/`import` declarations remain clean and backtick-free):

```text
core/ui/src/main/kotlin/<basePackage>/core/ui/
├── designsystem/
│   ├── color/          # Palette constants & Light/Dark Material 3 ColorSchemes
│   ├── typography/     # Font families & Material 3 Typography definitions
│   ├── theme/          # AppTheme, Shapes, AppSpacing (MaterialTheme.spacing)
│   └── components/     # Reusable stateless Compose components (cards, buttons, inputs, bars)
├── accessibility/      # AccessibilityExtensions.kt
├── preview/            # @FontScalePreviews
├── ObserveAsEvents.kt
└── UiText.kt
```

- Use **Slot APIs** (`@Composable () -> Unit`) in `core.ui.designsystem.components` for components wrapping flexible layouts; prefer explicit **typed data parameters** in `:feature:*:presentation` composables up to the signature thresholds below:

```kotlin
package com.app.core.ui.designsystem.components

// :core:ui (designsystem.components) — flexible Slot API
@Composable
fun AppSectionCard(
    modifier: Modifier = Modifier,
    header: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(modifier = Modifier.padding(MaterialTheme.spacing.medium)) {
            header()
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
            content()
        }
    }
}
```

### Composable Parameter & Event Lambda Thresholds (STRICT)

Keep Composable signatures clean, readable, and stable by enforcing two hard thresholds:
1. **More Than 3 Data Variables (`> 3` → `data class` Model)**: Whenever a `@Composable` needs **more than 3 data variables/parameters** (excluding `modifier: Modifier = Modifier` and callbacks), package them into a dedicated `data class` model (`<Component>UiModel` / `<Component>Model`) and pass that single model parameter.
2. **3 or More Event Lambdas (`>= 3` → `sealed class` + Single Lambda)**: Whenever a `@Composable` needs **3 or more event/action lambdas** (excluding `@Composable () -> Unit` Slot API content slots), integrate all events into a dedicated `sealed class` (`On<Component>Action`) and pass a single callback lambda (`onAction: (On<Component>Action) -> Unit`).

```kotlin
// Good — > 3 data variables grouped in a data class, and >= 3 lambdas grouped in a sealed class
@Immutable
data class TaskItemCardUiModel(
    val id: String,
    val title: String,
    val subtitle: String,
    val dueDateLabel: String,
    val isCompleted: Boolean
)

sealed class OnTaskItemCardAction {
    data class OnToggleComplete(val taskId: String) : OnTaskItemCardAction()
    data class OnEditClick(val taskId: String) : OnTaskItemCardAction()
    data class OnDeleteClick(val taskId: String) : OnTaskItemCardAction()
}

@Composable
fun TaskItemCard(
    model: TaskItemCardUiModel,
    onAction: (OnTaskItemCardAction) -> Unit,
    modifier: Modifier = Modifier
) { ... }
```

---

## 9. TextField Unidirectional Flow

Keep text state in the `ViewModel` (`UiState`) and dispatch an action on change:

```kotlin
OutlinedTextField(
    value = state.title,
    onValueChange = { onAction(NoteEditorUiAction.OnTitleChange(it)) },
    label = { Text(text = stringResource(R.string.label_note_title)) },
    isError = state.titleError != null,
    supportingText = state.titleError?.let { error -> { Text(text = error.asString()) } },
    modifier = Modifier.fillMaxWidth()
)
```

---

## 10. Previews (`@PreviewLightDark` & `@FontScalePreviews`)

Every stateless `*Content` composable MUST include realistic previews wrapped in `AppTheme` (`Content`, `Empty`/`Error`, Light/Dark, and large font scale):

```kotlin
@PreviewLightDark
@FontScalePreviews
@Composable
private fun NoteListContentPreview() {
    AppTheme {
        NoteListContent(
            state = NoteListUiState(
                notes = listOf(
                    NoteUi("1", "Architecture review notes", "Nov 29"),
                    NoteUi("2", "Offline sync conflict checklist", "Nov 28")
                )
            ),
            onAction = {}
        )
    }
}
```

---
name: android-presentation-mvi
description: >-
  MVI-Lite (Unidirectional Data Flow) presentation layer for Native Android —
  screen package layout (interactions/, mappers/, components/), 1 Composable per
  file, UiState, UiAction, UiEffect, On<Screen>Navigation sealed class,
  UseCase-only ViewModels, Local-First StateFlow composition, Screen/Content split,
  Compose UI State Holder (screenState: <Screen>State = remember<Screen>State()),
  UiText & ObserveAsEvents (:core:ui), UI models, and SavedStateHandle process-death
  recovery. Trigger on phrases like "add a ViewModel", "create a screen", "MVI",
  "UiState", "UiAction", "UiEffect", "interactions", "Screen composable",
  "Content composable", "screenState", "onNavigation", "mappers", "UiText",
  "SavedStateHandle", "ObserveAsEvents", or "UI model".
---

# Native Android Presentation Layer (MVI-Lite / UDF)

## 1. Screen Package Layout & Non-Negotiable Rules

Every screen inside `:feature:<name>:presentation/screens/<screen_name>/` MUST follow this modular file and package layout:

```text
screens/<screen_name>/
├── interactions/                  # MVI-Lite contracts + outgoing screen navigation sealed class
│   ├── <Screen>UiState.kt
│   ├── <Screen>UiAction.kt
│   ├── <Screen>UiEffect.kt
│   └── On<Screen>Navigation.kt
├── mappers/                       # Domain -> UI (*Ui) & Error -> UiText mappers (NEVER in ViewModel)
│   └── <Screen>UiMapper.kt
├── components/                    # Screen-specific sub-composables (1 Composable = 1 .kt file)
│   └── <Screen>EmptyState.kt
├── <Screen>State.kt               # Compose UI State Holder (remember<Screen>State) when UI controllers exist
├── <Screen>ViewModel.kt
├── <Screen>Screen.kt              # Stateful entry Composable (ViewModel, Effects, screenState, onNavigation)
└── <Screen>Content.kt             # Stateless UI Composable (receives UiState + onAction; holds Previews)
```

1. **One File Per `@Composable`**: Every `@Composable` function MUST live in its own dedicated `.kt` file (`<Screen>Screen.kt`, `<Screen>Content.kt`, `components/<Screen>EmptyState.kt`, etc.). Never group multiple screen or sub-state composables in the same file (`@Preview` functions live alongside the stateless composable they preview).
2. **`interactions/` Package**: Holds `<Screen>UiState`, `<Screen>UiAction`, `<Screen>UiEffect`, and `sealed class On<Screen>Navigation`.
3. **`mappers/` Package**: Holds all Domain-to-UI mapping extensions (`toNoteUi()`, `toUiModel()`) and screen error `.toUiText()` extensions. **Never** write UI mapping functions inside `<Screen>ViewModel`.
4. **`<Screen>ViewModel`**: Injects **`:domain` `UseCase`s ONLY** (never `Repository` interfaces!), exposes `StateFlow<UiState>`, handles `onAction(UiAction)`, and emits `UiEffect`s via `Channel(Channel.BUFFERED)`.
5. **`<Screen>State` (`screenState`)**: Whenever a screen coordinates multiple Compose UI/platform controllers or contexts (`CoroutineScope`, `SheetState`, `SoftwareKeyboardController`, `SnackbarHostState`, `LazyListState`, `Context` helpers), encapsulate them in `<Screen>State.kt` (`remember<Screen>State()`) and accept it in `<Screen>Screen` via the standardized parameter name **`screenState: <Screen>State = remember<Screen>State()`**.
6. **`<Screen>Screen` + `<Screen>Content` Split (Separate Files)**:
   - `<Screen>Screen`: Stateful entry composable wiring `koinViewModel()`, `screenState`, `collectAsStateWithLifecycle()`, `ObserveAsEvents`, and `onNavigation: (On<Screen>Navigation) -> Unit`, delegating rendering to `<Screen>Content`.
   - `<Screen>Content`: 100% stateless UI receiving `(state: <Screen>UiState, onAction: (<Screen>UiAction) -> Unit, modifier: Modifier = Modifier)`.
7. **Composable Signature Thresholds**:
   - **`> 3` Data Variables → `data class` Model**: Any `@Composable` needing more than 3 data parameters (excluding `modifier` and callbacks) MUST group them into a single `data class` model.
   - **`>= 3` Event Lambdas → `sealed class` + Single Lambda**: Any `@Composable` needing 3 or more event callbacks (excluding `@Composable () -> Unit` UI slots) MUST consolidate them into a `sealed class` and accept a single callback lambda.

---

## 2. `interactions/` — `UiState`, `UiAction`, `UiEffect` & `On<Screen>Navigation`

```kotlin
// screens/notelist/interactions/NoteListUiState.kt
@Stable // Needed because List and UiText (interface) are not compiler-inferred primitives
data class NoteListUiState(
    val notes: List<NoteUi> = emptyList(),
    val isRefreshing: Boolean = false,
    val errorBanner: UiText? = null
)

// screens/notelist/interactions/NoteListUiAction.kt
sealed interface NoteListUiAction {
    data object OnBackClick : NoteListUiAction
    data object OnRefreshClick : NoteListUiAction
    data object OnOpenFilterSheetClick : NoteListUiAction
    data class OnNoteClick(val noteId: String) : NoteListUiAction
    data class OnDeleteNoteClick(val noteId: String) : NoteListUiAction
}

// screens/notelist/interactions/NoteListUiEffect.kt
sealed interface NoteListUiEffect {
    data class Navigate(val destination: OnNoteListNavigation) : NoteListUiEffect
    data object ShowFilterSheet : NoteListUiEffect
    data class ShowSnackbar(val message: UiText) : NoteListUiEffect
}

// screens/notelist/interactions/OnNoteListNavigation.kt
sealed class OnNoteListNavigation {
    data object OnBackClick : OnNoteListNavigation()
    data class OnNoteDetailClick(val noteId: String) : OnNoteListNavigation()
}
```

Always mutate `MutableStateFlow` atomically via `.update { it.copy(...) }` — never assign `.value = ...` across concurrent coroutines.

---

## 3. Local-First `ViewModel` (`UseCase`-Mediated)

Combine continuous local-first `Flow`s from `Observe*UseCase` with screen-local UI state (`MutableStateFlow`, named `localState` / `_uiState` / `formState` so `screenState` stays reserved for Compose's `<Screen>State`) via `stateIn(..., SharingStarted.WhileSubscribed(5_000), ...)`:

```kotlin
// screens/notelist/NoteListViewModel.kt
class NoteListViewModel(
    observeNotesUseCase: ObserveNotesUseCase,
    private val syncNotesUseCase: SyncNotesUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    private val localState = MutableStateFlow(NoteListUiState())

    private val _effects = Channel<NoteListUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val uiState: StateFlow<NoteListUiState> = combine(
        observeNotesUseCase(),
        localState
    ) { notes, current ->
        current.copy(notes = notes.map { it.toNoteUi() })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NoteListUiState()
    )

    fun onAction(action: NoteListUiAction) {
        when (action) {
            NoteListUiAction.OnBackClick -> {
                viewModelScope.launch {
                    _effects.send(NoteListUiEffect.Navigate(OnNoteListNavigation.OnBackClick))
                }
            }
            NoteListUiAction.OnRefreshClick -> refreshNotes()
            NoteListUiAction.OnOpenFilterSheetClick -> {
                viewModelScope.launch { _effects.send(NoteListUiEffect.ShowFilterSheet) }
            }
            is NoteListUiAction.OnNoteClick -> {
                viewModelScope.launch {
                    _effects.send(
                        NoteListUiEffect.Navigate(OnNoteListNavigation.OnNoteDetailClick(action.noteId))
                    )
                }
            }
            is NoteListUiAction.OnDeleteNoteClick -> deleteNote(action.noteId)
        }
    }

    private fun refreshNotes() {
        viewModelScope.launch {
            localState.update { it.copy(isRefreshing = true, errorBanner = null) }
            syncNotesUseCase()
                .onSuccess {
                    localState.update { it.copy(isRefreshing = false) }
                }
                .onFailure { error ->
                    localState.update { it.copy(isRefreshing = false) }
                    _effects.send(NoteListUiEffect.ShowSnackbar(error.toUiText()))
                }
        }
    }

    private fun deleteNote(noteId: String) {
        viewModelScope.launch {
            deleteNoteUseCase(noteId)
                .onFailure { error ->
                    _effects.send(NoteListUiEffect.ShowSnackbar(error.toUiText()))
                }
        }
    }
}
```

---

## 4. `UiText` & `ObserveAsEvents` (`:core:ui`)

### `UiText` vs. Plain `String`
- **Use `UiText`** for localized labels, validation messages, and mapped `Error`s originating from `R.string.*`.
- **Use plain `String`** for inherently dynamic user/domain data (author names, note titles, pre-formatted dates/currencies).

```kotlin
package com.app.core.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

sealed interface UiText {
    data class DynamicString(val value: String) : UiText
    class StringResource(
        @StringRes val id: Int,
        vararg val args: Any
    ) : UiText

    @Composable
    fun asString(): String = when (this) {
        is DynamicString -> value
        is StringResource -> stringResource(id, *args)
    }
}
```

### Lifecycle-Safe Event Collector (`:core:ui`)

Collect `Channel`-backed `effects` with `Dispatchers.Main.immediate` inside `repeatOnLifecycle(Lifecycle.State.STARTED)` so zero one-time events are dropped during configuration changes:

```kotlin
package com.app.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

@Composable
fun <T> ObserveAsEvents(
    flow: Flow<T>,
    key1: Any? = null,
    onEvent: (T) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(flow, lifecycleOwner.lifecycle, key1) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            withContext(Dispatchers.Main.immediate) {
                flow.collect(onEvent)
            }
        }
    }
}
```

---

## 5. Presentation UI Models & `mappers/` Package

When domain models need display formatting (dates, currency, badges) or domain errors map to `UiText`, define `*Ui` models in `interactions/` (or screen models) and place **all mapping functions inside the screen's `mappers/` package** — **NEVER** inside `<Screen>ViewModel`:

```kotlin
// screens/notelist/interactions/NoteUi.kt
data class NoteUi(
    val id: String,
    val title: String,
    val formattedDate: String
)

// screens/notelist/mappers/NoteListUiMapper.kt
fun Note.toNoteUi(): NoteUi = NoteUi(
    id = id,
    title = title,
    formattedDate = updatedAt.formatForDisplay()
)
```

---

## 6. Compose UI State Holder (`<Screen>State.kt` → `screenState`)

Whenever a screen coordinates multiple Compose UI/platform controllers or contexts (`CoroutineScope`, `SheetState`, `SoftwareKeyboardController`, `SnackbarHostState`, `LazyListState`, `Context` helpers), encapsulate them in `<Screen>State.kt` with a `remember<Screen>State(...)` builder so controller logic never pollutes `<Screen>Screen` or `<Screen>ViewModel`:

```kotlin
// screens/notelist/NoteListState.kt
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberNoteListState(
    scope: CoroutineScope = rememberCoroutineScope(),
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    keyboardController: SoftwareKeyboardController? = LocalSoftwareKeyboardController.current
): NoteListState = remember(scope, sheetState, keyboardController) {
    NoteListState(
        scope = scope,
        sheetState = sheetState,
        keyboardController = keyboardController
    )
}

@OptIn(ExperimentalMaterial3Api::class)
class NoteListState(
    val scope: CoroutineScope,
    val sheetState: SheetState,
    val keyboardController: SoftwareKeyboardController?
) {
    var bottomSheetModel by mutableStateOf<BottomSheetState?>(null)
        private set

    fun showBottomSheet(type: BottomSheetState) {
        keyboardController?.hide()
        bottomSheetModel = type
        scope.launch { sheetState.show() }
    }

    fun hideBottomSheet() {
        scope.launch {
            sheetState.hide()
            bottomSheetModel = null
        }
    }

    sealed class BottomSheetState {
        data object FilterOptions : BottomSheetState()
    }
}
```

---

## 7. `*Screen` + `*Content` Composable Split (1 Composable Per File)

Place `<Screen>Screen`, `<Screen>Content`, and every sub-composable (e.g., `components/<Screen>EmptyState.kt`) in **their own dedicated `.kt` files**:
- `<Screen>Screen` always uses the standardized parameter names **`onNavigation: (On<Screen>Navigation) -> Unit`** and **`screenState: <Screen>State = remember<Screen>State()`**.
- `<Screen>Content` renders the full visual content, accepting `state: <Screen>UiState` and `onAction: (<Screen>UiAction) -> Unit` (forwarded by `<Screen>Screen` to `viewModel::onAction`).

```kotlin
// screens/notelist/NoteListScreen.kt
@Composable
fun NoteListScreen(
    onNavigation: (OnNoteListNavigation) -> Unit,
    screenState: NoteListState = rememberNoteListState(),
    viewModel: NoteListViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is NoteListUiEffect.Navigate -> onNavigation(effect.destination)
            NoteListUiEffect.ShowFilterSheet ->
                screenState.showBottomSheet(NoteListState.BottomSheetState.FilterOptions)
            is NoteListUiEffect.ShowSnackbar -> { /* trigger host snackbar */ }
        }
    }

    NoteListContent(
        state = state,
        onAction = viewModel::onAction
    )
}
```

```kotlin
// screens/notelist/NoteListContent.kt
@Composable
fun NoteListContent(
    state: NoteListUiState,
    onAction: (NoteListUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.notes.isEmpty() && !state.isRefreshing) {
        NoteListEmptyState(modifier = modifier)
    } else {
        // Stateless MaterialTheme UI
    }
}
```

```kotlin
// screens/notelist/components/NoteListEmptyState.kt
@Composable
fun NoteListEmptyState(
    modifier: Modifier = Modifier
) {
    // Dedicated file per Composable — pure MaterialTheme tokens
}
```

---

## 8. Process Death Recovery (`SavedStateHandle`)

For forms or unsaved user input that must survive Android background process death, persist **only essential raw input keys** (never the entire `UiState`) in `SavedStateHandle`:

```kotlin
class NoteEditorViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val saveNoteUseCase: SaveNoteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        NoteEditorUiState(
            title = savedStateHandle[KEY_TITLE] ?: "",
            body = savedStateHandle[KEY_BODY] ?: ""
        )
    )
    val uiState = _uiState.asStateFlow()

    fun onAction(action: NoteEditorUiAction) {
        when (action) {
            is NoteEditorUiAction.OnTitleChange -> {
                savedStateHandle[KEY_TITLE] = action.title
                _uiState.update { it.copy(title = action.title, titleError = null) }
            }
            // ...
        }
    }

    private companion object {
        const val KEY_TITLE = "draft_title"
        const val KEY_BODY = "draft_body"
    }
}
```

---

## 9. Naming Conventions & Screen Checklist

| Element | Location | Convention | Example |
| :--- | :--- | :--- | :--- |
| ViewModel | `screens/<screen>/` | `<Screen>ViewModel` | `NoteListViewModel` |
| Compose UI State Holder | `screens/<screen>/` | `<Screen>State` / `remember<Screen>State()` (`screenState` param) | `NoteListState` / `rememberNoteListState()` |
| State | `screens/<screen>/interactions/` | `<Screen>UiState` | `NoteListUiState` |
| Action | `screens/<screen>/interactions/` | `<Screen>UiAction` | `NoteListUiAction` |
| Effect | `screens/<screen>/interactions/` | `<Screen>UiEffect` | `NoteListUiEffect` |
| Screen Navigation | `screens/<screen>/interactions/` | `On<Screen>Navigation` (`onNavigation` param) | `OnNoteListNavigation` |
| Domain/Error UI Mappers | `screens/<screen>/mappers/` | `<Screen>UiMapper.kt` | `Note.toNoteUi()`, `Error.toUiText()` |
| Stateful entry composable | `screens/<screen>/<Screen>Screen.kt` | `<Screen>Screen` | `NoteListScreen` |
| Stateless UI composable | `screens/<screen>/<Screen>Content.kt` | `<Screen>Content` | `NoteListContent` |
| Sub-composables | `screens/<screen>/components/` | 1 `.kt` file per `@Composable` | `NoteListEmptyState.kt` |
| Presentation model | `screens/<screen>/interactions/` | `<Model>Ui` / `<Model>UiModel` | `NoteUi` |

- [ ] Place `<Screen>UiState`, `<Screen>UiAction`, `<Screen>UiEffect`, and `On<Screen>Navigation` inside `screens/<screen>/interactions/`.
- [ ] Place all Domain-to-UI (`toNoteUi()` / `toUiModel()`) and screen error (`.toUiText()`) mappers inside `screens/<screen>/mappers/` (never inside `ViewModel`).
- [ ] Implement `<Screen>ViewModel` injecting `:domain` `UseCase`s only (bound in Koin `<feature>PresentationModule`).
- [ ] Encapsulate multi-controller Compose UI state in `<Screen>State.kt` (`remember<Screen>State()`) and accept it in `<Screen>Screen` as `screenState`.
- [ ] Keep **1 `@Composable` per file**: `<Screen>Screen.kt` (`onNavigation` + `screenState` + `collectAsStateWithLifecycle` + `ObserveAsEvents`), `<Screen>Content.kt` (stateless `state` + `onAction` + Previews), and individual files in `components/`.
- [ ] Enforce Composable signature caps across subcomponents: wrap `> 3` data variables into a `data class` model, and consolidate `>= 3` event lambdas into a `sealed class` with a single callback lambda.
- [ ] Persist critical form inputs in `SavedStateHandle` when applicable.

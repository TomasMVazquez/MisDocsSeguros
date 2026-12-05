---
name: android-presentation-mvi
description: >-
  MVI-Lite (Unidirectional Data Flow) presentation layer for Native Android —
  UiState, UiAction, UiEffect, UseCase-only ViewModels, Local-First StateFlow
  composition, Route/Screen split, UiText & ObserveAsEvents (:core:ui), UI models,
  and SavedStateHandle process-death recovery. Trigger on phrases like "add a
  ViewModel", "create a screen", "MVI", "UiState", "UiAction", "UiEffect",
  "Route composable", "Screen composable", "UiText", "SavedStateHandle",
  "ObserveAsEvents", or "UI model".
---

# Native Android Presentation Layer (MVI-Lite / UDF)

## 1. Overview & Non-Negotiable Rules

Every screen in `:feature:<name>:presentation` consists of:
1. **`<Screen>UiState`** — Single immutable `data class` holding all persistent screen state.
2. **`<Screen>UiAction`** — `sealed interface` of all user-triggered intents.
3. **`<Screen>UiEffect`** — `sealed interface` strictly for one-time side effects (navigation, transient snackbars, system launchers).
4. **`<Screen>ViewModel`** — Injects **`:domain` `UseCase`s ONLY** (never `Repository` interfaces!), exposes `StateFlow<UiState>`, handles `onAction(UiAction)`, and emits `UiEffect`s via `Channel(Channel.BUFFERED)`.
5. **`<Screen>Route` + `<Screen>Screen`** — Defined in the same `<Screen>Screen.kt` file (stateful `Route` wires Koin + lifecycle; stateless `Screen` renders pure UI).

---

## 2. `UiState`, `UiAction` & `UiEffect`

```kotlin
@Stable // Needed because List and UiText (interface) are not compiler-inferred primitives
data class NoteListUiState(
    val notes: List<NoteUi> = emptyList(),
    val isRefreshing: Boolean = false,
    val errorBanner: UiText? = null
)

sealed interface NoteListUiAction {
    data object OnRefreshClick : NoteListUiAction
    data class OnNoteClick(val noteId: String) : NoteListUiAction
    data class OnDeleteNoteClick(val noteId: String) : NoteListUiAction
}

sealed interface NoteListUiEffect {
    data class NavigateToDetail(val noteId: String) : NoteListUiEffect
    data class ShowSnackbar(val message: UiText) : NoteListUiEffect
}
```

Always mutate `MutableStateFlow` atomically via `.update { it.copy(...) }` — never assign `.value = ...` across concurrent coroutines.

---

## 3. Local-First `ViewModel` (`UseCase`-Mediated)

Combine continuous local-first `Flow`s from `Observe*UseCase` with screen-local UI state (`MutableStateFlow`) via `stateIn(..., SharingStarted.WhileSubscribed(5_000), ...)`:

```kotlin
class NoteListViewModel(
    observeNotesUseCase: ObserveNotesUseCase,
    private val syncNotesUseCase: SyncNotesUseCase,
    private val deleteNoteUseCase: DeleteNoteUseCase
) : ViewModel() {

    private val screenState = MutableStateFlow(NoteListUiState())

    private val _effects = Channel<NoteListUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val uiState: StateFlow<NoteListUiState> = combine(
        observeNotesUseCase(),
        screenState
    ) { notes, current ->
        current.copy(notes = notes.map { it.toNoteUi() })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NoteListUiState()
    )

    fun onAction(action: NoteListUiAction) {
        when (action) {
            NoteListUiAction.OnRefreshClick -> refreshNotes()
            is NoteListUiAction.OnNoteClick -> {
                viewModelScope.launch {
                    _effects.send(NoteListUiEffect.NavigateToDetail(action.noteId))
                }
            }
            is NoteListUiAction.OnDeleteNoteClick -> deleteNote(action.noteId)
        }
    }

    private fun refreshNotes() {
        viewModelScope.launch {
            screenState.update { it.copy(isRefreshing = true, errorBanner = null) }
            syncNotesUseCase()
                .onSuccess {
                    screenState.update { it.copy(isRefreshing = false) }
                }
                .onFailure { error ->
                    screenState.update { it.copy(isRefreshing = false) }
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

## 5. Presentation UI Models (`*Ui`)

When domain models need display formatting (dates, currency, badges), map them to dedicated `*Ui` models in `:feature:<name>:presentation`:

```kotlin
data class NoteUi(
    val id: String,
    val title: String,
    val formattedDate: String
)

fun Note.toNoteUi(): NoteUi = NoteUi(
    id = id,
    title = title,
    formattedDate = updatedAt.formatForDisplay()
)
```

---

## 6. `*Route` + `*Screen` Composable Split

Place `<Screen>Route` and `<Screen>Screen` in the **same `<Screen>Screen.kt` file**:

```kotlin
@Composable
fun NoteListRoute(
    onNavigateToDetail: (String) -> Unit,
    viewModel: NoteListViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is NoteListUiEffect.NavigateToDetail -> onNavigateToDetail(effect.noteId)
            is NoteListUiEffect.ShowSnackbar -> { /* trigger host snackbar */ }
        }
    }

    NoteListScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
fun NoteListScreen(
    state: NoteListUiState,
    onAction: (NoteListUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    // Stateless MaterialTheme UI
}
```

---

## 7. Process Death Recovery (`SavedStateHandle`)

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

## 8. Naming Conventions & Screen Checklist

| Element | Convention | Example |
| :--- | :--- | :--- |
| ViewModel | `<Screen>ViewModel` | `NoteListViewModel` |
| State | `<Screen>UiState` | `NoteListUiState` |
| Action | `<Screen>UiAction` | `NoteListUiAction` |
| Effect | `<Screen>UiEffect` | `NoteListUiEffect` |
| Stateful entry composable | `<Screen>Route` | `NoteListRoute` |
| Stateless UI composable | `<Screen>Screen` | `NoteListScreen` |
| Presentation model | `<Model>Ui` | `NoteUi` |

- [ ] Define `<Screen>UiState`, `<Screen>UiAction`, and `<Screen>UiEffect` in `:feature:<name>:presentation`.
- [ ] Implement `<Screen>ViewModel` injecting `:domain` `UseCase`s only (bound in Koin `<feature>PresentationModule`).
- [ ] Map domain/data errors to localized `UiText` resources via `.toUiText()`.
- [ ] Implement `<Screen>Route` (`collectAsStateWithLifecycle` + `ObserveAsEvents`) and stateless `<Screen>Screen`.
- [ ] Persist critical form inputs in `SavedStateHandle` when applicable.

---
name: android-navigation
description: >-
  Type-safe Jetpack Navigation 3 for Native Android Onion Architecture —
  @Serializable NavKey route definitions, modular EntryProviderScope feature
  extensions, ViewModel entry scoping, decoupled cross-feature callbacks, and
  NavDisplay assembly in :app. Trigger on phrases like "set up navigation",
  "Navigation 3", "NavDisplay", "NavKey", "rememberNavBackStack", "entryProvider",
  "add a route", "navigate between screens", or "cross-feature navigation".
---

# Native Android Navigation (Jetpack Navigation 3)

## 1. Core Principles

- **Jetpack Navigation 3 (`androidx.navigation3`)**: Use `NavKey`, `rememberNavBackStack`, `EntryProviderScope`, and `NavDisplay` (never legacy Navigation 2 `NavController` / string routes).
- **Type-Safe `@Serializable` Keys**: Every destination key implements `NavKey` and is annotated with `@Serializable`.
- **One Entry Builder per Feature**: Each `:feature:<name>:presentation` module exposes a single `EntryProviderScope<NavKey>.<feature>Entries(...)` extension function.
- **Zero Cross-Feature Coupling**: Feature `:presentation` modules **never** depend on other `:feature:*:presentation` modules or import sibling `NavKey`s. Each `<Screen>Screen` emits a single `onNavigation: (On<Screen>Navigation) -> Unit` sealed class (defined in `screens/<screen>/interactions/`), which `<feature>Entries(...)` translates into typed host callbacks wired in `:app`.
- **Primitive Arguments Only**: Pass **only scalar IDs/primitives** (`String`, `Long`, `Boolean`) inside `NavKey`s. Destination `ViewModel`s observe full domain data from the local-first Room SSOT through `UseCase`s.
- **ViewModel Entry Lifecycle**: Always attach `rememberSaveableStateHolderNavEntryDecorator()` and `rememberViewModelStoreNavEntryDecorator()` to `NavDisplay` so `koinViewModel()` scopes ViewModels to their `NavKey` back-stack entry and clears them on pop.

---

## 2. Defining Route Keys (`:feature:<name>:presentation`)

Use `@Serializable data object` for parameterless destinations and `@Serializable data class` for destinations taking primitive IDs. Suffix keys with `NavKey` so they never collide with stateful `<Screen>Screen` composables:

```kotlin
package com.app.feature.notes.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object NoteListNavKey : NavKey

@Serializable
data class NoteDetailNavKey(val noteId: String) : NavKey
```

---

## 3. Feature Entry Provider Extension (`:feature:<name>:presentation`)

Each feature contributes its screens via an extension on `EntryProviderScope<NavKey>`, mapping each screen's `On<Screen>Navigation` sealed class to host callbacks and passing primitive IDs to `koinViewModel` via `parametersOf(...)`:

```kotlin
package com.app.feature.notes.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.app.feature.notes.presentation.screens.detail.NoteDetailScreen
import com.app.feature.notes.presentation.screens.detail.interactions.OnNoteDetailNavigation
import com.app.feature.notes.presentation.screens.list.NoteListScreen
import com.app.feature.notes.presentation.screens.list.interactions.OnNoteListNavigation

fun EntryProviderScope<NavKey>.notesEntries(
    onOpenNoteDetail: (noteId: String) -> Unit,
    onOpenEditor: (noteId: String) -> Unit, // Cross-feature callback
    onBack: () -> Unit
) {
    entry<NoteListNavKey> {
        NoteListScreen(
            onNavigation = { navigation ->
                when (navigation) {
                    OnNoteListNavigation.OnBackClick -> onBack()
                    is OnNoteListNavigation.OnNoteDetailClick -> onOpenNoteDetail(navigation.noteId)
                }
            }
        )
    }

    entry<NoteDetailNavKey> { key ->
        NoteDetailScreen(
            noteId = key.noteId,
            onNavigation = { navigation ->
                when (navigation) {
                    OnNoteDetailNavigation.OnBackClick -> onBack()
                    OnNoteDetailNavigation.OnEditClick -> onOpenEditor(key.noteId)
                }
            }
        )
    }
}
```

---

## 4. Assembling `NavDisplay` & Back Stack in `:app`

`:app` owns the `NavBackStack` state and connects intra-feature and cross-feature navigation callbacks in one place:

```kotlin
package com.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.app.feature.editor.presentation.navigation.EditorNavKey
import com.app.feature.editor.presentation.navigation.editorEntries
import com.app.feature.notes.presentation.navigation.NoteDetailNavKey
import com.app.feature.notes.presentation.navigation.NoteListNavKey
import com.app.feature.notes.presentation.navigation.notesEntries

@Composable
fun AppNavigationHost(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(NoteListNavKey)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            notesEntries(
                onOpenNoteDetail = { id -> backStack.add(NoteDetailNavKey(id)) },
                onOpenEditor = { id -> backStack.add(EditorNavKey(id)) },
                onBack = { backStack.removeLastOrNull() }
            )
            editorEntries(
                onBack = { backStack.removeLastOrNull() }
            )
        }
    )
}
```

---

## 5. Receiving Route Arguments in `ViewModel`

Pass `NavKey` scalar fields into the `*Screen` composable and forward them to `koinViewModel` with `parametersOf`:

```kotlin
@Composable
fun NoteDetailScreen(
    noteId: String,
    onNavigation: (OnNoteDetailNavigation) -> Unit,
    viewModel: NoteDetailViewModel = koinViewModel(
        key = noteId,
        parameters = { parametersOf(noteId) }
    )
) { ... }

class NoteDetailViewModel(
    private val noteId: String,
    observeNoteDetailUseCase: ObserveNoteDetailUseCase
) : ViewModel() {
    val uiState = observeNoteDetailUseCase(noteId)
        .map { note -> NoteDetailUiState(note = note?.toNoteUi()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NoteDetailUiState())
}
```

---

## 6. Naming Conventions

| Element | Convention | Example |
| :--- | :--- | :--- |
| Destination key | `<Screen>NavKey` | `NoteListNavKey`, `NoteDetailNavKey` |
| Screen outgoing navigation | `On<Screen>Navigation` (in `interactions/`) | `OnNoteListNavigation`, `OnNoteDetailNavigation` |
| Feature entry builder | `<feature>Entries(...)` on `EntryProviderScope<NavKey>` | `notesEntries(...)` |
| Root host composable (`:app`) | `AppNavigationHost` | `AppNavigationHost()` |

---

## 7. Checklist: Adding Navigation for a New Feature

- [ ] Define `@Serializable` `NavKey` objects/data classes with scalar-only fields in `:feature:<name>:presentation`.
- [ ] Create `EntryProviderScope<NavKey>.<feature>Entries(...)` in `:feature:<name>:presentation`.
- [ ] Expose screen navigation via `onNavigation: (On<Screen>Navigation) -> Unit` and map it to typed host callbacks in `<feature>Entries(...)` (never import sibling feature `NavKey`s).
- [ ] Pass `NavKey` IDs into `koinViewModel(key = ..., parameters = { parametersOf(...) })` inside `*Screen` composables.
- [ ] Register `<feature>Entries(...)` inside `:app`'s `AppNavigationHost` (`NavDisplay` with `rememberViewModelStoreNavEntryDecorator()`).

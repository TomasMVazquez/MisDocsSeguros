# Presentation & UI Module Rules (`:core:ui` & `:feature:*:presentation`)

> **Placement**: Copy this file to `core/ui/AGENTS.md` and `feature/<name>/presentation/AGENTS.md`.

---

## 1. Boundary & Dependency Laws (STRICT)

1. **Mandatory `UseCase` Mediation**: `ViewModel`s inject **ONLY** `UseCase`s from `:domain` (plus saved-state/navigation primitives). `ViewModel`s **NEVER** inject `Repository` interfaces or import anything from `:data`.
2. **Forbidden Dependencies**: `:feature:<name>:presentation` must NEVER depend on `:core:data`, `:feature:*:data`, or another feature's `:presentation` implementation module.

---

## 2. Screen Package Structure & File Modularity (STRICT)

Every screen inside `:feature:<name>:presentation` MUST follow this modular package layout and **1 Composable per file** rule:

```text
feature/<name>/presentation/
├── di/
│   └── <Feature>PresentationModule.kt
├── navigation/
│   ├── <Feature>NavKey.kt
│   └── <Feature>Entries.kt
└── screens/
    └── <screen_name>/
        ├── interactions/                  # MVI-Lite contracts & screen navigation sealed class
        │   ├── <Screen>UiState.kt
        │   ├── <Screen>UiAction.kt
        │   ├── <Screen>UiEffect.kt
        │   └── On<Screen>Navigation.kt
        ├── mappers/                       # Domain -> UI & Error -> UiText mappers (NEVER inside ViewModel)
        │   └── <Screen>UiMapper.kt
        ├── components/                    # Screen-specific sub-composables (1 Composable = 1 .kt file)
        │   └── <Screen>EmptyState.kt
        ├── <Screen>State.kt               # Compose UI State Holder (remember<Screen>State) when UI controllers exist
        ├── <Screen>ViewModel.kt
        ├── <Screen>Screen.kt              # Stateful: ViewModel, Effects, screenState & onNavigation
        └── <Screen>Content.kt             # Stateless: full screen UI receiving UiState + onAction (+ Previews)
```

1. **One File Per `@Composable`**: Every `@Composable` function MUST reside in its own dedicated `.kt` file (e.g., `<Screen>Screen.kt`, `<Screen>Content.kt`, `components/<Screen>EmptyState.kt`). Never bundle multiple screen or sub-state composables into a single file (`@Preview` functions live alongside the stateless composable they preview).
2. **`interactions/` Package**: All MVI-Lite contracts (`<Screen>UiState`, `<Screen>UiAction`, `<Screen>UiEffect`) and the screen's outgoing navigation sealed class (`On<Screen>Navigation`) live inside `interactions/`.
3. **`mappers/` Package**: All Domain-to-UI mapping extensions (`toUiModel()`) and screen error mappers (`toUiText()`) live inside `mappers/` — **NEVER** define mapping functions inside `<Screen>ViewModel`.
4. **Compose UI State Holder (`<Screen>State.kt` → `screenState`)**: Whenever a screen coordinates multiple Compose UI/platform controllers or contexts (`CoroutineScope`, `SheetState`, `SoftwareKeyboardController`, `SnackbarHostState`, `LazyListState`, or `Context` helpers), unify them in `<Screen>State` + `remember<Screen>State(...)` and inject it into `<Screen>Screen` using the mandatory parameter name **`screenState: <Screen>State = remember<Screen>State()`**.
5. **Composable Parameter & Lambda Limits (STRICT)**:
   - **Data Parameters (`> 3` Variables → `data class` Model)**: When a `@Composable` requires **more than 3 data variables/parameters** (excluding `modifier: Modifier = Modifier` and callbacks), encapsulate them in a dedicated `data class` UI model (e.g., `<Component>UiModel`) so the Composable receives a single cohesive model instead of scattered variables.
   - **Event Lambdas (`>= 3` Lambdas → `sealed class` + Single Lambda)**: When a `@Composable` requires **3 or more event/action lambdas** (excluding `@Composable () -> Unit` Slot API content parameters), consolidate them into a dedicated `sealed class` (e.g., `On<Component>Action`) and pass a single callback lambda (`onAction: (On<Component>Action) -> Unit`).
   - **Project exception (framework v1.3.5 adoption, 2026-12-09)**: `remember<Screen>State(...)` factories are not UI components; their parameters only inject defaults (`rememberCoroutineScope()`, `LocalContext.current`…), so the limits do not apply to them. Likewise the framework-mandated `screenState` and `viewModel` parameters of `<Screen>Screen` are not counted as data. A component internal to one screen whose events are exactly that screen's actions takes `onAction: (<Screen>UiAction) -> Unit` instead of a dedicated `On<Component>Action` (e.g. `DocumentCard`, `PdfPages`). Konsist (`ArchitectureBoundaryTest`) enforces both limits on every other `@Composable` in `:feature:*:presentation`.

---

## 3. MVI-Lite (`*Screen` + `*Content` Split) Standard

Every feature screen defines cohesive contracts across its files:
1. **`@Immutable data class <Screen>UiState`** (`interactions/`): Single source of persistent UI truth (`isLoading`, screen data, inline validation errors, active dialog state).
2. **`sealed interface <Screen>UiAction`** (`interactions/`): All user interactions (`OnTaskClicked`, `OnTitleChanged`, `OnCreateSubmitted`, `OnBackClick`).
3. **`sealed interface <Screen>UiEffect`** (`interactions/`): Strictly one-off side effects that **cannot** be modeled as persistent UI state (navigation triggers, sheet triggers, transient snackbars, system launchers), delivered via `Channel<UiEffect>(Channel.BUFFERED).receiveAsFlow()`.
4. **`sealed class On<Screen>Navigation`** (`interactions/`): Models all outgoing navigation events from the screen (e.g., `data object OnBackClick`, `data class OnTaskDetailClick(val taskId: String)`), exposed from `<Screen>Screen` via a single **`onNavigation: (On<Screen>Navigation) -> Unit`** lambda.
5. **Stateful `<Screen>Screen` + Stateless `<Screen>Content` Split (Separate Files)**:
   - `<Screen>Screen.kt`: Injects `ViewModel` via `koinViewModel()`, receives `onNavigation: (On<Screen>Navigation) -> Unit` and `screenState: <Screen>State = remember<Screen>State()` (when applicable), collects `uiState` via **`collectAsStateWithLifecycle()`** (never raw `collectAsState()`), handles `effects` via `ObserveAsEvents`, and renders `<Screen>Content(state = uiState, onAction = viewModel::onAction)`.
   - `<Screen>Content.kt`: 100% stateless, deterministic, previewable, and UI-testable without Koin or a `ViewModel`. Receives `state: <Screen>UiState` and `onAction: (<Screen>UiAction) -> Unit`.

### Canonical Screen Package Blueprint

```kotlin
// screens/tasks/interactions/TasksUiState.kt
package com.app.feature.tasks.presentation.screens.tasks.interactions

import androidx.compose.runtime.Immutable
import com.app.core.ui.UiText

@Immutable
data class TasksUiState(
    val items: List<TaskUiModel> = emptyList(),
    val draftTitle: String = "",
    val isSubmitting: Boolean = false,
    val titleError: UiText? = null
)

data class TaskUiModel(
    val id: String,
    val title: String
)
```

```kotlin
// screens/tasks/interactions/TasksUiAction.kt
package com.app.feature.tasks.presentation.screens.tasks.interactions

sealed interface TasksUiAction {
    data object OnBackClick : TasksUiAction
    data class OnDraftChanged(val value: String) : TasksUiAction
    data object OnSubmitClicked : TasksUiAction
    data object OnOpenFilterSheetClick : TasksUiAction
    data class OnTaskClicked(val taskId: String) : TasksUiAction
}
```

```kotlin
// screens/tasks/interactions/TasksUiEffect.kt
package com.app.feature.tasks.presentation.screens.tasks.interactions

import com.app.core.ui.UiText

sealed interface TasksUiEffect {
    data class Navigate(val destination: OnTasksNavigation) : TasksUiEffect
    data object ShowFilterSheet : TasksUiEffect
    data class ShowMessage(val message: UiText) : TasksUiEffect
}
```

```kotlin
// screens/tasks/interactions/OnTasksNavigation.kt
package com.app.feature.tasks.presentation.screens.tasks.interactions

sealed class OnTasksNavigation {
    data object OnBackClick : OnTasksNavigation()
    data class OnTaskDetailClick(val taskId: String) : OnTasksNavigation()
}
```

```kotlin
// screens/tasks/mappers/TasksUiMapper.kt
package com.app.feature.tasks.presentation.screens.tasks.mappers

import com.app.feature.tasks.domain.Task
import com.app.feature.tasks.presentation.screens.tasks.interactions.TaskUiModel

fun Task.toUiModel(): TaskUiModel = TaskUiModel(
    id = id,
    title = title
)
```

```kotlin
// screens/tasks/TasksState.kt
package com.app.feature.tasks.presentation.screens.tasks

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberTasksState(
    scope: CoroutineScope = rememberCoroutineScope(),
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    keyboardController: SoftwareKeyboardController? = LocalSoftwareKeyboardController.current
): TasksState = remember(scope, sheetState, keyboardController) {
    TasksState(
        scope = scope,
        sheetState = sheetState,
        keyboardController = keyboardController
    )
}

@OptIn(ExperimentalMaterial3Api::class)
class TasksState(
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

```kotlin
// screens/tasks/TasksViewModel.kt
package com.app.feature.tasks.presentation.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.core.domain.result.onFailure
import com.app.core.domain.result.onSuccess
import com.app.feature.tasks.domain.CreateTaskUseCase
import com.app.feature.tasks.domain.ObserveTasksUseCase
import com.app.feature.tasks.presentation.screens.tasks.interactions.OnTasksNavigation
import com.app.feature.tasks.presentation.screens.tasks.interactions.TasksUiAction
import com.app.feature.tasks.presentation.screens.tasks.interactions.TasksUiEffect
import com.app.feature.tasks.presentation.screens.tasks.interactions.TasksUiState
import com.app.feature.tasks.presentation.screens.tasks.mappers.toUiModel
import com.app.feature.tasks.presentation.screens.tasks.mappers.toUiText
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TasksViewModel(
    observeTasksUseCase: ObserveTasksUseCase,
    private val createTaskUseCase: CreateTaskUseCase
) : ViewModel() {

    private val formState = MutableStateFlow(TasksUiState())
    private val _effects = Channel<TasksUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val uiState: StateFlow<TasksUiState> = combine(
        observeTasksUseCase(includeCompleted = true),
        formState
    ) { tasks, form ->
        form.copy(items = tasks.map { it.toUiModel() })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState()
    )

    fun onAction(action: TasksUiAction) {
        when (action) {
            TasksUiAction.OnBackClick ->
                viewModelScope.launch { _effects.send(TasksUiEffect.Navigate(OnTasksNavigation.OnBackClick)) }
            is TasksUiAction.OnDraftChanged ->
                formState.update { it.copy(draftTitle = action.value, titleError = null) }
            TasksUiAction.OnSubmitClicked -> submitTask()
            TasksUiAction.OnOpenFilterSheetClick ->
                viewModelScope.launch { _effects.send(TasksUiEffect.ShowFilterSheet) }
            is TasksUiAction.OnTaskClicked ->
                viewModelScope.launch {
                    _effects.send(TasksUiEffect.Navigate(OnTasksNavigation.OnTaskDetailClick(action.taskId)))
                }
        }
    }

    private fun submitTask() {
        val currentTitle = uiState.value.draftTitle
        viewModelScope.launch {
            formState.update { it.copy(isSubmitting = true) }
            createTaskUseCase(currentTitle)
                .onSuccess {
                    formState.update { it.copy(draftTitle = "", isSubmitting = false) }
                }
                .onFailure { error ->
                    formState.update {
                        it.copy(isSubmitting = false, titleError = error.toUiText())
                    }
                }
        }
    }
}
```

```kotlin
// screens/tasks/TasksScreen.kt
package com.app.feature.tasks.presentation.screens.tasks

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.core.ui.ObserveAsEvents
import com.app.feature.tasks.presentation.screens.tasks.interactions.OnTasksNavigation
import com.app.feature.tasks.presentation.screens.tasks.interactions.TasksUiEffect
import org.koin.androidx.compose.koinViewModel

@Composable
fun TasksScreen(
    onNavigation: (OnTasksNavigation) -> Unit,
    screenState: TasksState = rememberTasksState(),
    viewModel: TasksViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is TasksUiEffect.Navigate -> onNavigation(effect.destination)
            TasksUiEffect.ShowFilterSheet ->
                screenState.showBottomSheet(TasksState.BottomSheetState.FilterOptions)
            is TasksUiEffect.ShowMessage -> { /* Trigger host SnackbarState */ }
        }
    }

    TasksContent(
        state = state,
        onAction = viewModel::onAction
    )
}
```

```kotlin
// screens/tasks/TasksContent.kt
package com.app.feature.tasks.presentation.screens.tasks

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.app.feature.tasks.presentation.screens.tasks.components.TasksEmptyState
import com.app.feature.tasks.presentation.screens.tasks.interactions.TasksUiAction
import com.app.feature.tasks.presentation.screens.tasks.interactions.TasksUiState

@Composable
fun TasksContent(
    state: TasksUiState,
    onAction: (TasksUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.items.isEmpty() && !state.isSubmitting) {
        TasksEmptyState(modifier = modifier)
    } else {
        // Pure MaterialTheme UI implementation (see android-compose-ui & compose-accessibility skills)
    }
}
```

```kotlin
// screens/tasks/components/TasksEmptyState.kt
package com.app.feature.tasks.presentation.screens.tasks.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun TasksEmptyState(
    modifier: Modifier = Modifier
) {
    // Dedicated file per Composable — pure MaterialTheme tokens
}
```

---

## 4. Jetpack Navigation 3 Standard

> Load `.agents/skills/android-navigation/SKILL.md` whenever defining routes or wiring `NavDisplay`.

1. **Type-Safe `@Serializable` Route Keys**: Define `NavKey` implementations carrying **lightweight primitive IDs only** (never pass domain models or large objects in navigation routes—destination `ViewModel`s observe full data from the local-first SSOT via `UseCase`s).
2. **Modular Entry Contributions & `On<Screen>Navigation` Mapping**: Each `:feature:<name>:presentation` module exposes an `EntryProviderScope<NavKey>.<feature>Entries(...)` extension registered into `:app`'s root `NavDisplay` + `rememberNavBackStack(...)`, translating each screen's `On<Screen>Navigation` sealed class into host callbacks:

```kotlin
package com.app.feature.tasks.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.app.feature.tasks.presentation.screens.detail.TaskDetailScreen
import com.app.feature.tasks.presentation.screens.detail.interactions.OnTaskDetailNavigation
import com.app.feature.tasks.presentation.screens.tasks.TasksScreen
import com.app.feature.tasks.presentation.screens.tasks.interactions.OnTasksNavigation
import kotlinx.serialization.Serializable

@Serializable
data object TasksListNavKey : NavKey

@Serializable
data class TaskDetailNavKey(val taskId: String) : NavKey

fun EntryProviderScope<NavKey>.tasksEntries(
    onNavigateToDetail: (String) -> Unit,
    onBack: () -> Unit
) {
    entry<TasksListNavKey> {
        TasksScreen(
            onNavigation = { navigation ->
                when (navigation) {
                    OnTasksNavigation.OnBackClick -> onBack()
                    is OnTasksNavigation.OnTaskDetailClick -> onNavigateToDetail(navigation.taskId)
                }
            }
        )
    }
    entry<TaskDetailNavKey> { key ->
        TaskDetailScreen(
            taskId = key.taskId,
            onNavigation = { navigation ->
                when (navigation) {
                    OnTaskDetailNavigation.OnBackClick -> onBack()
                }
            }
        )
    }
}
```

---

## 5. Strict `MaterialTheme`, `:core:ui` `designsystem` Package & Accessibility Rules

> **Required Skills**: Load `.agents/skills/android-presentation-mvi/SKILL.md`, `.agents/skills/android-compose-ui/SKILL.md`, `.agents/skills/compose-accessibility/SKILL.md`, and `.agents/skills/android-testing/SKILL.md` when building or testing UI.

- **Mandatory `:core:ui` `designsystem` Package Layout**:
  All design-system primitives and reusable UI widgets live inside `<basePackage>.core.ui.designsystem` (Kotlin package identifier `designsystem`, since hyphens are invalid in Kotlin package names):
  - `core.ui.designsystem.color` — Palette definitions and Light/Dark `ColorScheme`s.
  - `core.ui.designsystem.typography` — Font families and Material 3 `Typography` scales.
  - `core.ui.designsystem.theme` — `AppTheme`, `Shapes`, `AppSpacing` (`MaterialTheme.spacing`), and theme extensions.
  - `core.ui.designsystem.components` — All reusable stateless Compose components (cards, buttons, top bars, inputs, chips, badges).
- **Semantic Theme Tokens Only**:
  - Colors: `MaterialTheme.colorScheme.*` ONLY (always pair container colors with matching `on*` colors). **Forbidden**: `Color(0xFF...)` or `Color.Red` inside `:feature:*:presentation` (palette tokens exist exclusively in `core.ui.designsystem.color`).
  - Typography: `MaterialTheme.typography.*` ONLY. **Forbidden**: raw `fontSize = 16.sp` overrides in feature screens (type scales exist exclusively in `core.ui.designsystem.typography`).
  - Shapes & Spacing: `MaterialTheme.shapes.*` and `MaterialTheme.spacing.*` tokens from `core.ui.designsystem.theme`.
- **Localized Strings & Safe Errors**:
  - **Forbidden**: Hardcoded user-facing string literals in Composables or ViewModels.
  - Map every `DataError` and feature `Error` into `UiText.StringResource(R.string.*)` so users always see friendly, actionable guidance—never technical error codes.
- **Compose Stability & Previews**:
  - Annotate `UiState` with `@Stable` / `@Immutable` when holding `List`/`Map`/`Set` or `UiText` interfaces.
  - Include `@PreviewLightDark` and `@FontScalePreviews` wrapped in `:core:ui`'s `AppTheme` covering realistic `Content`, `Empty`, and `Error` states.
- **Accessibility (`compose-accessibility` Skill)**:
  - **Zero text truncation**: NEVER use `maxLines = 1`, `TextOverflow.Ellipsis`, or fixed `Modifier.height(...)` on text-bearing layouts; allow natural wrapping up to `1.5x+` font scale using proportional `Row` weights or `FlowRow`.
  - Keep interactive touch targets `>= 48.dp × 48.dp`, use `Modifier.accessibilityBlock()` / `accessibilityClick(...)` from `:core:ui`, set `contentDescription = null` on decorative icons, and use localized `stringResource(...)` on standalone icons.

---

## 6. Koin Constructor DSL Module (`:feature:<name>:presentation`)

Load `.agents/skills/android-di-koin/SKILL.md` for full Koin conventions (including `parametersOf(...)` for Navigation 3 route IDs). Bind feature `UseCase`s (`factoryOf`) and `ViewModel`s (`viewModelOf`) here so `:domain` stays 100% free of Koin imports:

```kotlin
package com.app.feature.tasks.presentation.di

import com.app.feature.tasks.domain.CreateTaskUseCase
import com.app.feature.tasks.domain.ObserveTasksUseCase
import com.app.feature.tasks.presentation.screens.tasks.TasksViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val tasksPresentationModule = module {
    factoryOf(::ObserveTasksUseCase)
    factoryOf(::CreateTaskUseCase)
    viewModelOf(::TasksViewModel)
}
```

---

## 7. Presentation TDD & Verification Gate (`RED → GREEN → REFACTOR`)

- Develop `mappers/` (`.toUiModel()`, `.toUiText()`), `ViewModel` state transitions, one-off `effects`, and interactive `*Content` UI flows strictly via **Iterative TDD** (`.agents/skills/android-testing/SKILL.md`):
  1. **`RED`**: Define `interactions/` (`UiState`/`UiAction`/`UiEffect`/`On<Screen>Navigation`) + minimal `ViewModel`/`mappers/` stubs, write initial failing **`GIVEN - WHEN - THEN`** unit tests (`// Given`, `// When`, `// Then` + `` `given ..., when ..., then ...` `` names; `given..._when..._then...` in `androidTest`) using fake `Repository`-backed `UseCase`s, `UnconfinedTestDispatcher`, and `Turbine`, and run `./gradlew :feature:<name>:presentation:testDebugUnitTest` to confirm expected failure.
  2. **`GREEN`**: Implement only the minimal `UseCase`-mediated `ViewModel` and `mappers/` logic needed to pass those initial tests.
  3. **`REFACTOR`**: Refactor incrementally (iterating `RED → GREEN → REFACTOR` for remaining UI actions, `SavedStateHandle` recovery, and stateless `*Content` Robot tests) while keeping tests 100% green.
- **Definition of Done**: Run `./gradlew :feature:<name>:presentation:testDebugUnitTest` and verify `@PreviewLightDark` and `@FontScalePreviews` functions compile cleanly.

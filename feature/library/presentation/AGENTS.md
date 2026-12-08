# Presentation & UI Module Rules (`:core:ui` & `:feature:*:presentation`)

> **Placement**: Copy this file to `core/ui/AGENTS.md` and `feature/<name>/presentation/AGENTS.md`.

---

## 1. Boundary & Dependency Laws (STRICT)

1. **Mandatory `UseCase` Mediation**: `ViewModel`s inject **ONLY** `UseCase`s from `:domain` (plus saved-state/navigation primitives). `ViewModel`s **NEVER** inject `Repository` interfaces or import anything from `:data`.
2. **Forbidden Dependencies**: `:feature:<name>:presentation` must NEVER depend on `:core:data`, `:feature:*:data`, or another feature's `:presentation` implementation module.

---

## 2. MVI-Lite (Unidirectional Data Flow) Standard

Every feature screen defines 4 cohesive contracts:
1. **`@Immutable data class <Feature>UiState`**: Single source of UI truth (`isLoading`, screen data, inline validation errors, active dialog state).
2. **`sealed interface <Feature>UiAction`**: All user interactions (`OnTaskClicked`, `OnTitleChanged`, `OnCreateSubmitted`, `OnRetrySync`).
3. **`sealed interface <Feature>UiEffect`**: Strictly one-off side effects that **cannot** be modeled as persistent UI state (navigation triggers, transient snackbars, system share/permission launchers), delivered via `Channel<UiEffect>(Channel.BUFFERED).receiveAsFlow()`.
4. **Stateful `Route` + Stateless `Screen` Split**:
   - `<Feature>Route`: Injects `ViewModel` via `koinViewModel()`, collects `uiState` via **`collectAsStateWithLifecycle()`** (never raw `collectAsState()`), observes `effects` in `LaunchedEffect`, and forwards callbacks.
   - `<Feature>Screen(state: UiState, onAction: (UiAction) -> Unit, modifier: Modifier = Modifier)`: 100% stateless, deterministic, previewable, and UI-testable without Koin or a `ViewModel`.

### Canonical ViewModel & Composable Blueprint

```kotlin
package com.app.feature.tasks.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.app.core.ui.UiText
import com.app.feature.tasks.domain.CreateTaskError
import com.app.feature.tasks.domain.CreateTaskUseCase
import com.app.feature.tasks.domain.ObserveTasksUseCase
import com.app.core.domain.result.onFailure
import com.app.core.domain.result.onSuccess
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

@Immutable
data class TasksUiState(
    val items: List<TaskUiModel> = emptyList(),
    val draftTitle: String = "",
    val isSubmitting: Boolean = false,
    val titleError: UiText? = null
)

sealed interface TasksUiAction {
    data class OnDraftChanged(val value: String) : TasksUiAction
    data object OnSubmitClicked : TasksUiAction
    data class OnTaskClicked(val taskId: String) : TasksUiAction
}

sealed interface TasksUiEffect {
    data class NavigateToDetail(val taskId: String) : TasksUiEffect
    data class ShowMessage(val message: UiText) : TasksUiEffect
}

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
            is TasksUiAction.OnDraftChanged ->
                formState.update { it.copy(draftTitle = action.value, titleError = null) }
            TasksUiAction.OnSubmitClicked -> submitTask()
            is TasksUiAction.OnTaskClicked ->
                viewModelScope.launch { _effects.send(TasksUiEffect.NavigateToDetail(action.taskId)) }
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

@Composable
fun TasksRoute(
    onOpenTaskDetail: (String) -> Unit,
    viewModel: TasksViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is TasksUiEffect.NavigateToDetail -> onOpenTaskDetail(effect.taskId)
            is TasksUiEffect.ShowMessage -> { /* Trigger host SnackbarState */ }
        }
    }

    TasksScreen(state = state, onAction = viewModel::onAction)
}

@Composable
fun TasksScreen(
    state: TasksUiState,
    onAction: (TasksUiAction) -> Unit,
    modifier: Modifier = Modifier
) {
    // Pure MaterialTheme UI implementation (see android-compose-ui & compose-accessibility skills)
}
```

---

## 3. Jetpack Navigation 3 Standard

> Load `.agents/skills/android-navigation/SKILL.md` whenever defining routes or wiring `NavDisplay`.

1. **Type-Safe `@Serializable` Route Keys**: Define `NavKey` implementations carrying **lightweight primitive IDs only** (never pass domain models or large objects in navigation routes—destination `ViewModel`s observe full data from the local-first SSOT via `UseCase`s).
2. **Modular Entry Contributions**: Each `:feature:<name>:presentation` module exposes an `EntryProviderScope<NavKey>.<feature>Entries(...)` extension registered into `:app`'s root `NavDisplay` + `rememberNavBackStack(...)`.

```kotlin
package com.app.feature.tasks.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.app.feature.tasks.presentation.TasksRoute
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
        TasksRoute(onOpenTaskDetail = onNavigateToDetail)
    }
    entry<TaskDetailNavKey> { key ->
        TaskDetailRoute(taskId = key.taskId, onBack = onBack)
    }
}
```

---

## 4. Strict `MaterialTheme`, `:core:ui` `designsystem` Package & Accessibility Rules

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

## 5. Koin Constructor DSL Module (`:feature:<name>:presentation`)

Load `.agents/skills/android-di-koin/SKILL.md` for full Koin conventions (including `parametersOf(...)` for Navigation 3 route IDs). Bind feature `UseCase`s (`factoryOf`) and `ViewModel`s (`viewModelOf`) here so `:domain` stays 100% free of Koin imports:

```kotlin
package com.app.feature.tasks.presentation.di

import com.app.feature.tasks.domain.CreateTaskUseCase
import com.app.feature.tasks.domain.ObserveTasksUseCase
import com.app.feature.tasks.presentation.TasksViewModel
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

## 6. Presentation TDD & Verification Gate (`RED → GREEN → REFACTOR`)

- Develop `.toUiText()` error mappers, `ViewModel` state transitions, one-off `effects`, and interactive `*Screen` UI flows strictly via **Iterative TDD** (`.agents/skills/android-testing/SKILL.md`):
  1. **`RED`**: Define `UiState`/`UiAction`/`UiEffect` + minimal `ViewModel`/mapper stubs, write initial failing **`GIVEN - WHEN - THEN`** unit tests (`// Given`, `// When`, `// Then` + `` `given ..., when ..., then ...` `` names; `given..._when..._then...` in `androidTest`) using fake `Repository`-backed `UseCase`s, `UnconfinedTestDispatcher`, and `Turbine`, and run `./gradlew :feature:<name>:presentation:testDebugUnitTest` to confirm expected failure.
  2. **`GREEN`**: Implement only the minimal `UseCase`-mediated `ViewModel` and `.toUiText()` logic needed to pass those initial tests.
  3. **`REFACTOR`**: Refactor incrementally (iterating `RED → GREEN → REFACTOR` for remaining UI actions, `SavedStateHandle` recovery, and stateless `*Screen` Robot tests) while keeping tests 100% green.
- **Definition of Done**: Run `./gradlew :feature:<name>:presentation:testDebugUnitTest` and verify `@PreviewLightDark` and `@FontScalePreviews` functions compile cleanly.

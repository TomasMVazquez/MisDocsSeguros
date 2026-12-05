---
name: android-testing
description: >-
  Testing patterns across Onion Architecture modules — pure UseCase tests, ViewModel
  MVI tests with Turbine & UnconfinedTestDispatcher, reactive Local-First Fake
  repositories, Navigation 3 parameters & SavedStateHandle testing, Room/Retrofit
  data tests, Koin verify(), and Compose UI Robot Pattern tests. Trigger on phrases
  like "write a test", "unit test ViewModel", "test UseCase", "test repository",
  "Turbine", "Fake repository", "UnconfinedTestDispatcher", "runTest", "ComposeTestRule",
  or "Robot pattern".
---

# Native Android Testing Standards

## 1. Testing Stack & Philosophy

| Concern | Standard Tooling |
| :--- | :--- |
| Unit test runner | JUnit4 / JUnit5 (`testDebugUnitTest` / `:test`) |
| Assertions | `AssertK` (`assertThat(...)`) or `kotlin.test` |
| `Flow` / `StateFlow` / `Channel` effects | `Turbine` (`.test { awaitItem() }`) |
| Coroutines | `kotlinx-coroutines-test` (`runTest`, `UnconfinedTestDispatcher`) |
| Test doubles | **Handwritten Fakes over Mocks** (in-memory `MutableStateFlow` fakes) |
| DI graph check | `koin-test` (`verify()`) |
| Compose UI & E2E | `ComposeContentTestRule` + **Robot Pattern** |

---

## 2. Reactive Local-First Fake Repositories

Always prefer **in-memory Fakes** over mocking frameworks. Because our Local-First architecture streams reads from Room SSOT as `Flow<T>`, back Fake repositories with a `MutableStateFlow`:

```kotlin
class FakeNoteRepository : NoteRepository {
    private val notesFlow = MutableStateFlow<List<Note>>(emptyList())
    var localErrorToReturn: DataError.Local? = null
    var syncErrorToReturn: DataError? = null

    fun emitNotes(notes: List<Note>) {
        notesFlow.value = notes
    }

    override fun observeNotes(): Flow<List<Note>> = notesFlow

    override suspend fun createNote(title: String): EmptyResult<DataError.Local> {
        localErrorToReturn?.let { return Result.Failure(it) }
        val newNote = Note(id = "id-${notesFlow.value.size + 1}", title = title)
        notesFlow.update { it + newNote }
        return Result.Success(Unit)
    }

    override suspend fun syncPendingNotes(): EmptyResult<DataError> {
        return syncErrorToReturn?.let { Result.Failure(it) } ?: Result.Success(Unit)
    }
}
```

---

## 3. Domain `UseCase` Unit Tests (`:feature:*:domain`)

Test business invariants, validation errors, and repository orchestration in pure JVM tests (`./gradlew :feature:<name>:domain:test`):

```kotlin
class CreateNoteUseCaseTest {

    private val fakeRepository = FakeNoteRepository()
    private val useCase = CreateNoteUseCase(fakeRepository)

    @Test
    fun `blank title returns BlankTitle failure without touching repository`() = runTest {
        val result = useCase("   ")

        assertThat(result).isEqualTo(Result.Failure(CreateNoteError.BlankTitle))
    }

    @Test
    fun `valid trimmed title persists to repository`() = runTest {
        val result = useCase("  Buy milk  ")

        assertThat(result).isEqualTo(Result.Success(Unit))
        fakeRepository.observeNotes().test {
            assertThat(awaitItem().single().title).isEqualTo("Buy milk")
        }
    }
}
```

---

## 4. Presentation `ViewModel` Tests (`:feature:*:presentation`)

> **Architecture Rule**: ViewModels inject **real `UseCase`s backed by `Fake*Repository`**—never pass a `Repository` directly into a `ViewModel`, and never mock `UseCase`s when a Fake repository suffices.

### Main Dispatcher Setup

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class NoteListViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private lateinit var fakeRepository: FakeNoteRepository
    private lateinit var viewModel: NoteListViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeNoteRepository()
        viewModel = NoteListViewModel(
            observeNotesUseCase = ObserveNotesUseCase(fakeRepository),
            createNoteUseCase = CreateNoteUseCase(fakeRepository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
}
```

### Testing `uiState` & One-Time `effects` with Turbine

```kotlin
@Test
fun `emitting notes from local SSOT updates uiState items`() = runTest {
    viewModel.uiState.test {
        assertThat(awaitItem().notes).isEmpty()

        fakeRepository.emitNotes(listOf(Note(id = "1", title = "Offline First")))

        val updated = awaitItem()
        assertThat(updated.notes).hasSize(1)
        assertThat(updated.notes.first().title).isEqualTo("Offline First")
    }
}

@Test
fun `clicking note emits NavigateToDetail effect`() = runTest {
    viewModel.effects.test {
        viewModel.onAction(NoteListUiAction.OnNoteClick("123"))

        assertThat(awaitItem()).isEqualTo(NoteListUiEffect.NavigateToDetail("123"))
    }
}
```

### Navigation 3 Route IDs & `SavedStateHandle` in Tests

Instantiate both directly without mocks:
```kotlin
// Navigation 3 primitive parameter:
val detailVm = NoteDetailViewModel(
    noteId = "note-42",
    observeNoteDetailUseCase = ObserveNoteDetailUseCase(fakeRepository)
)

// Process-death SavedStateHandle restoration:
val savedState = SavedStateHandle(mapOf("draft_title" to "Restored draft"))
val editorVm = NoteEditorViewModel(
    savedStateHandle = savedState,
    saveNoteUseCase = SaveNoteUseCase(fakeRepository)
)
```

---

## 5. Coroutine Dispatcher Injection Rules

1. **`ViewModel`s**: Do **not** inject `AppDispatchers` when only launching on `viewModelScope`—control execution via `Dispatchers.setMain(UnconfinedTestDispatcher())`.
2. **`:data` / Helper Classes Doing Disk, File, or CPU Work**: Inject `AppDispatchers` (`io`, `default`, `main`) and pass `TestAppDispatchers(UnconfinedTestDispatcher())` in unit tests so file/IO tests run deterministically without thread sleeps.

---

## 6. Data Layer & Koin Graph Tests

- **Mappers & Conflict Resolvers**: Pure unit tests asserting `*Dto` ↔ `*Entity` ↔ Domain conversions and `409 Conflict` merge edge cases (especially ensuring unsynced `PENDING_*` rows are never overwritten by pull refreshes).
- **Room DAOs & Outbox Coalescing**: Test `@Transaction` outbox coalescing (`CREATE` + `UPDATE` → `CREATE`; `CREATE` + `DELETE` → removed) using `Room.inMemoryDatabaseBuilder`.
- **Network `safeApiCall`**: Test HTTP status code mapping (`401`, `409`, `429`, `500`), malformed JSON (`SerializationException`), and `IOException` → `DataError.Network.*`.
- **Koin Graph (`:app`)**: Always maintain `KoinGraphVerificationTest` (`verify()`) so missing DI bindings break `./gradlew :app:testDebugUnitTest`.

---

## 7. Stateless Compose UI Tests & Robot Pattern

Test stateless `*Screen` composables wrapped in `AppTheme` (`:core:ui`). Whenever a screen has **3+ UI test cases** or multi-step flows, encapsulate selectors and actions in a **Screen Robot** where every method returns `this`:

```kotlin
class NoteListRobot(private val composeTestRule: ComposeContentTestRule) {

    fun setContent(
        state: NoteListUiState,
        onAction: (NoteListUiAction) -> Unit = {}
    ) = apply {
        composeTestRule.setContent {
            AppTheme {
                NoteListScreen(state = state, onAction = onAction)
            }
        }
    }

    fun assertNoteVisible(title: String) = apply {
        composeTestRule.onNodeWithText(title).assertIsDisplayed()
    }

    fun clickNote(title: String) = apply {
        composeTestRule.onNodeWithText(title).performClick()
    }

    fun assertEmptyStateVisible(emptyTitle: String) = apply {
        composeTestRule.onNodeWithText(emptyTitle).assertIsDisplayed()
    }
}

class NoteListScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val robot by lazy { NoteListRobot(composeTestRule) }

    @Test
    fun clickingNote_dispatchesOnNoteClickAction() {
        var dispatchedAction: NoteListUiAction? = null
        robot
            .setContent(
                state = NoteListUiState(notes = listOf(NoteUi("1", "Sprint Planning", "Nov 29"))),
                onAction = { dispatchedAction = it }
            )
            .assertNoteVisible("Sprint Planning")
            .clickNote("Sprint Planning")

        assertThat(dispatchedAction).isEqualTo(NoteListUiAction.OnNoteClick("1"))
    }
}
```

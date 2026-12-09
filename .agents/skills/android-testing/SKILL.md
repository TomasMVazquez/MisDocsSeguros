---
name: android-testing
description: >-
  Iterative Test-Driven Development (TDD: RED -> GREEN -> REFACTOR) with pragmatic
  behavioral scope, strict GIVEN-WHEN-THEN test structure & naming, Konsist mechanical
  architecture boundary tests, and testing patterns across Onion Architecture modules —
  failing-first UseCase tests, ViewModel MVI tests with Turbine & UnconfinedTestDispatcher,
  reactive Fake repositories, Room/Retrofit data archetype tests, Koin verify(),
  Kotlinx Kover gates, and Compose UI Robot Pattern tests.
  Trigger on phrases like "TDD", "Red Green Refactor", "Given When Then", "Konsist",
  "ArchitectureBoundaryTest", "failing test", "write a test", "unit test ViewModel",
  "test UseCase", "test repository", "Turbine", "Fake repository",
  "UnconfinedTestDispatcher", "runTest", "ComposeTestRule", or "Robot pattern".
---

# Native Android TDD & Testing Standards

## 1. Testing Stack & Philosophy

| Concern | Standard Tooling |
| :--- | :--- |
| Methodology | **Mandatory Iterative TDD (`RED → GREEN → REFACTOR`) on Behavioral Logic** |
| Test structure & naming | **Mandatory `GIVEN - WHEN - THEN`** (`// Given`, `// When`, `// Then` blocks + `given/when/then` naming) |
| Unit test runner | JUnit4 / JUnit5 (`testDebugUnitTest` / `:test`) |
| Assertions | `AssertK` (`assertThat(...)`) or `kotlin.test` |
| `Flow` / `StateFlow` / `Channel` effects | `Turbine` (`.test { awaitItem() }`) |
| Coroutines | `kotlinx-coroutines-test` (`runTest`, `UnconfinedTestDispatcher`) |
| Test doubles | **Handwritten Fakes over Mocks** (in-memory `MutableStateFlow` fakes) |
| DI & Architecture guardrails | `koin-test` (`verify()`) + **`Konsist` (`ArchitectureBoundaryTest` in `:app`)** |
| Coverage gates | **JetBrains Kotlinx Kover** (`./gradlew koverVerify` — **>= 80% in `:domain`**, **>= 70% global**) |
| Compose UI & E2E | `ComposeContentTestRule` + **Robot Pattern** |

---

## 2. Mandatory Iterative TDD Workflow (`RED → GREEN → REFACTOR`)

Every feature slice, refactor, and bugfix across `:domain`, `:data`, and `:presentation` **MUST** be developed incrementally through `RED → GREEN → REFACTOR` cycles — **never** write full production implementations first and retrofit tests afterward.

### The 4-Step Operational Loop

1. **Step 0 — Compile-Ready Contract Skeleton**:
   - Declare only the minimal public types/signatures from the approved `spec.md` (domain models, `Error` types, `Repository` interface, `Fake*Repository`, and a minimal production stub returning an unimplemented initial state or `TODO("TDD RED")`) so the test source set compiles cleanly.
2. **Phase 1 — `RED` (Create Initial Failing Tests in `GIVEN - WHEN - THEN`)**:
   - Write the initial unit tests encoding the core requirement or defect reproduction strictly following the **`GIVEN - WHEN - THEN`** naming and body structure (Section 2.5).
   - **Execute the module test task immediately** and **confirm the new tests FAIL for the expected behavioral assertion or `NotImplementedError`** (a syntax/compilation error does **not** count as `RED`, and a test that passes immediately without production changes means the test is vacuous and must be fixed).
3. **Phase 2 — `GREEN` (Develop Only Enough to Pass Initial Tests)**:
   - Write **strictly the minimum production logic** needed to make those initial failing tests pass (YAGNI / KISS — do not implement extra branches, speculative abstractions, or future tasks ahead of tests).
   - Re-run the module test task and confirm **100% GREEN**.
4. **Phase 3 — `REFACTOR` (Incremental Evolution to Target Goal)**:
   - Clean up duplication (respecting the Rule of Three), naming, immutability, and SOLID boundaries while keeping tests **100% GREEN** after each edit.
   - Add the next incremental failing test (`RED` → `GREEN` → `REFACTOR` micro-cycle) for remaining acceptance criteria, validation invariants, offline/conflict edge cases, and error mappings, progressing step-by-step until the full objective of the initiative/task is met.

### Canonical Kotlin TDD Micro-Cycle Walkthrough (`:domain`)

```kotlin
// 1. Skeleton + RED: Stub compiles, initial tests fail with NotImplementedError / assertion mismatch
class CreateNoteUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(rawTitle: String): EmptyResult<CreateNoteError> =
        TODO("TDD RED: CreateNoteUseCase")
}

// Run `./gradlew :feature:notes:domain:test` -> FAILS (RED confirmed)

// 2. GREEN: Minimal implementation solely to satisfy initial blank-title & persist tests
class CreateNoteUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(rawTitle: String): EmptyResult<CreateNoteError> {
        if (rawTitle.isBlank()) return Result.Failure(CreateNoteError.BlankTitle)
        return repository.createNote(rawTitle)
            .mapError { CreateNoteError.Persistence(it) }
    }
}

// Run `./gradlew :feature:notes:domain:test` -> PASSES (GREEN confirmed)

// 3. REFACTOR (+ next RED -> GREEN micro-cycle for whitespace trimming & max-length invariant):
class CreateNoteUseCase(private val repository: NoteRepository) {
    suspend operator fun invoke(rawTitle: String): EmptyResult<CreateNoteError> {
        val normalized = rawTitle.trim()
        if (normalized.isEmpty()) return Result.Failure(CreateNoteError.BlankTitle)
        if (normalized.length > MAX_TITLE_LENGTH) return Result.Failure(CreateNoteError.TitleTooLong)
        return repository.createNote(normalized)
            .mapError(CreateNoteError::Persistence)
    }

    private companion object {
        const val MAX_TITLE_LENGTH = 120
    }
}
// Run `./gradlew :feature:notes:domain:test` -> PASSES (100% GREEN after refactor)
```

### Layer-by-Layer TDD Application Matrix

| Layer / Scope | Initial `RED` Failing Tests Target | Fast Inner-Loop Command (`RED`/`GREEN`/`REFACTOR`) | Slice Completion Gate |
| :--- | :--- | :--- | :--- |
| **`:domain`** | `UseCase` business rules, validation `Error`s, `Result<D, E>` transformations against `Fake*Repository` | `./gradlew :feature:<name>:domain:test` | `./gradlew :feature:<name>:domain:test koverVerify` (`>= 80%`) |
| **`:data`** | `*Dto`/`*Entity`/Domain mappers, `safeApiCall`/`safeLocalCall` error mappings, Room `@Transaction` `SyncOutboxEntity` coalescing, `409 Conflict` resolvers | `./gradlew :feature:<name>:data:testDebugUnitTest` | `./gradlew :feature:<name>:data:testDebugUnitTest` |
| **`:presentation`** | `mappers/` (`<Feature>Error.toUiText()`, Domain-to-UI transforms), `ViewModel` `uiState` & `effects` transitions (`Turbine` + `Fake*Repository`-backed `UseCase`s), interactive `*Content` Robot tests | `./gradlew :feature:<name>:presentation:testDebugUnitTest` | `./gradlew :feature:<name>:presentation:testDebugUnitTest` |
| **`:app`** | `KoinGraphVerificationTest` (`verify()`) + `ArchitectureBoundaryTest` (`Konsist`) | `./gradlew :app:testDebugUnitTest` | `./gradlew testDebugUnitTest koverVerify` (`>= 70%` global) |
| **`Tier S` Fast-Path** | Single regression/adjustment unit test reproducing the exact behavior | `./gradlew :<module>:testDebugUnitTest` (or `:test`) | Affected module tests |

### 2.4 Pragmatic TDD Scope Boundary (What to TDD vs. What Is Exempt)

Focus `RED → GREEN → REFACTOR` strictly where behavioral defects occur—never waste cycles writing ceremonial unit tests for pure declarations:
- **Mandatory TDD Scope**: `UseCase`s and domain invariants; mappers containing transformation/filtering/default/null-handling logic (including `:presentation` `mappers/`); `safeApiCall` / `safeLocalCall` boundaries; repository logic across all 4 Data Archetypes (`LOCAL_ONLY`, `ONLINE_TRANSACTIONAL`, `CACHED_READ_ONLY`, `OFFLINE_FIRST_OUTBOX`); `SyncOutboxEntity` coalescing & `409 Conflict` resolvers; `.toUiText()` error mappers; `ViewModel` `uiState`, `onAction`, `effects`, and `SavedStateHandle` flows; and interactive Compose `*Content` behaviors (via Robot tests).
- **Exempt from Isolated Unit Tests**: Pure data containers (`data class`, `enum class`, `sealed interface` markers, `@Serializable` `NavKey` keys), trivial 1-to-1 field copies with zero branching, Koin `module { ... }` wiring blocks (verified mechanically once by `KoinGraphVerificationTest`), Gradle build scripts, and static `MaterialTheme` color/typography tokens (excluded from Kover).

### 2.5 Mandatory `GIVEN - WHEN - THEN` Test Structure & Naming

Every `@Test` method across all modules **MUST** follow `GIVEN - WHEN - THEN` in **both** its method name and its body sections:

1. **Explicit Body Blocks (`// Given`, `// When`, `// Then`)**:
   - **`// Given`**: Establish preconditions, input arguments, `Fake*Repository` state, `SavedStateHandle`, or initial `Turbine` / Compose `Screen` setup. *(Always include `// Given` explicitly, even when declaring a single input variable or confirming baseline state from `setUp()`.)*
   - **`// When`**: Trigger **one** focal action under test (`useCase(...)`, `viewModel.onAction(...)`, `fakeRepository.emit*(...)`, `safeApiCall(...)`, `robot.click*(...)`). Avoid mixing multiple unrelated `When` actions in a single test.
   - **`// Then`**: Assert the expected `Result<D, E>`, emitted `UiState` / `UiEffect`, persistence state, or Compose UI semantics.
2. **Naming Convention (`minSdk = 26` DEX-Safe Rule)**:
   - **JVM Unit Tests (`src/test/` in `:domain`, `:data`, `:presentation`, `:app`)**: Use backtick natural-language names:
     - ``fun `given <precondition>, when <action>, then <expected outcome>`()``
   - **Android Instrumented / Compose UI Tests (`src/androidTest/`)**: Because `minSdk = 26` (Android 8.0–9.0 ART/DEX rejects spaces inside method names prior to API 30), **NEVER** use spaces in `src/androidTest/` function names; use underscore-delimited camelCase:
     - `fun given<Precondition>_when<Action>_then<ExpectedOutcome>()`

---

## 3. Reactive Local-First Fake Repositories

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

## 4. Domain `UseCase` Unit Tests (`:feature:*:domain`)

Test business invariants, validation errors, and repository orchestration in pure JVM tests (`./gradlew :feature:<name>:domain:test`):

```kotlin
class CreateNoteUseCaseTest {

    private val fakeRepository = FakeNoteRepository()
    private val useCase = CreateNoteUseCase(fakeRepository)

    @Test
    fun `given blank title, when invoke is called, then returns BlankTitle failure without touching repository`() = runTest {
        // Given
        val blankTitle = "   "

        // When
        val result = useCase(blankTitle)

        // Then
        assertThat(result).isEqualTo(Result.Failure(CreateNoteError.BlankTitle))
        fakeRepository.observeNotes().test {
            assertThat(awaitItem()).isEmpty()
        }
    }

    @Test
    fun `given valid padded title, when invoke is called, then trims title and persists to repository`() = runTest {
        // Given
        val rawTitle = "  Buy milk  "

        // When
        val result = useCase(rawTitle)

        // Then
        assertThat(result).isEqualTo(Result.Success(Unit))
        fakeRepository.observeNotes().test {
            assertThat(awaitItem().single().title).isEqualTo("Buy milk")
        }
    }
}
```

---

## 5. Presentation `ViewModel` Tests (`:feature:*:presentation`)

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

### Testing `uiState` & One-Time `effects` with Turbine (`GIVEN - WHEN - THEN`)

Inside `Turbine`'s `.test { ... }` block, consume initial subscription state under `// Given`, trigger the emission/action under `// When`, and assert emitted items under `// Then`:

```kotlin
@Test
fun `given active uiState subscription, when local SSOT emits notes, then updates uiState items`() = runTest {
    viewModel.uiState.test {
        // Given
        assertThat(awaitItem().notes).isEmpty()
        val storedNotes = listOf(Note(id = "1", title = "Offline First"))

        // When
        fakeRepository.emitNotes(storedNotes)

        // Then
        val updated = awaitItem()
        assertThat(updated.notes).hasSize(1)
        assertThat(updated.notes.first().title).isEqualTo("Offline First")
    }
}

@Test
fun `given note list screen, when note is clicked, then emits Navigate effect with OnNoteDetailClick`() = runTest {
    viewModel.effects.test {
        // Given
        val action = NoteListUiAction.OnNoteClick("123")

        // When
        viewModel.onAction(action)

        // Then
        assertThat(awaitItem()).isEqualTo(
            NoteListUiEffect.Navigate(OnNoteListNavigation.OnNoteDetailClick("123"))
        )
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

## 6. Coroutine Dispatcher Injection Rules

1. **`ViewModel`s**: Do **not** inject `AppDispatchers` when only launching on `viewModelScope`—control execution via `Dispatchers.setMain(UnconfinedTestDispatcher())`.
2. **`:data` / Helper Classes Doing Disk, File, or CPU Work**: Inject `AppDispatchers` (`io`, `default`, `main`) and pass `TestAppDispatchers(UnconfinedTestDispatcher())` in unit tests so file/IO tests run deterministically without thread sleeps.

---

## 7. Data Archetype Tests & `:app` Mechanical Guardrails (`Koin` + `Konsist`)

### Data Tests Tailored by Data Archetype
- **`LOCAL_ONLY`**: Room DAO / DataStore / File Storage tests + `safeLocalCall` error mappings (`SQLiteFullException`, `SecurityException`).
- **`ONLINE_TRANSACTIONAL`**: `safeApiCall` HTTP/timeout/serialization error mappings + `*Dto.toDomain()` transformation tests (zero Room/Outbox tests).
- **`CACHED_READ_ONLY`**: Local SSOT `Flow` emission tests + pull-refresh `safeApiCall` → Room upsert tests.
- **`OFFLINE_FIRST_OUTBOX`**: `@Transaction` `SyncOutboxEntity` coalescing (`CREATE` + `UPDATE` → `CREATE`; `CREATE` + `DELETE` → removed) via `Room.inMemoryDatabaseBuilder`, plus `409 Conflict` merge resolvers ensuring unsynced `PENDING_*` rows are never overwritten on pull.

### Mechanical Architecture Enforcement in `:app` (`Koin` + `Konsist`)
Alongside `KoinGraphVerificationTest` (`verify()`), every project maintains `ArchitectureBoundaryTest` in `:app/src/test/` using **`Konsist`** (`testImplementation(libs.konsist)`) so Onion violations fail `./gradlew :app:testDebugUnitTest` mechanically rather than relying solely on prompt obedience:

```kotlin
package com.app.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

class ArchitectureBoundaryTest {

    @Test
    fun `given domain packages, when imports are inspected, then zero android or framework libraries are imported`() {
        // Given
        val domainFiles = Konsist.scopeFromProduction().files.withPackage("..domain..")

        // When / Then
        domainFiles.assertFalse { file ->
            file.hasImport {
                it.hasNameStartingWith("android.") ||
                    it.hasNameStartingWith("androidx.") ||
                    it.hasNameStartingWith("org.koin.") ||
                    it.hasNameStartingWith("retrofit2.") ||
                    it.hasNameStartingWith("okhttp3.")
            }
        }
    }

    @Test
    fun `given presentation packages, when imports are inspected, then zero data layer packages are imported`() {
        // Given
        val presentationFiles = Konsist.scopeFromProduction().files.withPackage("..presentation..")

        // When / Then
        presentationFiles.assertFalse { file ->
            file.hasImport { it.hasNameContaining(".data.") }
        }
    }

    @Test
    fun `given ViewModels, when constructor parameters are inspected, then zero Repository interfaces are injected directly`() {
        // Given
        val viewModels = Konsist.scopeFromProduction().classes().withNameEndingWith("ViewModel")

        // When / Then
        viewModels.assertTrue { clazz ->
            clazz.constructors.all { constructor ->
                constructor.parameters.none { param -> param.type.name.endsWith("Repository") }
            }
        }
    }

    @Test
    fun `given feature presentation files, when text is inspected, then zero hardcoded hex Color literals exist`() {
        // Given
        val featurePresentationFiles = Konsist.scopeFromProduction()
            .files
            .withPackage("..feature..presentation..")

        // When / Then
        featurePresentationFiles.assertFalse { file ->
            file.text.contains("Color(0x")
        }
    }
}
```

---

## 8. Stateless Compose UI Tests & Robot Pattern

Test stateless `*Content` composables wrapped in `AppTheme` (`:core:ui`). Whenever a screen has **3+ UI test cases** or multi-step flows, encapsulate selectors and actions in a **Screen Robot** where every method returns `this`:

```kotlin
class NoteListRobot(private val composeTestRule: ComposeContentTestRule) {

    fun setContent(
        state: NoteListUiState,
        onAction: (NoteListUiAction) -> Unit = {}
    ) = apply {
        composeTestRule.setContent {
            AppTheme {
                NoteListContent(state = state, onAction = onAction)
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

class NoteListContentTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val robot by lazy { NoteListRobot(composeTestRule) }

    @Test
    fun givenNotesRendered_whenNoteClicked_thenDispatchesOnNoteClickAction() {
        // Given
        var dispatchedAction: NoteListUiAction? = null
        val initialState = NoteListUiState(
            notes = listOf(NoteUi("1", "Sprint Planning", "Nov 29"))
        )
        robot
            .setContent(
                state = initialState,
                onAction = { dispatchedAction = it }
            )
            .assertNoteVisible("Sprint Planning")

        // When
        robot.clickNote("Sprint Planning")

        // Then
        assertThat(dispatchedAction).isEqualTo(NoteListUiAction.OnNoteClick("1"))
    }
}
```

---

## 9. Mandatory Code Coverage Gates (`Kotlinx Kover`)

Every Pull Request and release pipeline enforces minimum coverage via **JetBrains Kover** (`./gradlew testDebugUnitTest koverVerify`):
- **`:domain` modules (`:core:domain`, `:feature:*:domain`)**: **`>= 80%`** line coverage (configured in `convention.kotlin.domain`, alongside `tasks.register("testDebugUnitTest") { dependsOn("test") }` so pure JVM `:domain` tests always execute).
- **Global aggregated project coverage**: **`>= 70%`** line coverage across `:domain`, `:data`, and `:presentation` ViewModels (excluding autogenerated Room `*_Impl*`, `*ComposableSingletons*`, `*BuildConfig*`, `*.di.*`, `*.navigation.*`, `*.designsystem.*`, and `@Composable` / `@Preview` UI functions).


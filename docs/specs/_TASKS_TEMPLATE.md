# Implementation Tasks: <Feature Name>

- **Spec**: `docs/specs/<feature-slug>/spec.md`
- **Execution Order**: Strict Bottom-Up Onion (`Slice 1` → `Slice 2 & 3` → `Slice 4`)
- **Methodology**: **Mandatory Iterative TDD (`RED → GREEN → REFACTOR`)** with **`GIVEN - WHEN - THEN`** test structure & naming per slice (`.agents/skills/android-testing/SKILL.md`)

---

## Pre-Flight Gate
- [ ] `spec.md` status is `APPROVED` by developer.
- [ ] Any YELLOW-zone items (new modules, dependencies, Room schema bumps, manifest permissions) are explicitly approved.

---

## Slice 1: `:feature:<name>:domain` (Must Complete First — `RED → GREEN → REFACTOR`)
> **Mandatory Context & Skills**: Read `feature/<name>/domain/AGENTS.md`, `.agents/skills/android-error-handling/SKILL.md`, and `.agents/skills/android-testing/SKILL.md` (zero `android.*`, Koin, Room, or Retrofit imports).

- [ ] **Skeleton**: Define domain models, feature `Error` sealed interfaces, `<Feature>Repository` interface, `Fake<Feature>Repository`, and compile-ready `<Verb><Noun>UseCase` stubs (`TODO("TDD RED")`).
- [ ] **`RED` (Initial Failing Tests)**: Write initial `GIVEN - WHEN - THEN` unit tests (`// Given`, `// When`, `// Then`) for `UseCase` behaviors and domain invariants; run `./gradlew :feature:<name>:domain:test` and confirm expected failures.
- [ ] **`GREEN` (Minimal Pass)**: Implement only the minimal `UseCase` and domain validation logic required to make those initial tests pass.
- [ ] **`REFACTOR` (Incremental Evolution)**: Refactor step-by-step (iterating `RED → GREEN → REFACTOR` micro-cycles for remaining invariants and edge cases) until the full `:domain` spec objective passes cleanly.
- [ ] **Verify & Commit**: `./gradlew :feature:<name>:domain:test` passes 100% (meeting `>= 80%` `:domain` Kover coverage); create atomic local `git commit`.

---

## Slice 2: `:feature:<name>:data` *(Omit Entire Slice When `Feature Footprint` Is `UI_ONLY`; Can Run Parallel to Slice 3 After Slice 1 — `RED → GREEN → REFACTOR`)*
> **Mandatory Context & Skills**: Read `feature/<name>/data/AGENTS.md`, `build-logic/AGENTS.md` (opt-in `room` / `datastore` / `remote` / `work` plugins), `.agents/skills/android-error-handling/SKILL.md`, `.agents/skills/android-di-koin/SKILL.md`, `.agents/skills/android-testing/SKILL.md`, and *(if `OFFLINE_FIRST_OUTBOX`)* `.agents/skills/local-first-sync/SKILL.md`.

- [ ] **Skeleton (Scoped to Approved Data Archetype & Opt-In Plugins)**: Apply `convention.android.feature.data` plus only the archetype's opt-in plugins (`room` / `datastore` / `remote` / `work`) and define only its required adapters (`LOCAL_ONLY`: Room/DataStore/Files; `ONLINE_TRANSACTIONAL`: `@Serializable` `*Dto`s + `Retrofit` API [+ encrypted DataStore only for tokens]; `CACHED_READ_ONLY`: local SSOT + `Retrofit` API; `OFFLINE_FIRST_OUTBOX`: Room + `Retrofit` + `SyncOutboxEntity` + `<Feature>SyncWorker`) and compile-ready mapper / repository stubs.
- [ ] **`RED` (Initial Failing Tests)**: Write initial `GIVEN - WHEN - THEN` unit/DAO tests (`// Given`, `// When`, `// Then`) covering active mappers, `safeApiCall`/`safeLocalCall` error mappings, and *(only if `OFFLINE_FIRST_OUTBOX`)* transactional `SyncOutboxEntity` writes/coalescing + `409 Conflict` resolution; run `./gradlew :feature:<name>:data:testDebugUnitTest` and confirm expected failures.
- [ ] **`GREEN` (Minimal Pass)**: Implement only the minimal mapper, repository, and *(if `OFFLINE_FIRST_OUTBOX`)* `<Feature>SyncWorker` / conflict-resolver logic required to pass the initial tests.
- [ ] **`REFACTOR` (Incremental Evolution & DI)**: Refactor incrementally (iterating `RED → GREEN → REFACTOR` for remaining edge cases) and expose `<feature>DataModule` using Koin Constructor DSL (`singleOf`, plus `workerOf` only if `OFFLINE_FIRST_OUTBOX`).
- [ ] **Verify & Commit**: `./gradlew :feature:<name>:data:testDebugUnitTest` passes 100%; create atomic local `git commit`.

---

## Slice 3: `:feature:<name>:presentation` (Can Run Parallel to Slice 2 After Slice 1 — `RED → GREEN → REFACTOR`)
> **Mandatory Context & Skills**: Read `feature/<name>/presentation/AGENTS.md`, `.agents/skills/android-presentation-mvi/SKILL.md`, `.agents/skills/android-compose-ui/SKILL.md`, `.agents/skills/compose-accessibility/SKILL.md`, `.agents/skills/android-navigation/SKILL.md`, `.agents/skills/android-di-koin/SKILL.md`, and `.agents/skills/android-testing/SKILL.md` (ViewModels inject `UseCase`s ONLY; `MaterialTheme` tokens ONLY).

- [ ] **Skeleton**: Define `interactions/` (`@Immutable <Screen>UiState`, `sealed interface <Screen>UiAction`, `sealed interface <Screen>UiEffect`, `sealed class On<Screen>Navigation`) and compile-ready `mappers/` (`toUiModel()`, `<Feature>Error.toUiText()`) & `<Screen>ViewModel` stubs.
- [ ] **`RED` (Initial Failing Tests)**: Write initial `GIVEN - WHEN - THEN` unit tests (`// Given`, `// When`, `// Then`, using `Turbine` and `Fake<Feature>Repository`-backed `UseCase`s) for `ViewModel` state emissions, `onAction` transitions, one-off `effects`, and `mappers/` (`.toUiModel()`, `.toUiText()`); run `./gradlew :feature:<name>:presentation:testDebugUnitTest` and confirm expected failures.
- [ ] **`GREEN` (Minimal Pass)**: Implement only the minimal `<Screen>ViewModel` (injecting `UseCase`s only) and `mappers/` logic needed to pass those initial tests.
- [ ] **`REFACTOR` (Incremental Evolution, UI & DI)**: Refactor `ViewModel` incrementally to full spec behavior (`SavedStateHandle`, edge cases), implement **1 `@Composable` per file** — stateless `<Screen>Content.kt` (`MaterialTheme` tokens + `1.5x+` a11y + `@PreviewLightDark` & `@FontScalePreviews` + Robot UI tests where applicable), sub-composables in `components/*.kt`, `<Screen>State.kt` (`remember<Screen>State()` when UI controllers exist), and stateful `<Screen>Screen.kt` (`onNavigation: (On<Screen>Navigation) -> Unit`, `screenState: <Screen>State = remember<Screen>State()`) — plus Navigation 3 `@Serializable` `NavKey`s + `EntryProviderScope<NavKey>.<feature>Entries(...)`, and expose `<feature>PresentationModule` (`factoryOf`, `viewModelOf`).
- [ ] **Verify & Commit**: `./gradlew :feature:<name>:presentation:testDebugUnitTest` passes 100%; create atomic local `git commit`.

---

## Slice 4: `:app` Wiring & Reviewer QA Sign-Off
> **Mandatory Context & Skills**: Read `.agents/skills/android-di-koin/SKILL.md`, `.agents/skills/android-navigation/SKILL.md`, `.agents/skills/android-testing/SKILL.md`, and `.agents/skills/multi-agent-workflow/SKILL.md`.

- [ ] Register `<feature>DataModule` and `<feature>PresentationModule` in `:app` Koin configuration.
- [ ] Register `<feature>Entries(...)` in `:app` root Navigation 3 `NavDisplay`.
- [ ] Run `:app` `KoinGraphVerificationTest` (`verify()`), `:app` `ArchitectureBoundaryTest` (`Konsist`), full unit test suite, and Kover coverage gates (**>= 80% `:domain` / >= 70% global**): `./gradlew testDebugUnitTest koverVerify`.
- [ ] Complete Reviewer / QA 9-gate audit (including TDD discipline, `GIVEN-WHEN-THEN` structure, & coverage in `.agents/skills/multi-agent-workflow/SKILL.md`).
- [ ] Update `docs/context/PROJECT_STATE.md`, mark `spec.md` as `IMPLEMENTED`, and create final atomic local `git commit`.

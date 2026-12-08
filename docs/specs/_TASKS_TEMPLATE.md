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

## Slice 2: `:feature:<name>:data` (Can Run Parallel to Slice 3 After Slice 1 — `RED → GREEN → REFACTOR`)
> **Mandatory Context & Skills**: Read `feature/<name>/data/AGENTS.md`, `.agents/skills/local-first-sync/SKILL.md`, `.agents/skills/android-error-handling/SKILL.md`, `.agents/skills/android-di-koin/SKILL.md`, and `.agents/skills/android-testing/SKILL.md`.

- [ ] **Skeleton**: Define Room `@Entity` + `@Dao` (`exportSchema = true`), DataStore/File adapters, `@Serializable` network `*Dto`s + `Retrofit` API interface, and compile-ready mapper / `OfflineFirst<Feature>Repository` / `<Feature>SyncWorker` stubs.
- [ ] **`RED` (Initial Failing Tests)**: Write initial `GIVEN - WHEN - THEN` unit/DAO tests (`// Given`, `// When`, `// Then`) for mappers (`*Dto` ↔ `*Entity` ↔ Domain), `safeApiCall`/`safeLocalCall` error mappings, transactional `SyncOutboxEntity` writes/coalescing, and `409 Conflict` resolution; run `./gradlew :feature:<name>:data:testDebugUnitTest` and confirm expected failures.
- [ ] **`GREEN` (Minimal Pass)**: Implement only the minimal mapper, `OfflineFirst<Feature>Repository`, `<Feature>SyncWorker`, and conflict-resolver logic required to pass the initial tests.
- [ ] **`REFACTOR` (Incremental Evolution & DI)**: Refactor incrementally (iterating `RED → GREEN → REFACTOR` for remaining offline/sync/error edge cases) and expose `<feature>DataModule` using Koin Constructor DSL (`singleOf`, `workerOf`).
- [ ] **Verify & Commit**: `./gradlew :feature:<name>:data:testDebugUnitTest` passes 100%; create atomic local `git commit`.

---

## Slice 3: `:feature:<name>:presentation` (Can Run Parallel to Slice 2 After Slice 1 — `RED → GREEN → REFACTOR`)
> **Mandatory Context & Skills**: Read `feature/<name>/presentation/AGENTS.md`, `.agents/skills/android-presentation-mvi/SKILL.md`, `.agents/skills/android-compose-ui/SKILL.md`, `.agents/skills/compose-accessibility/SKILL.md`, `.agents/skills/android-navigation/SKILL.md`, `.agents/skills/android-di-koin/SKILL.md`, and `.agents/skills/android-testing/SKILL.md` (ViewModels inject `UseCase`s ONLY; `MaterialTheme` tokens ONLY).

- [ ] **Skeleton**: Define `@Immutable <Feature>UiState`, `sealed interface <Feature>UiAction`, `sealed interface <Feature>UiEffect`, and compile-ready `<Feature>Error.toUiText()` / `<Feature>ViewModel` stubs.
- [ ] **`RED` (Initial Failing Tests)**: Write initial `GIVEN - WHEN - THEN` unit tests (`// Given`, `// When`, `// Then`, using `Turbine` and `Fake<Feature>Repository`-backed `UseCase`s) for `ViewModel` state emissions, `onAction` transitions, one-off `effects`, and `.toUiText()` error mappings; run `./gradlew :feature:<name>:presentation:testDebugUnitTest` and confirm expected failures.
- [ ] **`GREEN` (Minimal Pass)**: Implement only the minimal `<Feature>ViewModel` (injecting `UseCase`s only) and `<Feature>Error.toUiText()` logic needed to pass those initial tests.
- [ ] **`REFACTOR` (Incremental Evolution, UI & DI)**: Refactor `ViewModel` incrementally to full spec behavior (`SavedStateHandle`, edge cases), implement stateless `<Feature>Screen` (`MaterialTheme` tokens + `1.5x+` a11y + `@PreviewLightDark` & `@FontScalePreviews` + Robot UI tests where applicable) and stateful `<Feature>Route`, define Navigation 3 `@Serializable` `NavKey`s + `EntryProviderScope<NavKey>.<feature>Entries(...)`, and expose `<feature>PresentationModule` (`factoryOf`, `viewModelOf`).
- [ ] **Verify & Commit**: `./gradlew :feature:<name>:presentation:testDebugUnitTest` passes 100%; create atomic local `git commit`.

---

## Slice 4: `:app` Wiring & Reviewer QA Sign-Off
> **Mandatory Context & Skills**: Read `.agents/skills/android-di-koin/SKILL.md`, `.agents/skills/android-navigation/SKILL.md`, `.agents/skills/android-testing/SKILL.md`, and `.agents/skills/multi-agent-workflow/SKILL.md`.

- [ ] Register `<feature>DataModule` and `<feature>PresentationModule` in `:app` Koin configuration.
- [ ] Register `<feature>Entries(...)` in `:app` root Navigation 3 `NavDisplay`.
- [ ] Run `:app` Koin `verify()` test, full unit test suite, and Kover coverage gates (**>= 80% `:domain` / >= 70% global**): `./gradlew testDebugUnitTest koverVerify`.
- [ ] Complete Reviewer / QA 9-gate audit (including TDD discipline, `GIVEN-WHEN-THEN` structure, & coverage in `.agents/skills/multi-agent-workflow/SKILL.md`).
- [ ] Update `docs/context/PROJECT_STATE.md`, mark `spec.md` as `IMPLEMENTED`, and create final atomic local `git commit`.

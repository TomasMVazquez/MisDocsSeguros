# Implementation Tasks: <Feature Name>

- **Spec**: `docs/specs/<feature-slug>/spec.md`
- **Execution Order**: Strict Bottom-Up Onion (`Slice 1` → `Slice 2 & 3` → `Slice 4`)

---

## Pre-Flight Gate
- [ ] `spec.md` status is `APPROVED` by developer.
- [ ] Any YELLOW-zone items (new modules, dependencies, Room schema bumps, manifest permissions) are explicitly approved.

---

## Slice 1: `:feature:<name>:domain` (Must Complete First)
> Rules: Read `feature/<name>/domain/AGENTS.md` (zero `android.*`, Koin, Room, or Retrofit imports).

- [ ] Create/update domain models and feature `Error` sealed interfaces.
- [ ] Define/update `<Feature>Repository` interface.
- [ ] Implement mandatory `<Verb><Noun>UseCase` classes (`operator fun invoke`).
- [ ] Create Fake `<Feature>Repository` and write unit tests for all `UseCase`s and business invariants.
- [ ] **Verify**: `./gradlew :feature:<name>:domain:test` passes 100%.

---

## Slice 2: `:feature:<name>:data` (Can Run Parallel to Slice 3 After Slice 1)
> Rules: Read `feature/<name>/data/AGENTS.md` and `.agents/skills/local-first-sync/SKILL.md`.

- [ ] Define Room `@Entity` + `@Dao` (with `exportSchema = true`) and/or DataStore / File Storage adapters.
- [ ] Define `@Serializable` network `*Dto` models and `Retrofit` API interface.
- [ ] Write pure mapper extensions (`*Dto.toEntity()`, `*Entity.toDomain()`).
- [ ] Implement `internal class OfflineFirst<Feature>Repository` using `safeApiCall` / `safeLocalCall` and transactional `SyncOutboxEntity` writes.
- [ ] Implement `<Feature>SyncWorker` (`CoroutineWorker`) and `409 Conflict` resolver.
- [ ] Expose `<feature>DataModule` using Koin Constructor DSL (`singleOf`, `workerOf`).
- [ ] Write mapper, repository, error-mapping, and sync/conflict unit tests.
- [ ] **Verify**: `./gradlew :feature:<name>:data:testDebugUnitTest` passes 100%.

---

## Slice 3: `:feature:<name>:presentation` (Can Run Parallel to Slice 2 After Slice 1)
> Rules: Read `feature/<name>/presentation/AGENTS.md` (ViewModels inject `UseCase`s ONLY; `MaterialTheme` tokens ONLY).

- [ ] Define `@Immutable <Feature>UiState`, `sealed interface <Feature>UiAction`, and `sealed interface <Feature>UiEffect`.
- [ ] Implement `<Feature>Error.toUiText()` mapping to string resources (`R.string.*`).
- [ ] Implement `<Feature>ViewModel` injecting `UseCase`s only.
- [ ] Implement stateless `<Feature>Screen` using `MaterialTheme` tokens + `@PreviewLightDark` previews (`Content`, `Loading`, `Empty`, `Error`).
- [ ] Implement stateful `<Feature>Route` using `collectAsStateWithLifecycle()` and `koinViewModel()`.
- [ ] Define Navigation 3 `@Serializable` `NavKey`s and `EntryProviderScope<NavKey>.<feature>Entries(...)`.
- [ ] Expose `<feature>PresentationModule` using Koin Constructor DSL (`factoryOf` for UseCases, `viewModelOf` for ViewModels).
- [ ] Write `ViewModel` unit tests covering state emissions and one-off effects.
- [ ] **Verify**: `./gradlew :feature:<name>:presentation:testDebugUnitTest` passes 100%.

---

## Slice 4: `:app` Wiring & Reviewer QA Sign-Off

- [ ] Register `<feature>DataModule` and `<feature>PresentationModule` in `:app` Koin configuration.
- [ ] Register `<feature>Entries(...)` in `:app` root Navigation 3 `NavDisplay`.
- [ ] Run `:app` Koin `verify()` test and full unit test suite: `./gradlew testDebugUnitTest`.
- [ ] Complete Reviewer / QA gate audit (all gates in `.agents/skills/multi-agent-workflow/SKILL.md`).
- [ ] Update `docs/context/PROJECT_STATE.md` and mark `spec.md` as `IMPLEMENTED`.

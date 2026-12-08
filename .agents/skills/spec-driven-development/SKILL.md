---
name: spec-driven-development
description: >-
  Executes Pragmatic Spec-Driven Development (SDD) with mandatory Iterative TDD
  (RED -> GREEN -> REFACTOR) for Android features, refactors, and bugfixes—from
  cold-start context loading and spec drafting to bottom-up Onion TDD slices,
  verification, and project state updates.
---

# Pragmatic Spec-Driven Development (SDD) & Iterative TDD Playbook

Use this skill whenever starting a new feature, refactoring across modules, altering schemas/sync/navigation, or triaging whether a change qualifies for the Lightweight Fast-Path.

---

## Step 0: Triage — Full SDD vs. Lightweight Fast-Path

Check **all four** Fast-Path conditions before writing code:
1. Touches **1 module only**.
2. Modifies **fewer than 30 lines** of production code.
3. Introduces **zero** changes to `:domain` contracts, Room schemas, `libs.versions.toml`, or Navigation 3 keys.
4. Behavior is an unambiguous bugfix or minor UI/copy adjustment.

- If **ALL 4 are true** → Execute **Fast-Path (`RED → GREEN → REFACTOR`)**:
  1. Create and switch from `develop` to a dedicated local branch (`git switch -c fix/<slug>`) without asking for approval.
  2. Read module `AGENTS.md` and `.agents/skills/android-testing/SKILL.md`.
  3. **`RED`**: Write or update a `GIVEN - WHEN - THEN` unit test (`// Given`, `// When`, `// Then`) reproducing the defect, run `./gradlew :<module>:testDebugUnitTest` (or `:test` for `:domain`), and confirm the test fails for the expected reason.
  4. **`GREEN`**: Apply strictly the minimal production fix (KISS / YAGNI) required to make that failing test pass, and re-run the module tests to confirm green.
  5. **`REFACTOR`**: Clean up structure/naming incrementally while keeping module tests 100% green, commit locally on the `fix/<slug>` branch without asking for approval, and report results (ask approval before any `git push`, `git merge`, or `git rebase`).
- If **ANY condition is false** → Execute **Full SDD (Steps 1–5 below)**.

---

## Step 1: Branch Creation & Cold-Start Context Load

0. Create and switch from `develop` to a dedicated local git branch (`git switch -c feat/<feature-slug>` or `refactor/<slug>`) **autonomously without asking for approval**. Perform atomic local `git commit`s throughout Steps 2–5 without asking for approval, and always request explicit approval before `git push`, `git merge` (into `develop`), or `git rebase`.
1. Read `docs/context/PROJECT_STATE.md` to understand existing modules, active specs, and cross-cutting constraints.
2. Check `docs/adr/` for relevant prior architectural decisions.
3. Inspect existing `:domain` contracts in related modules so you reuse established domain concepts instead of duplicating them.

---

## Step 2: Draft `spec.md` & Pause for Approval

1. Create `docs/specs/<feature-slug>/spec.md` from `docs/specs/_SPEC_TEMPLATE.md`.
2. Make every architectural contract explicit in the spec:
   - **Domain Models, Errors & Mandatory `UseCase`s** (`<Verb><Noun>UseCase` signatures).
   - **Local-First Storage & Sync Strategy** (Room tables/indices vs. DataStore vs. File Storage, Outbox triggers, and `409 Conflict` resolution policy).
   - **MVI-Lite Presentation Contract** (`UiState` fields, `UiAction` intents, `UiEffect` one-off events, Navigation 3 `NavKey`s).
   - **YELLOW-Zone Approvals Needed** (any new dependencies, manifest permissions, or Room schema migrations).
   - **Explicit Non-Goals (YAGNI)** so agents do not overbuild.
3. **STOP and request developer approval** on `spec.md`. Do not write test or production code until approved.

---

## Step 3: Generate Bottom-Up `tasks.md` (Structured for `RED → GREEN → REFACTOR`)

Once `spec.md` is approved, create `docs/specs/<feature-slug>/tasks.md` from `docs/specs/_TASKS_TEMPLATE.md`, strictly ordered from innermost Onion ring outward with explicit `RED → GREEN → REFACTOR` checkpoints per slice:
1. **Slice 1 — `:domain`**: Domain models, `Error` types, `Repository` interface, `Fake*Repository` + `UseCase` stubs → **`RED` failing `UseCase`/invariant tests** → **`GREEN` minimal `UseCase` logic** → **`REFACTOR` incremental evolution to full `:domain` spec**.
2. **Slice 2 — `:data`**: Room `@Entity` + DAO, `@Serializable` `*Dto`s + Retrofit API, mapper/repository/worker stubs → **`RED` failing mapper, `safeApiCall`, Outbox, and conflict tests** → **`GREEN` minimal `OfflineFirstRepository` & `SyncWorker` logic** → **`REFACTOR` incremental refinement + Koin data module**.
3. **Slice 3 — `:presentation`**: `UiState`/`UiAction`/`UiEffect` + `ViewModel`/mapper stubs → **`RED` failing `ViewModel` (`Turbine`) & `.toUiText()` tests** → **`GREEN` minimal `UseCase`-only `ViewModel` logic** → **`REFACTOR` incremental refinement + stateless Compose `Screen` (`MaterialTheme` + a11y + previews/Robot tests), `Route`, Navigation 3 entries & Koin presentation module**.
4. **Slice 4 — `:app` Wiring & End-to-End Verification**: Register Koin modules, wire Navigation 3 entries in `NavDisplay`, run `:app` `KoinGraphVerificationTest` (`verify()`), full unit test suite, and `koverVerify` (`>= 80%` `:domain` / `>= 70%` global).

---

## Step 4: Incremental TDD Execution & Self-Verification (`RED → GREEN → REFACTOR`)

For each task slice, follow `.agents/skills/android-testing/SKILL.md` strictly:
1. Read the target module's `AGENTS.md` and all mandatory skills listed for that slice in `tasks.md`.
2. **Skeleton**: Create minimal compile-ready contracts/stubs (`TODO("TDD RED")`) and `Fake` collaborators so tests compile without premature implementation.
3. **`RED` (Initial Failing Tests)**: Write initial `GIVEN - WHEN - THEN` unit tests (`// Given`, `// When`, `// Then` blocks + `given/when/then` naming) derived from `spec.md` acceptance criteria, execute the module's Gradle test command immediately, and **confirm they fail for the expected behavioral reason**:
   - Domain: `./gradlew :feature:<name>:domain:test`
   - Data: `./gradlew :feature:<name>:data:testDebugUnitTest`
   - Presentation: `./gradlew :feature:<name>:presentation:testDebugUnitTest`
   - App / Graph: `./gradlew :app:testDebugUnitTest`
4. **`GREEN` (Minimal Pass)**: Write **only** the minimal code required to make those initial tests pass; re-run the Gradle test command to confirm **100% GREEN**.
5. **`REFACTOR` (Incremental Evolution to Slice Goal)**: Refactor step-by-step and repeat incremental `RED → GREEN → REFACTOR` micro-cycles for remaining invariants, offline/conflict edge cases, and error mappings until the entire slice objective is achieved with 100% passing tests (and `koverVerify` passing at slice/feature boundaries).
6. Mark completed checkboxes `[x]` in `tasks.md` and create an atomic local `git commit` for the verified slice.
7. If an unforeseen blocker requires changing `spec.md`, **pause and confirm** with the developer before diverging.

---

## Step 5: Closeout & Living Context Sync

1. Update `docs/context/PROJECT_STATE.md` (move feature from *Active* to *Completed*, register new modules, note any follow-up debt).
2. If a reusable architectural choice was introduced, record an ADR in `docs/adr/NNNN-<title>.md`.

---
name: spec-driven-development
description: >-
  Executes Pragmatic Spec-Driven Development (SDD) for Android features,
  refactors, and bugfixes—from cold-start context loading and spec drafting
  to bottom-up Onion implementation, verification, and project state updates.
---

# Pragmatic Spec-Driven Development (SDD) Playbook

Use this skill whenever starting a new feature, refactoring across modules, altering schemas/sync/navigation, or triaging whether a change qualifies for the Lightweight Fast-Path.

---

## Step 0: Triage — Full SDD vs. Lightweight Fast-Path

Check **all four** Fast-Path conditions before writing code:
1. Touches **1 module only**.
2. Modifies **fewer than 30 lines** of production code.
3. Introduces **zero** changes to `:domain` contracts, Room schemas, `libs.versions.toml`, or Navigation 3 keys.
4. Behavior is an unambiguous bugfix or minor UI/copy adjustment.

- If **ALL 4 are true** → Execute **Fast-Path**:
  1. Create and switch from `develop` to a dedicated local branch (`git switch -c fix/<slug>`) without asking for approval.
  2. Read module `AGENTS.md`.
  3. Write or update a unit test reproducing the defect.
  4. Apply the minimal fix (KISS / YAGNI).
  5. Run `./gradlew :<module>:testDebugUnitTest` (or `:test` for `:domain`), commit locally on the `fix/<slug>` branch without asking for approval, and report results (ask approval before any `git push`, `git merge`, or `git rebase`).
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
3. **STOP and request developer approval** on `spec.md`. Do not write production code until approved.

---

## Step 3: Generate Bottom-Up `tasks.md`

Once `spec.md` is approved, create `docs/specs/<feature-slug>/tasks.md` from `docs/specs/_TASKS_TEMPLATE.md`, strictly ordered from innermost Onion ring outward:
1. **Slice 1 — `:domain`**: Domain models, `Error` types, `Repository` interface, mandatory `UseCase`s, and Fake-based unit tests.
2. **Slice 2 — `:data`**: Room `@Entity` + DAO + Outbox integration (or DataStore/File adapter), Retrofit `@Serializable` DTOs + API, pure Mappers, `OfflineFirstRepository`, `SyncWorker`, Koin data module, and unit/DAO tests.
3. **Slice 3 — `:presentation`**: `UiState`/`UiAction`/`UiEffect`, `ViewModel` (injecting `UseCase`s only), stateless Compose `Screen` (`MaterialTheme` + `@PreviewLightDark`), stateful `Route`, Navigation 3 `EntryProviderScope` extension, Koin presentation module, and ViewModel tests.
4. **Slice 4 — `:app` Wiring & End-to-End Verification**: Register Koin modules, wire Navigation 3 entries in `NavDisplay`, run Koin `verify()` test and full unit test suite.

---

## Step 4: Incremental Execution & Self-Verification

For each task slice:
1. Read the target module's `AGENTS.md` before editing files.
2. Implement code + unit tests together.
3. Run the module's Gradle test command immediately:
   - Domain: `./gradlew :feature:<name>:domain:test`
   - Data: `./gradlew :feature:<name>:data:testDebugUnitTest`
   - Presentation: `./gradlew :feature:<name>:presentation:testDebugUnitTest`
   - App / Graph: `./gradlew :app:testDebugUnitTest`
4. Mark completed checkboxes `[x]` in `tasks.md`.
5. If an unforeseen blocker requires changing `spec.md`, **pause and confirm** with the developer before diverging.

---

## Step 5: Closeout & Living Context Sync

1. Update `docs/context/PROJECT_STATE.md` (move feature from *Active* to *Completed*, register new modules, note any follow-up debt).
2. If a reusable architectural choice was introduced, record an ADR in `docs/adr/NNNN-<title>.md`.

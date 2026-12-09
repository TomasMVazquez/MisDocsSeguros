---
name: spec-driven-development
description: >-
  Executes Right-Sized Spec-Driven Development (Tier S Fast-Path, Tier M Scoped
  Enhancement, Tier L Full SDD) with mandatory Iterative TDD (RED -> GREEN -> REFACTOR)
  and explicit Data Archetypes for Android features, refactors, and bugfixes.
---

# Right-Sized Spec-Driven Development (`Tiers S / M / L`) & Iterative TDD Playbook

Use this skill whenever starting a new feature, enhancing an existing feature across layers, altering schemas/sync/navigation, or triaging a bugfix/UI tweak.

---

## Step 0: Read-Only Guard & Deterministic 3-Tier Workflow Triage (`Tier S`, `Tier M`, `Tier L`)

> **Read-Only Guard**: If the user request does **not** modify repository files (e.g., questions, code explanations, debugging log analysis, architecture reviews, or `android-tech-radar` scans), answer directly **without** creating a Git branch or SDD artifacts.

For any **repository-modifying task**, classify it **before** writing code so ceremony matches actual architectural risk:

### `Tier S` — Fast-Path *(Bugfixes, Copy/UI Tweaks & Isolated Adjustments)*
Eligible **only** when **ALL 4** conditions hold:
1. Touches **1–2 existing modules** only.
2. Modifies **`<= 50` lines** of production code.
3. Introduces **zero** new Gradle modules, `libs.versions.toml` dependencies, Room schema changes, or `AndroidManifest.xml` edits.
4. Involves **zero** breaking redesign of domain architecture or data archetypes.

- **Execution Flow (`Tier S`)**:
  1. Create and switch from `develop` to a dedicated local branch (`git switch -c fix/HU-<n>-<short-summary>`, or `fix/<short-summary>` / `chore/<short-summary>` when no `HU` applies; `<short-summary>` = kebab-case in **4 words or fewer**) without asking for approval.
  2. Read target module `AGENTS.md` and `.agents/skills/android-testing/SKILL.md`.
  3. **`RED`**: Write or update a `GIVEN - WHEN - THEN` unit test (`// Given`, `// When`, `// Then`) reproducing the defect or asserting the behavioral adjustment, run `./gradlew :<module>:testDebugUnitTest` (or `:test` for `:domain`), and confirm expected failure.
  4. **`GREEN`**: Apply strictly the minimal production change (KISS / YAGNI) required to pass, and re-run module tests to confirm green.
  5. **`REFACTOR`**: Clean up structure/naming incrementally while keeping module tests 100% green, commit locally without asking for approval, and report results (ask approval before any `git push`, `git merge`, or `git rebase`).

### `Tier M` — Scoped Enhancement *(Small Cross-Layer Additions in One Existing Feature)*
Eligible when **ALL 3** conditions hold (and `Tier S` was exceeded):
1. Scoped to **one existing bounded feature** (`:feature:<name>:{domain,data,presentation}`) — e.g., adding a field, filter, validation rule, or UI action across layers.
2. Introduces **zero** new Gradle modules, **zero** new `libs.versions.toml` dependencies, and **zero** Room `@Database` version/schema migrations.
3. Does **not** introduce a new authentication flow or switch the feature's Data Archetype.

- **Execution Flow (`Tier M`)**:
  1. Create and switch from `develop` to `<type>/HU-<n>-<short-summary>` (or `<type>/<short-summary>` without `HU`, `<= 4` words) autonomously, and read `docs/context/PROJECT_STATE.md` + any existing `docs/specs/<feature>/spec.md`.
  2. Present a **compact 10-line inline Delta Plan in chat** (touched modules, `:domain` contract delta, and planned `GIVEN-WHEN-THEN` tests) and **PAUSE for quick developer `"OK"`** (skipping standalone `tasks.md` boilerplate).
  3. Once approved, append the contract delta to the feature's existing `spec.md` (if one exists) and execute bottom-up (`:domain` → `:data`/`:presentation`) via **`RED → GREEN → REFACTOR`**, making atomic local commits per verified layer.
  4. Run `./gradlew testDebugUnitTest koverVerify` (including `:app` `KoinGraphVerificationTest` & `ArchitectureBoundaryTest`), update `docs/context/PROJECT_STATE.md`, commit locally, and summarize.

### `Tier L` — Full SDD *(New Features, New Modules, Schema Migrations, Sync/Auth Flows, Major Refactors)*
Mandatory whenever **any** `Tier S` / `Tier M` boundary is exceeded → **Execute Steps 1–5 below**.

---

## Step 1: Branch Creation & Cold-Start Context Load

0. Create and switch from `develop` to a dedicated local git branch (`git switch -c feat/HU-<n>-<short-summary>` or `refactor/HU-<n>-<short-summary>`, falling back to `<type>/<short-summary>` when no `HU` ID applies; `<short-summary>` = **4 words or fewer**) **autonomously without asking for approval**. Perform atomic local `git commit`s throughout Steps 2–5 without asking for approval, and always request explicit approval before `git push`, `git merge` (into `develop`), or `git rebase`.
1. Read `docs/context/PROJECT_STATE.md` to understand existing modules, active specs, and cross-cutting constraints.
2. Check `docs/adr/` for relevant prior architectural decisions.
3. Inspect existing `:domain` contracts in related modules so you reuse established domain concepts instead of duplicating them.

---

## Step 2: Draft `spec.md` & Pause for Approval

1. Create `docs/specs/<feature-slug>/spec.md` from `docs/specs/_SPEC_TEMPLATE.md`.
2. Make every architectural contract explicit in the spec:
   - **Feature Footprint & Bounded Domain**: Reuse an existing `:feature:<domain>` module triad when adding a related screen, and declare `Feature Footprint` as either `FULL_STACK` (`:domain + :data + :presentation`) or `UI_ONLY` (`:domain + :presentation` — omitting `:feature:<domain>:data` when the feature owns zero persistence/API).
   - **Explicit Data Archetype**: When `Feature Footprint` is `FULL_STACK`, select **exactly one of the 4 Data Archetypes** (`LOCAL_ONLY`, `ONLINE_TRANSACTIONAL`, `CACHED_READ_ONLY`, or `OFFLINE_FIRST_OUTBOX`); when `Feature Footprint` is `UI_ONLY`, set `Data Archetype: N/A`.
   - **Domain Models, Errors & Mandatory `UseCase`s** (`<Verb><Noun>UseCase` signatures).
   - **MVI-Lite Presentation Contract** (`interactions/` with `UiState` fields, `UiAction` intents, `UiEffect` one-off events, `On<Screen>Navigation` sealed class, plus Navigation 3 `NavKey`s).
   - **YELLOW-Zone Approvals Needed** (any new modules, dependencies, manifest permissions, or Room schema migrations).
   - **Explicit Non-Goals (YAGNI)** so agents do not overbuild.
3. **STOP and request developer approval** on `spec.md`. Do not write test or production code until approved.

---

## Step 3: Generate Bottom-Up `tasks.md` (Structured for `RED → GREEN → REFACTOR`)

Once `spec.md` is approved, create `docs/specs/<feature-slug>/tasks.md` from `docs/specs/_TASKS_TEMPLATE.md`, strictly ordered from innermost Onion ring outward with explicit `RED → GREEN → REFACTOR` checkpoints per slice:
1. **Slice 1 — `:domain`**: Domain models, `Error` types, `Repository` interface (if stateful/data-backed), `Fake*Repository` + `UseCase` stubs → **`RED` failing `UseCase`/invariant tests** → **`GREEN` minimal `UseCase` logic** → **`REFACTOR` incremental evolution to full `:domain` spec**.
2. **Slice 2 — `:data` *(Omit when `Feature Footprint` is `UI_ONLY`)***: Apply only the opt-in `build-logic` plugins (`room`, `datastore`, `remote`, `work`) and adapters belonging to the approved **Data Archetype** (`LOCAL_ONLY`: local Room/DataStore/Files; `ONLINE_TRANSACTIONAL`: `remote` [+ `datastore` only for encrypted tokens] + Retrofit + `safeApiCall`; `CACHED_READ_ONLY`: `room`/`datastore` + `remote` SSOT + pull-refresh; `OFFLINE_FIRST_OUTBOX`: `room` + `remote` + `work` + `SyncOutboxEntity` + `SyncWorker` + `409` resolver) via **`RED → GREEN → REFACTOR`** + Koin data module.
3. **Slice 3 — `:presentation`**: `interactions/` (`UiState`/`UiAction`/`UiEffect`/`On<Screen>Navigation`) + `ViewModel`/`mappers/` stubs → **`RED` failing `ViewModel` (`Turbine`) & `mappers/` (`.toUiText()`/`.toUiModel()`) tests** → **`GREEN` minimal `UseCase`-only `ViewModel` & `mappers/` logic** → **`REFACTOR` incremental refinement + 1-file-per-Composable `<Screen>Content` (`MaterialTheme` + a11y + previews/Robot tests), `components/*`, `<Screen>State` (`screenState`), `<Screen>Screen` (`onNavigation`), Navigation 3 entries & Koin presentation module**.
4. **Slice 4 — `:app` Wiring & End-to-End Verification**: Register Koin modules, wire Navigation 3 entries in `NavDisplay`, run `:app` `KoinGraphVerificationTest` (`verify()`), `:app` `ArchitectureBoundaryTest` (`Konsist`), full unit test suite, and `koverVerify` (`>= 80%` `:domain` / `>= 70%` global).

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

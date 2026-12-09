---
name: multi-agent-workflow
description: >-
  Orchestrates Planner/Architect, Implementer, and Reviewer/QA subagents across
  Onion Architecture modules using deterministic file-based handoffs.
---

# Multi-Agent Collaboration Playbook

Use this skill when delegating feature work across subagents (or sequential role passes) so every agent operates with tight context, clear ownership, and zero chat-history drift.

---

## 1. Golden Rule: File-State Handoffs Only

Subagents start with fresh context windows. **Never** assume a subagent remembers prior conversation turns. Every delegation prompt MUST pass exact file paths:
- Project baseline: `AGENTS.md` and `docs/context/PROJECT_STATE.md`
- Feature contract: `docs/specs/<feature-slug>/spec.md` and `docs/specs/<feature-slug>/tasks.md`
- Layer rules: Target module's `AGENTS.md` (e.g., `feature/<name>/data/AGENTS.md`)

---

## 2. Agent Role Definitions & Boundaries

### Role A: Planner / Architect Agent
- **Mission**: Analyze requirements, inspect existing domain boundaries, author `spec.md`, decompose `tasks.md`, and draft ADRs if needed.
- **Write Scope**: `docs/specs/**`, `docs/adr/**`, `docs/context/PROJECT_STATE.md` (and optionally pure `:domain` interfaces once `spec.md` is approved).
- **Forbidden**: Writing `:data` repositories, Room migrations, Retrofit services, or Compose UI screens.

### Role B: Implementer Agent (Scoped per Slice or Layer)
- **Mission**: Implement assigned tasks from an approved `tasks.md` strictly via **Iterative TDD (`RED → GREEN → REFACTOR`)** — creating initial failing tests and verifying `RED` first, writing only the minimal code to reach `GREEN`, and refactoring incrementally to the full slice objective — verifying all checks pass before reporting back.
- **Sequencing Rule**:
  - **Slice 1 (`:domain`) MUST complete and compile first.**
  - Once `:feature:<name>:domain` contracts and `UseCase`s are merged/written, **Slice 2 (`:data`)** and **Slice 3 (`:presentation`)** have zero dependency on each other and MAY run in **parallel isolated workspaces/subagents**!
  - **Slice 4 (`:app` wiring)** runs after both `:data` and `:presentation` succeed.
- **Escalation Rule**: If an Implementer discovers a missing field, error case, or YELLOW-zone requirement (e.g., new dependency or DB schema change), it MUST stop and report `SPEC_AMENDMENT_NEEDED` rather than inventing ad-hoc workarounds.

### Role C: Reviewer / QA Agent
- **Mission**: Audit completed diffs in a fresh, unbiased context before feature closeout.
- **Write Scope**: Read-only + running verification test suites (returns structured review findings).

---

## 3. Canonical Subagent Prompt Templates

### Implementing a Layer Slice
```text
Role: Android <Layer> Implementer
Context Files to Read First:
1. AGENTS.md (including Section 6 Mandatory Skill Activation Index)
2. feature/<name>/<layer>/AGENTS.md
3. docs/specs/<feature-slug>/spec.md
4. docs/specs/<feature-slug>/tasks.md
5. All mandatory .agents/skills/*/SKILL.md files listed in Slice <N> of tasks.md

Task:
Complete Slice <N> (<Layer>) in docs/specs/<feature-slug>/tasks.md strictly via Iterative TDD (RED -> GREEN -> REFACTOR):
- Follow every contract in spec.md and every constraint in feature/<name>/<layer>/AGENTS.md.
- Execute RED first (define minimal stubs, write initial failing `GIVEN - WHEN - THEN` unit tests with explicit `// Given`, `// When`, `// Then` blocks, and run Gradle to confirm expected failure), then GREEN (minimal implementation to pass), then REFACTOR (incremental evolution + micro-cycles until the full slice goal passes 100%).
- Do not modify files outside feature/<name>/<layer>/ and docs/specs/<feature-slug>/tasks.md.
- Run `./gradlew :feature:<name>:<layer>:testDebugUnitTest` (or `:test` for domain) until green.
- Return a concise summary of files created/modified, RED -> GREEN -> REFACTOR test progression, and any spec ambiguities.
```

---

## 4. Reviewer / QA Audit Checklist

The Reviewer agent verifies all 9 gates before approving a feature:
1. **Spec & Archetype Fidelity**: Every acceptance criterion and state in `spec.md` is implemented; zero unrequested extras (YAGNI).
2. **Onion Purity & Module Granularity**: `:domain` has zero `android.*`/Koin/Room/Retrofit imports; `:presentation` has zero `:data` imports; `:app` `ArchitectureBoundaryTest` (`Konsist`) passes; zero empty `:data` modules created.
3. **Mandatory UseCases**: Every `ViewModel` injects `UseCase`s exclusively—zero direct `Repository` references in `:presentation`.
4. **Feature Footprint, Data Archetype & Sync Fidelity**: `Feature Footprint` is honored (`UI_ONLY` features create **zero** `:feature:<domain>:data` module and set `Data Archetype: N/A`); `FULL_STACK` features apply **only** the opt-in `build-logic` plugins (`room`, `datastore`, `remote`, `work`) and adapters permitted by their approved Data Archetype (`:core:data` uses `implementation(...)`, never `api(...)`) — zero unrequested Room/Outbox bloat on `ONLINE_TRANSACTIONAL` features, and full Room SSOT + `SyncOutboxEntity` + `WorkManager` + `409` safety on `OFFLINE_FIRST_OUTBOX` features.
5. **Bulletproof Error Handling**: `CancellationException` is preserved; zero raw exceptions or server strings reach `:presentation`; all errors map to `UiText` resources.
6. **Compose, Screen Package Modularity, `MaterialTheme` & Accessibility Compliance**: 1 `@Composable` per `.kt` file (`<Screen>Screen.kt`, `<Screen>Content.kt`, `components/*.kt`); Composable signature caps enforced (`> 3` data variables wrapped in a `data class` model; `>= 3` event lambdas consolidated into a `sealed class` + single callback lambda); `interactions/` holds `UiState`/`UiAction`/`UiEffect`/`On<Screen>Navigation`; Domain-to-UI & error mappers live in `mappers/` (never inside `ViewModel`); multi-controller UI state uses `<Screen>State` (`screenState: <Screen>State = remember<Screen>State()`); `<Screen>Screen` exposes `onNavigation: (On<Screen>Navigation) -> Unit`, `collectAsStateWithLifecycle()`, and `ObserveAsEvents` while delegating UI to stateless `<Screen>Content`; zero hardcoded `Color(...)`, `sp`, or string literals; zero `maxLines = 1` / `Ellipsis` text truncation; `>= 48.dp` touch targets & `AccessibilityExtensions` applied; `@PreviewLightDark` + `@FontScalePreviews` included.
7. **Koin Graph Integrity**: Constructor DSL (`singleOf` / `factoryOf` / `viewModelOf` / `workerOf`) used and `:app` Koin `verify()` test passes.
8. **TDD Discipline, `GIVEN-WHEN-THEN`, Coverage & Test Quality**: Built via `RED → GREEN → REFACTOR` with handwritten Fakes over fragile mocks; every `@Test` follows `GIVEN - WHEN - THEN` naming (`src/test` backticks vs. `src/androidTest` DEX-safe underscores) and explicit `// Given`, `// When`, `// Then` body blocks; happy-path, validation invariants, and failure/offline edge cases covered; Kotlinx Kover thresholds (`>= 80%` `:domain` and `>= 70%` global) satisfied.
9. **Android Security & Manifest Hygiene**: Components default to `android:exported="false"` unless explicitly required and input-validated; `PendingIntent`s use `FLAG_IMMUTABLE`; sensitive stores are excluded in `data_extraction_rules.xml`; `File`/`Uri` resolution blocks path traversal; zero cleartext traffic, release `HttpLoggingInterceptor` body logs, or leaked tokens/PII.

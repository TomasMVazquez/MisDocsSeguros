---
name: android-tech-radar
description: >-
  Independent, explicitly-invoked research and architecture evolution skill. Searches
  authoritative Android, Jetpack Compose, Navigation 3, Room, Kotlin, and Koin sources
  for new stable releases, features, and best practices, filters them against the
  current project's stack and YAGNI rules, explains project-specific benefits and
  implementation patterns, and builds a full framework-native SDD + skill-evolution
  plan. ONLY activate when explicitly requested by the developer via the Tech Radar
  prompt or an explicit request to scan for Android/Compose updates.
---

# Android Tech Radar & Architecture Evolution Advisor

> **Activation & Isolation Rule**: This skill is **strictly independent** from daily feature implementation. Never activate it during routine coding or bugfixing unless explicitly requested by the developer.
>
> **100% Read-Only Scan Guarantee**: Phases 1–4 are **strictly read-only**. Do **NOT** create git branches, edit code, modify `gradle/libs.versions.toml`, or write `docs/` files during the scan and evaluation turn. Only transition to Phase 5 after the developer explicitly selects which recommendation(s) to adopt.

---

## Phase 1: Local Project Fingerprinting (Read-Only)

Before running any external search, inspect the current repository to establish an exact baseline:
1. **Versions & SDKs**: Read `gradle/libs.versions.toml` and `build-logic/` to record exact current versions of JDK, AGP, `compileSdk`/`targetSdk`, Kotlin, KSP, Compose BOM, Material 3, Navigation 3, Lifecycle, Room, DataStore, WorkManager, Koin, Retrofit, OkHttp, Kotlinx Serialization, and testing libraries.
2. **Project Context & Prior Decisions**: Read `docs/context/PROJECT_STATE.md` and `docs/adr/` so you know which modules exist, what features are active, and which architectural trade-offs were already decided.
3. **Framework Conventions**: Skim `AGENTS.md` and relevant `.agents/skills/*/SKILL.md` headers so you know what practices are already standardized in this repo.

---

## Phase 2: Authoritative Primary-Source Research

Use web search (and official `android` CLI documentation lookup if available) using the current year/date to query **primary, authoritative sources only**:

1. **Jetpack & Compose Releases** (`developer.android.com/jetpack/androidx/releases/...`):
   - Compose (`compose-bom`, `ui`, `foundation`, `material3`, `runtime` compiler/stability improvements)
   - `navigation3`, `lifecycle`, `activity-compose` (predictive back, edge-to-edge, adaptive layouts)
   - `room`, `datastore`, `work` (`WorkManager`)
2. **Android Platform & Build Tooling**:
   - Android Developers Blog (`android-developers.googleblog.com`)
   - Latest stable Android SDK (`compileSdk` / `targetSdk`) behavior changes, privacy/security requirements, background execution rules, AGP & R8 optimizations
3. **Kotlin Ecosystem** (`kotlinlang.org` & GitHub official releases):
   - Kotlin compiler/language features, `kotlinx.coroutines`, `kotlinx.serialization`, and `KSP`
4. **Core Third-Party Stack**:
   - Official `Koin`, `Retrofit`, `OkHttp`, and `Turbine` release notes

**Noise Ban**: Ignore clickbait blogs, unverified social posts, or articles advocating replacing core framework pillars without a deprecation/security reason.

---

## Phase 3: 4-Gate Relevance & YAGNI Filter

Evaluate every discovered item against all 4 gates before recommending it:

| Gate | Requirement | Action if Failed |
| :--- | :--- | :--- |
| **1. Delta Check** | Newer than `libs.versions.toml` OR introduces an official API/practice not yet used in this repo's code or `.agents/skills/`. | Discard silently. |
| **2. Stability Policy** | **Implementation candidates MUST be `Stable`**. Major `Beta` / `RC` items (e.g., upcoming `targetSdk` changes or major Compose/Nav 3 RCs) go **only** in a brief *Watchlist* section (max 3 items, zero implementation plan). Ignore `Alpha`. | Demote `Beta`/`RC` to Watchlist; discard `Alpha`. |
| **3. Pillar Alignment** | Compatible with Core + Feature Onion Architecture, mandatory `UseCase`s, MVI-Lite, Koin Constructor DSL, Navigation 3, `core.ui.designsystem` (`MaterialTheme` + a11y), and Local-First Outbox Sync. | Reject architecture-churn proposals (list 1-line reason in *Evaluated & Skipped*). |
| **4. Positive Project ROI** | Concrete benefit (`High` or `Medium`) to modules that **actually exist** in this project outweighs migration effort/risk (YAGNI & KISS). | Move low-ROI items to *Evaluated & Skipped*. |

> **Honesty Rule**: If **zero** updates pass all 4 gates, report **"All Clear — Project & AI Framework Are Up to Date"** with a brief summary of what was checked. Never invent low-value churn just to propose changes.

---

## Phase 4: Structured Report & Framework-Native Plan (Chat Output)

Present findings in chat using this exact structure:

### 1. Project Baseline Checked
- Concise summary of current SDKs and key library versions read from `gradle/libs.versions.toml` + focus scope scanned.

### 2. Actionable Recommendations *(Stable Only — Ranked by ROI)*
For each recommended update (`#1`, `#2`, ...):
- **Update / Practice**: Name, `Current -> Target Version` (or API/pattern), release date, and official documentation/release-note URL.
- **What It Is**: Plain, technical 2–3 sentence explanation of the capability or change.
- **How It Benefits This Project**: Specific impact on this repo's modules (`Impact: High/Medium` | `Effort: Low/Medium/High`) — e.g., fewer recompositions in `:feature:*:presentation`, safer Room migrations in `:core:data`, `targetSdk` compliance in `:app`, faster KSP builds in `build-logic`.
- **How to Implement It**: Affected modules/packages + a concise **Before → After** Kotlin or Gradle snippet tailored to our architecture.
- **AI Framework Self-Evolution**: Specify which `.agents/skills/<skill>/SKILL.md` or `AGENTS.md` file(s) should ALSO be updated so future AI agents follow the new practice automatically (or `None — version bump only`).
- **Implementation Plan (Mapped to Base Framework)**:
  1. **Git Branch**: `chore/HU-<n>-<short-summary>` (or `chore/<short-summary>` when no `HU`, `<= 4` words, to be created upon approval).
  2. **YELLOW-Zone Approvals Needed**: Explicit list of `libs.versions.toml` coordinates, `build-logic` plugins, Room schema migrations, or `AndroidManifest.xml` changes.
  3. **Governance Artifacts**: Whether this runs via **Full SDD** (`docs/specs/<slug>/spec.md` + `tasks.md` + `docs/adr/NNNN-<slug>.md`) or **Dependency Playbook** (`.agents/skills/dependency-management/SKILL.md`).
  4. **Ordered Execution Slices**: Step-by-step slices (`build-logic` → `:core:*` → `:feature:*` → `:app` → `.agents/skills/` rule update) with atomic local commits.
  5. **Verification Gates**: Exact Gradle/test checks (`./gradlew help`, `./gradlew testDebugUnitTest`, `KoinGraphVerificationTest`, `./gradlew assembleDebug`).

### 3. Major Beta / RC Watchlist *(Informational Only — Max 3 Items)*
- Bullet list of major upcoming `Beta`/`RC` Android SDK or Jetpack changes worth keeping on the radar, clearly marked **Do Not Implement Yet**.

### 4. Evaluated & Skipped
- Brief 1-line bullets of notable updates checked and intentionally skipped (and why).

### 5. Decision Gate
- End by asking: *"Which recommendation(s) (`#1`, `#2`, ...) would you like me to implement?"*

---

## Phase 5: Post-Approval Execution Handoff

Once the developer replies approving specific item(s) (e.g., *"Implement #1"*):
1. Immediately create and switch to the planned local git branch (`git switch -c chore/HU-<n>-<short-summary>` or `chore/<short-summary>`, `<= 4` words) autonomously.
2. Execute the approved plan following `.agents/skills/dependency-management/SKILL.md` and `.agents/skills/spec-driven-development/SKILL.md` (recording an ADR in `docs/adr/` when adopting a new architectural/UI pattern or major upgrade).
3. Apply any planned updates to `.agents/skills/*/SKILL.md` or module `AGENTS.md` files so the repository's AI rules stay evergreen.
4. Run all verification gates (`./gradlew help`, `./gradlew testDebugUnitTest`, `./gradlew assembleDebug`), making atomic local `git commit`s per slice and updating `docs/context/PROJECT_STATE.md`.
5. Ask explicit developer approval before running `git merge`, `git rebase`, or `git push`.

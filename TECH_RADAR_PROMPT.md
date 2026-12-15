# Exclusive Prompt: Android Tech Radar & Evolution Advisor

Use this standalone prompt whenever you want an AI agent to research the latest official Android, Jetpack Compose, Navigation 3, Room, Kotlin, and Koin updates/practices, evaluate whether they genuinely benefit your current project, and produce a ready-to-execute SDD + AI-skill update plan.

> **Tip**: Leave `Focus Area` as `All` for a full-stack audit, or narrow it (e.g., `Compose & UI`, `TargetSDK Compliance`, `Local-First & Room`, `Build & Kotlin`) for a targeted scan.

---

## Copy-Paste Prompt

```markdown
Activate `.agents/skills/android-tech-radar/SKILL.md` and run a **100% Read-Only Tech Radar Audit** for this Android project.

## Scan Scope
- Focus Area: [All | Compose & UI | Navigation & MVI | Local-First Data & Sync | Build, AGP & Kotlin | TargetSDK & Platform Compliance]
- External Search Authorization: Approved for read-only web/documentation research against authoritative Android, Jetpack, Kotlin, and core library release sources.

## Strict Execution Rules
1. **Do NOT modify any files or create any git branches yet.** Keep Phases 1–4 strictly read-only.
2. **Fingerprint This Project First**: Read `gradle/libs.versions.toml`, `build-logic/`, `docs/context/PROJECT_STATE.md`, `docs/adr/`, and `AGENTS.md` so every comparison is anchored to what this repository actually uses today.
3. **Search Primary Sources & Apply the 4-Gate Filter**:
   - Recommend **Stable** releases and official stable best practices ONLY for implementation plans.
   - Keep only updates that align with our Core + Feature Onion Architecture, mandatory `UseCase`s, MVI-Lite, Koin Constructor DSL, Navigation 3, `core.ui.designsystem` (`MaterialTheme` + a11y), and Local-First Outbox Sync—and where concrete benefit to this project outweighs migration cost (YAGNI/KISS).
   - Place major upcoming `Beta`/`RC` changes (such as upcoming `targetSdk` enforcement or major Compose/Navigation 3 RCs) in a short informational **Watchlist** (max 3 items, zero implementation plan).
   - If nothing new passes the filter, report **"All Clear — Project & AI Framework Are Up to Date"** honestly.
4. **Deliver for Every Relevant Recommendation**:
   - **What It Is**: Name, `Current -> New Version` (or API/practice), release date, and official link.
   - **Project Benefit**: Concrete impact on our existing modules (`Impact` vs. `Effort`).
   - **How to Implement**: Affected Onion layers / `core.ui.designsystem` / `build-logic` + a concise **Before → After** Kotlin or Gradle snippet.
   - **AI Framework Self-Evolution**: Which `.agents/skills/*/SKILL.md` or `AGENTS.md` rule file(s) we should update alongside the code so future AI sessions adopt this practice automatically.
   - **Framework-Native SDD Plan**: Planned git branch, YELLOW-zone approvals required, ADR/Spec/Tasks needed, bottom-up execution slices, and Gradle verification gates.
5. **Pause for Selection**: End by asking which numbered recommendation(s) (`#1`, `#2`, ...) I want you to implement.
```

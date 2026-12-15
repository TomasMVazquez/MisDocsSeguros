> **REGLA DE PROCESO (SIEMPRE ACTIVA):** antes de proponer o ejecutar cualquier paso, lee `ORCHESTRATOR.md` y `docs/context/PROJECT_STATE.md` (sección «Estado del proceso»), anuncia en qué fase estás, qué toca y con qué rol (`docs/prompts/`), y para en cada puerta humana hasta tener confirmación explícita. Ninguna historia pasa a «Hecho» sin cumplir la Definition of Done de `docs/dod.md`.

# Android + AI Base Framework — Root Constitution

> **Baseline**: Native Android | 100% Kotlin | JDK 21 LTS | `minSdk = 26`, `compileSdk = latest stable available`, `targetSdk = latest stable available`
> **Stack**: Core + Feature Onion Architecture | Koin Constructor DSL | MVI-Lite | Compose + Navigation 3 + MaterialTheme | 4 Data Archetypes (`LOCAL_ONLY`, `ONLINE_TRANSACTIONAL`, `CACHED_READ_ONLY`, `OFFLINE_FIRST_OUTBOX`) | This project: `LOCAL_ONLY` (ADR-0002, no network)

---

## 1. Core Directive: Right-Sized SDD (`Tiers S / M / L`), Iterative TDD & Branch-Per-Demand

1. **Branch-First & Cold-Start Context**: For **every user demand**, immediately create and switch from the active sprint branch (`sprint/NN`, see rule 1b) to a dedicated local git branch **without asking for approval**, named per rule 1c, then read `docs/context/PROJECT_STATE.md` and any active feature spec or ADR affecting the target modules. Perform all needed atomic local `git commit`s on that branch **without asking for approval**; always ask explicit approval before `git push`, `git merge`, or `git rebase` (story branches integrate into the active `sprint/NN` branch; `main` is reserved exclusively for `develop → main` release PRs and `v*.*.*` tags).
1a. **Sprint-Scoped Work Only** (Toms, 2026-12-07): every task belongs to the active sprint in `docs/sprints/`. No work happens between sprints: once a sprint is closed, resuming work means first starting the next sprint (new `sprint-NN.md` with scope and dates). If the demand is not in the active sprint's scope, or no sprint is active, stop and ask before branching.
1b. **Sprint Branches** (Toms, 2026-12-07): each sprint has its own branch `sprint/NN` (e.g. `sprint/02`), created from `develop` when the sprint starts. Every story in the sprint branches off `sprint/NN` and, when finished, opens its PR into `sprint/NN`. When the sprint closes (after review), one PR `sprint/NN → develop` integrates the whole sprint. Keep `sprint/NN` up to date by merging `develop` into it (no rebase).
   - **Local build and manual tests, together on `sprint/NN`** (Toms, retro sprint 5, 2026-12-08): story PRs merge into `sprint/NN` after the Reviewer and the automated QA (a) (cloud JVM tests, manual cases recorded as PENDIENTE), without a per-branch local build. Once every story of the round is merged, send Toms one consolidated manual test list that starts with the `sprint/NN` commit he must see in `git log -1`, then `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug`. A failing case becomes a `DEF-<n>-…` branch off `sprint/NN`. A story that touches Gradle, the manifest or a Room schema still asks for a local build before its merge.
   - **QA (a), per story**: after the Reviewer's review of the story PR and before merging it into `sprint/NN`, QA records one case per acceptance criterion in `docs/pruebas/HU-n.md` (automated evidence now, manual cases PENDIENTE until the joint test on `sprint/NN`). No story merges into `sprint/NN` without it, and no story is «Hecho» until its manual cases are recorded.
   - **QA (b), per sprint**: a light regression on `sprint/NN`, with CI green, before opening the `sprint/NN → develop` PR, recorded in `docs/sprints/sprint-NN.md`. No sprint merges into `develop` without it, nor without the sprint close-out checklist complete.
   - Definition of Done: `docs/dod.md`.
1c. **Branch Names** (Toms, 2026-12-08): a story branch is named with the story number plus a summary of at most 4 words, in lowercase and joined by hyphens, with no type prefix: `HU-<n>-<resumen>` (e.g. `HU-6-espanol-e-ingles`, `HU-2-pantalla-de-inicio`). Defects use `DEF-<n>-<resumen>`. Technical work with no story or defect uses `chore-<resumen>` (or `refactor-<resumen>`), also at most 4 words. Sprint branches stay `sprint/NN`.
1d. **Project rules win over skills** (framework v1.3.4 adoption, 2026-12-09): the skills under `.agents/skills/` are copied unchanged from the framework, so where they mention branches from `develop` or names like `feat/HU-…`/`fix/…`, rules 1a–1c above apply instead. Since framework v1.3.5 (2026-12-09), the Composable signature limits (> 3 data parameters → `data class`, ≥ 3 event lambdas → `sealed class` + one `onAction`) do not apply to `remember<Screen>State(...)` factories, and `screenState`/`viewModel` of `<Screen>Screen` are not counted (`feature/library/presentation/AGENTS.md` §2.5).
2. **Mandatory Iterative TDD Cycle (`RED → GREEN → REFACTOR`)**:
   - Every **behavioral** change across `:domain`, `:data`, and `:presentation` (`UseCase`s, domain invariants, non-trivial mappers, `safeApiCall`/`safeLocalCall`, repositories, sync/conflict resolvers, `.toUiText()`, `ViewModel` state/effects, interactive UI flows) MUST follow strict **Test-Driven Development** *(pure `data class`/`enum`/`NavKey` declarations, Koin module blocks verified by `verify()`, and static theme tokens are exempt from isolated unit-test ceremony)*:
     1. **`RED` (Initial Failing Tests First)**: Define minimal compile-ready contracts/stubs (`TODO("TDD RED")`) and create initial unit tests structured strictly in **`GIVEN - WHEN - THEN`** (`// Given`, `// When`, `// Then` blocks + `given/when/then` naming) for the task's acceptance criteria and invariants. Run the module test suite and **verify those initial tests FAIL for the expected behavioral reason** before writing production logic.
     2. **`GREEN` (Minimal Code to Pass)**: Develop **only** the minimum production logic needed to make those initial tests pass (strict YAGNI/KISS). Run module tests to confirm **100% GREEN**.
     3. **`REFACTOR` (Incremental Evolution to Objective)**: Refactor and iterate step-by-step (cleaning structure/SOLID boundaries and running incremental `RED → GREEN → REFACTOR` micro-cycles for remaining edge cases) until the full initiative/task objective is achieved while keeping tests **100% GREEN** at every step.
   - **Where RED/GREEN run in this project** (Toms, 2026-12-08): cloud sessions cannot run Gradle, so pure-JVM tests are run there with `kotlinc` + JUnit when possible; otherwise the RED failure and the GREEN pass are confirmed in Toms's local build. Tests are committed before the production code that makes them pass, so the order is visible in the history.
   - **Android APIs checked against their source before merging** (Toms, retro sprint 6, 2026-12-09): the cloud JVM stubs cannot see Compose or other Android APIs, so every Compose/androidx API that is new to the project is checked against the androidx source (signature and visibility) before its PR merges into `sprint/NN`. Origin: DEF-1, `LazyListState.stopScroll()` did not exist.
   - **Composables not compiled in the cloud are read by hand before asking for the merge** (Toms, retro sprint 10, 2026-12-11): every `when`, lambda and edited branch of a Composable is read for braces, branches, exhaustiveness and imports. Origin: DEF-12, a `when` branch with two statements and no braces reached `sprint/NN`.
   - **Native libraries are tried on the phone before merging** (Toms, retro sprint 10, 2026-12-11): a story that adds a library with native code (JNI, SQLite, SQLCipher) is run on Toms's phone before it merges into `sprint/NN`, because library loading and SQLite flags do not show in the cloud. Origin: DEF-10 and DEF-13.
   - **Reviewer before the merge request** (Toms, retro sprint 10, 2026-12-11): the Reviewer in a clean context always runs before a story PR is offered for merge, never after (HU-28 ran it after the merge, DEF-9).
3. **3-Tier Workflow Triage (Select Deterministically Before Coding)** (framework v1.3; branch names always follow rule 1c, and Gradle, manifest, dependency and Room schema edits stay YELLOW in every tier):
   - **Tier S — Fast-Path (`Bugfixes, Copy/UI Tweaks & Minor Adjustments`)**:
     - Eligible when `<= 50 LOC` changed across **1–2 existing modules**, with **zero** new Gradle modules, dependencies, Room schema changes, Manifest edits, or breaking architectural redesign. Typical use: a `DEF-<n>-…` from the joint manual tests on `sprint/NN`.
     - Flow: Create a `DEF-<n>-<resumen>` (or `chore-<resumen>`) branch (rule 1c) → **`RED`** (`GIVEN-WHEN-THEN` failing test) → **`GREEN`** (minimal fix) → **`REFACTOR`** → Run affected module tests → Commit locally → Summarize *(zero `spec.md`/`tasks.md`)*.
   - **Tier M — Scoped Enhancement (`Small Cross-Layer Additions in One Existing Feature`)**:
     - Eligible when adding/updating a field, filter, validation rule, or action across `:domain` + `:data`/`:presentation` of **one existing feature**, with **zero** new modules, dependencies, Room schema migrations, or new sync/auth engines. In this project it covers small changes inside an already approved story.
     - Flow: Create branch → Present a **compact 10-line inline delta plan** (updating the existing `spec.md`) → **PAUSE for Toms's `"OK"`** → Bottom-up `RED → GREEN → REFACTOR` → `./gradlew testDebugUnitTest koverVerify` (in cloud sessions, see «Where RED/GREEN run in this project» in rule 2) → Commit locally & update `PROJECT_STATE.md`.
   - **Tier L — Full SDD (`New Features, New Modules, Schema Migrations, Sync/Auth Flows, Major Refactors`)** — the default for sprint stories:
     - Draft `docs/specs/<feature-slug>/spec.md` (explicitly declaring `Feature Footprint`: `FULL_STACK` vs. `UI_ONLY`, and when `FULL_STACK` the **Data Archetype**, `LOCAL_ONLY` in this project) → **PAUSE for human approval** before writing test or production code (sprint 7 retro: any user-visible behaviour the spec would otherwise assume, such as how text is matched, is listed as an explicit question for Toms before approval, never as an assumption; sprint 8 retro: when the story adds a UI pattern such as a button, notice or gesture, the spec lists the other screens with the same kind of control and asks Toms whether it goes there too) → Generate bottom-up `docs/specs/<feature-slug>/tasks.md` → Execute slices via `RED → GREEN → REFACTOR` → Verify (`testDebugUnitTest koverVerify` + `:app` `KoinGraphVerificationTest` & `ArchitectureBoundaryTest`) → Commit slices locally & update `PROJECT_STATE.md`.

---

## 2. Autonomy & Permission Matrix (Balanced Sandbox)

### GREEN — Autonomous (No Approval Required)
- Create and switch to a new local git branch named per rule 1c (`HU-<n>-…`, `DEF-<n>-…`, `chore-…`) for every user demand, and execute all needed atomic local `git commit`s on that branch.
- Read any non-secret source file, Gradle script, spec, or ADR.
- Create/edit Kotlin test and production files within the scope of an approved `spec.md`, approved `Tier M` delta plan, or eligible `Tier S` Fast-Path following `RED → GREEN → REFACTOR`.
- Update `tasks.md` progress checkboxes and `docs/context/PROJECT_STATE.md`.
- Run local read-only commands, TDD module test loops (`RED` failure verification + `GREEN`/`REFACTOR` passes), coverage checks (`./gradlew testDebugUnitTest koverVerify` — enforcing **>= 80% in `:domain`** and **>= 70% global**), static analysis, and `:app` `KoinGraphVerificationTest` + `ArchitectureBoundaryTest` (`Konsist`).

### YELLOW — Ask Explicit Developer Approval First
- Running `git push`, `git merge`, `git rebase`, or deleting branches/modules outside the active working branch.
- Adding, upgrading, or removing libraries/plugins in `gradle/libs.versions.toml`.
- Editing `build-logic/` convention plugins, root Gradle files, `.github/workflows/` CI/CD pipelines, or R8/ProGuard keep rules.
- Modifying `AndroidManifest.xml` (permissions, exported components, intent filters).
- Changing Room `@Database` versions, entity schemas, or `Migration` / `AutoMigration` specs.
- Making external network calls or fetching remote assets.
- Deviating from an approved `spec.md` contract.

### RED — Strictly Forbidden
- Committing directly to protected trunk branches (`main`, `master`, `develop`), force-pushing, or executing destructive filesystem/git commands.
- Reading, printing, modifying, or staging `.env`, `local.properties`, `*.jks`, `*.keystore`, signing configs, or raw credentials.
- Hardcoding API keys, tokens, base URLs, UI hex colors (`Color(0x...)`), or user-facing strings in Kotlin code.
- Strings and UI icons outside `:core:ui` (framework v1.3.7): every `<string>`, `<plurals>`, `<string-array>` and `res/drawable*/` lives in `:core:ui/src/main/res/` (`strings_core.xml`, `strings_<feature>.xml`); features import `<package>.core.ui.R as CoreUiR`. Launcher `mipmap` stays in `:app`; `res/xml` and `res/raw` may stay in each module.
- Catching and swallowing `CancellationException`, or exposing raw exceptions, SQL errors, or HTTP 5xx payloads to `:presentation`.
- Enabling cleartext HTTP traffic in release, installing trust-all `X509TrustManager` / `HostnameVerifier` bypasses, logging auth tokens/PII, or creating mutable `PendingIntent`s (`FLAG_MUTABLE` without an explicit OS requirement).

---

## 3. Multi-Agent Operating Model

Agents collaborate exclusively via versioned files (`spec.md`, `tasks.md`, `PROJECT_STATE.md`), never hidden chat state:
- **Planner / Architect**: Authors `spec.md`, `tasks.md`, ADRs, and `:domain` contracts. Never writes `:data` or `:presentation` implementation code.
- **Implementer**: Executes assigned slices in `tasks.md` inside target modules strictly via **`RED → GREEN → REFACTOR` TDD** and passes local unit tests. Escalates to Planner/Human if spec changes are needed.
- **Orchestrator (retro sprint 9)**: keeps going until it has a result or a real blocker; it does not send progress reports in between, and it does not wait for a prompt to take the next step.
- **Reviewer / QA**: Audits diffs in fresh context against `spec.md`, SOLID/YAGNI/KISS/DRY rules, Onion boundaries, error safety, theming rules, TDD discipline, and test coverage.

---

## 4. Universal Developer Heuristics (Native App Standards)

- **SOLID**:
  - *SRP*: One clear reason to change per class/file. Split unrelated orchestration into separate `UseCase`s or collaborators.
  - *OCP*: Model closed states and error hierarchies with `sealed interface` and exhaustive `when` (avoid catch-all `else` branches).
  - *LSP*: Concrete repositories and test Fakes must uphold identical emission, ordering, and error contracts defined in `:domain`.
  - *ISP*: Prefer focused repository interfaces over god-interfaces; separate continuous observation (`Flow`) from heavy admin/sync commands where consumers differ.
  - *DIP*: All dependencies point **inward** toward `:domain`. High-level domain policy never imports framework, UI, DB, or network types.
- **YAGNI (+ Mandatory UseCase Boundary)**:
  - Build strictly for active Spec requirements—zero speculative flags, unused parameters, or premature abstractions.
  - **Architectural Exception**: Every `:presentation` → `:domain` interaction MUST go through a dedicated `UseCase` class, even when delegating to a single `Repository` method. Never bypass `UseCase`s in the name of YAGNI.
- **KISS**: Prefer data classes, pure extension functions, and standard `Flow` operators over reflection, complex generic hierarchies, or metaprogramming.
- **DRY & The Rule of Three**:
  - Deduplicate **business invariants and domain rules** immediately.
  - **NEVER** merge Network `*Dto`, Room `*Entity`, Domain models, and `UiState` models—structural similarity across Onion boundaries is intentional decoupling, not duplication.
  - Require **3 concrete call sites** before extracting shared utility helpers.
  - **NEVER** create `BaseViewModel`, `BaseRepository`, `BaseUseCase`, or `BaseScreen` inheritance classes; use composition.
- **Concurrency & Testability**:
  - Default to `val` and immutable state. Never use `GlobalScope`.
  - Inject `AppDispatchers` (`io`, `default`, `main`); never hardcode `Dispatchers.IO` inside business or data classes.
  - Prefer deterministic **Fakes over Mocks** in unit tests, and structure **every** test strictly as **`GIVEN - WHEN - THEN`** (`// Given`, `// When`, `// Then` body blocks + `given ..., when ..., then ...` JVM names / `given..._when..._then...` `androidTest` names).
  - Test naming (Toms, 2026-12-08, replaces the sprint 3 retro format `GIVEN … WHEN … THEN …`): new and modified tests use the framework format; existing tests are renamed when touched.
  - **What not to test** (Toms, 2026-12-15): no tests for documentation, web pages or store listing text, and no `contains(...)` over source code, Gradle scripts or resources for what the compiler or the build already validates. Static policy tests (Konsist, manifest security, theme tokens, translations) scan the real project once; they do not carry extra tests of their own detector with invented lines. TDD applies to app code behaviour.
- **Comments explain the why, not the what** (Toms, retro sprint 3, 2026-12-08): only comment code whose reason is not self-explanatory (a decision, a constraint, a workaround). No KDoc that repeats the name, the signature or what a `@Preview` already shows.
  - Before writing a comment (Toms, retro sprint 6, 2026-12-09): first check whether the code explains itself and is correct. If it does not read clearly, rewrite it (names, smaller functions, types) until it does. Only if a non-obvious why remains (a decision, a constraint, a platform workaround) add a short comment. The Reviewer flags every comment that the code already explains as a MEJORA.

---

## 5. Onion Module Topology, Bounded Domains & Data Archetypes

| Module | Allowed Internal Dependencies | Framework / Library Rule |
| :--- | :--- | :--- |
| `:core:domain` | None | Pure Kotlin (`kotlin.*`, `kotlinx.coroutines.*`) ONLY |
| `:feature:<name>:domain` | `:core:domain` | Pure Kotlin ONLY — **ZERO `android.*`, `androidx.*`, Koin, Room, or Retrofit** |
| `:core:data` | `:core:domain` | Shared persistence/network builders matching active Data Archetypes, Koin DSL |
| `:feature:<name>:data` *(omit if UI-only)* | `:feature:<name>:domain`, `:core:domain`, `:core:data` | Implements `:domain` repositories per feature Data Archetype |
| `:core:ui` | `:core:domain` | `designsystem` package (`components`, `color`, `theme`, `typography`) + `UiText` & a11y helpers |
| `:feature:<name>:presentation` | `:feature:<name>:domain`, `:core:domain`, `:core:ui` | Compose, Navigation 3, ViewModel (injects `UseCase`s ONLY; **NEVER** `:data`) |
| `:app` | All modules (Composition Root) | Assembles Koin modules, root `NavDisplay`, `WorkManager` (if used), Koin & `Konsist` tests |

- **Feature Footprint & Bounded-Domain Granularity**: `:feature:<name>` groups cohesive screens of one business domain (e.g., list + detail + editor inside `:feature:notes`, **never** 3 Gradle modules per screen). Every feature declares its `Feature Footprint` as `FULL_STACK` (`:domain + :data + :presentation`) or `UI_ONLY` (`:domain + :presentation`, omitting `:feature:<name>:data` so zero empty Gradle modules exist).
- **4 Explicit Data Archetypes (For `FULL_STACK` Features; `N/A` When `UI_ONLY`)**: `LOCAL_ONLY` (Room/DataStore/Files only, zero network/outbox), `ONLINE_TRANSACTIONAL` (direct `Retrofit` + `safeApiCall`, zero Room/WorkManager outbox — for auth/OTP, payments, live search, streaming), `CACHED_READ_ONLY` (local SSOT `Flow` + pull-refresh upsert, zero outbox), or `OFFLINE_FIRST_OUTBOX` (Room SSOT + `SyncOutboxEntity` + `WorkManager` + `409` conflicts). This project is `LOCAL_ONLY` (ADR-0002): the feature `library` is `FULL_STACK` + `LOCAL_ONLY`.

---

## 6. Mandatory Skill & Context Activation Index

> **Mandatory Pre-Action Rule**: Before planning, writing, refactoring, or reviewing code for **any** scenario below, you **MUST** read the listed `SKILL.md` / rule file(s) first. When a task spans multiple rows (e.g., a new screen requires MVI + Compose UI + Accessibility + Navigation + Koin + Testing), load **all** matching skills before editing files.

| When Your Task Involves... (Trigger Condition) | MUST Read First |
| :--- | :--- |
| Triaging any request (`Tier S` `<= 50 LOC` Fast-Path vs. `Tier M` Scoped Enhancement vs. `Tier L` Full SDD) | `.agents/skills/spec-driven-development/SKILL.md` & `docs/context/PROJECT_STATE.md` |
| Orchestrating Planner, Implementer, or 9-Gate Reviewer subagents | `.agents/skills/multi-agent-workflow/SKILL.md` |
| Adding/updating libraries, SDKs, `gradle/libs.versions.toml`, or `build-logic` plugins | `build-logic/AGENTS.md` & `.agents/skills/dependency-management/SKILL.md` |
| Creating/editing `.github/workflows/`, Kover CI gates, release signing, or `v*.*.*` tag releases | `.agents/skills/android-ci-cd-github-actions/SKILL.md` |
| Defining `Result<D, E>`, `DataError`, domain validation errors, `safeApiCall`/`safeLocalCall`, or `.toUiText()` | `.agents/skills/android-error-handling/SKILL.md` |
| Wiring Koin modules (`singleOf`, `factoryOf` UseCases, `viewModelOf`, `workerOf`), `startKoin`, or `verify()` | `.agents/skills/android-di-koin/SKILL.md` |
| Implementing `OFFLINE_FIRST_OUTBOX` features (Room SSOT `Flow`s, `SyncOutboxEntity`, `WorkManager` syncers, `409` conflicts) | `.agents/skills/local-first-sync/SKILL.md` |
| Building/editing `ViewModel`s, `interactions/` (`UiState`/`UiAction`/`UiEffect`/`On*Navigation`), `mappers/`, `*Screen`/`*Content`, `screenState`, `ObserveAsEvents`, or `SavedStateHandle` | `.agents/skills/android-presentation-mvi/SKILL.md` |
| Defining `@Serializable` `*NavKey` routes, `EntryProviderScope.<feature>Entries`, or `:app` `NavDisplay` | `.agents/skills/android-navigation/SKILL.md` |
| Writing/reviewing **any** `@Composable`, `core.ui.designsystem`, `MaterialTheme` UI, `LazyColumn`, animation, or preview | `.agents/skills/android-compose-ui/SKILL.md` **AND** `.agents/skills/compose-accessibility/SKILL.md` |
| Executing TDD (`RED → GREEN → REFACTOR`), `GIVEN-WHEN-THEN` tests, Kover gates, or `:app` `Konsist` boundary tests | `.agents/skills/android-testing/SKILL.md` |
| Editing files inside `:domain`, `:data`, or `:presentation` / `:core:ui` modules | Target module's `AGENTS.md` (from `docs/templates/module-rules/{domain,data,presentation}.AGENTS.md`) |
| Scanning for new Android/Compose/Kotlin updates (**Explicit Developer Prompt Only — NEVER auto-run**) | `.agents/skills/android-tech-radar/SKILL.md` (via `TECH_RADAR_PROMPT.md`) |

# Feature Spec: <Feature Name>

- **Status**: `DRAFT` | `APPROVED` | `IN_PROGRESS` | `IMPLEMENTED`
- **User Story & Branch**: `HU-<n>` *(or `N/A`)* → `<type>/HU-<n>-<short-summary>` *(or `<type>/<short-summary>`, `<= 4` words; `<type>` ∈ `{feat, refactor}`)*
- **Slug**: `<feature-slug>`
- **Feature Footprint**: `FULL_STACK (:domain + :data + :presentation)` | `UI_ONLY (:domain + :presentation — no :data module)`
- **Data Archetype**: `LOCAL_ONLY` | `ONLINE_TRANSACTIONAL` | `CACHED_READ_ONLY` | `OFFLINE_FIRST_OUTBOX` | `N/A (when Feature Footprint is UI_ONLY)`
- **Target Modules**: `:feature:<domain>:domain`, `:feature:<domain>:data` *(omit when `UI_ONLY`)*, `:feature:<domain>:presentation`
- **Last Updated**: `YYYY-MM-DD`

---

## 1. Problem Statement & Goals

Briefly describe what user problem this feature solves and why it exists.

### Acceptance Criteria *(Directly Seed Initial TDD `RED` Failing Tests)*
- [ ] Criterion 1 (offline behavior included)
- [ ] Criterion 2
- [ ] Criterion 3

### Explicit Non-Goals (YAGNI)
- What we are intentionally **NOT** building in this iteration.

---

## 2. YELLOW-Zone Approvals Required

Check all actions requiring explicit developer sign-off before implementation:
- [ ] New/updated dependencies in `gradle/libs.versions.toml`: `None`
- [ ] New/modified Gradle modules or `build-logic` plugins: `None`
- [ ] Room database schema changes / migrations: `None`
- [ ] `AndroidManifest.xml` permissions or components: `None`

---

## 3. `:domain` Contracts (Pure Kotlin)

### Domain Models & Value Objects
```kotlin
// Define pure Kotlin domain models and invariants
```

### Domain & Validation Errors
```kotlin
// Define feature-specific Error sealed interface (if beyond DataError)
```

### Repository Interface
```kotlin
// Define Repository methods (Flow<T> for SSOT reads, suspend Result<D, E> for mutations/sync)
```

### Mandatory `UseCase`s (`<Verb><Noun>UseCase`)
| UseCase | Input | Output | Responsibility |
| :--- | :--- | :--- | :--- |
| `Observe<Noun>UseCase` | `...` | `Flow<...>` | Streams local SSOT state |
| `Create<Noun>UseCase` | `...` | `EmptyResult<...>` | Validates invariants & persists offline |
| `Sync<Noun>UseCase` | `Unit` | `EmptyResult<DataError>` | Triggers/executes sync reconciliation |

---

## 4. `:data` Strategy (Tailor Strictly to Selected Data Archetype — Mark Unused Subsections `N/A`)

### Local Storage Selection *(`LOCAL_ONLY`, `CACHED_READ_ONLY`, `OFFLINE_FIRST_OUTBOX` — mark `N/A` for pure `ONLINE_TRANSACTIONAL`)*
- **Room**: Tables, primary/foreign keys, query indices (`SyncStatus` columns **only** if `OFFLINE_FIRST_OUTBOX`).
- **Jetpack DataStore**: Keys/preferences/cursors (encrypt via Keystore + Tink if storing auth tokens/secrets).
- **File Storage**: Relative path convention in `filesDir`/`cacheDir` + cleanup lifecycle (if applicable).

### Remote API Contract *(`ONLINE_TRANSACTIONAL`, `CACHED_READ_ONLY`, `OFFLINE_FIRST_OUTBOX` — mark `N/A` for `LOCAL_ONLY`)*
- `Retrofit` endpoints, HTTP verbs, `@Serializable` request/response DTO fields, expected status codes.

### Offline Outbox & Conflict Resolution Policy *(`OFFLINE_FIRST_OUTBOX` ONLY — mark `N/A` for all other archetypes)*
- **Outbox Coalescing**: Standard `CREATE` / `UPDATE` / `DELETE` coalescing rules.
- **Conflict Strategy (`HTTP 409`)**: Field-level merge / server-timestamp tie-breaker / user-visible conflict state (specify exact rule so user edits are never silently lost).

---

## 5. `:presentation` MVI-Lite & UI Contract

### Navigation 3 Route Keys
- `@Serializable` `NavKey` definitions (primitive IDs only) and back-stack transitions.

### `interactions/` — `UiState`, `UiAction`, `UiEffect` & `On<Screen>Navigation`
```kotlin
// @Immutable UiState, sealed UiAction, strictly one-off sealed UiEffect, and sealed class On<Screen>Navigation
```

### Screen States & `MaterialTheme` Notes
- **Loading**: Initial/skeleton behavior (never block cached local SSOT data unnecessarily).
- **Content**: Primary layout using `MaterialTheme` tokens.
- **Empty**: Empty-state illustration/copy & primary CTA.
- **Error**: Localized `UiText` mapping for `DataError` and validation errors.
- **Accessibility**: Key `contentDescription`s and touch-target considerations.

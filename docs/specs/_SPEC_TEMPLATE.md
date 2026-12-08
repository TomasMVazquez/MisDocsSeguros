# Feature Spec: <Feature Name>

- **Status**: `DRAFT` | `APPROVED` | `IN_PROGRESS` | `IMPLEMENTED`
- **Slug**: `<feature-slug>`
- **Target Modules**: `:feature:<name>:domain`, `:feature:<name>:data`, `:feature:<name>:presentation`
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

## 4. `:data` Local-First Storage & Sync Strategy

### Storage Engine Selection
- **Room**: Tables, primary/foreign keys, query indices, `SyncStatus` columns.
- **Jetpack DataStore**: Keys/preferences/cursors (specify encryption if sensitive).
- **File Storage**: Relative path convention in `filesDir`/`cacheDir` + cleanup lifecycle (if applicable).

### Remote API Contract (`Retrofit` + `@Serializable` DTOs)
- Endpoints, HTTP verbs, request/response DTO fields, expected status codes.

### Offline Outbox & Conflict Resolution Policy (`HTTP 409`)
- **Outbox Coalescing**: Standard `CREATE` / `UPDATE` / `DELETE` coalescing rules.
- **Conflict Strategy**: Field-level merge / server-timestamp tie-breaker / user-visible conflict state (specify exact rule so user edits are never silently lost).

---

## 5. `:presentation` MVI-Lite & UI Contract

### Navigation 3 Route Keys
- `@Serializable` `NavKey` definitions (primitive IDs only) and back-stack transitions.

### `UiState`, `UiAction` & `UiEffect`
```kotlin
// @Immutable UiState, sealed UiAction, and strictly one-off sealed UiEffect
```

### Screen States & `MaterialTheme` Notes
- **Loading**: Initial/skeleton behavior (never block cached local SSOT data unnecessarily).
- **Content**: Primary layout using `MaterialTheme` tokens.
- **Empty**: Empty-state illustration/copy & primary CTA.
- **Error**: Localized `UiText` mapping for `DataError` and validation errors.
- **Accessibility**: Key `contentDescription`s and touch-target considerations.

# Project State — Living AI Context

> **AI Cold-Start Entrypoint**: Read this file first at the start of every session, and update it whenever a feature spec completes, a module is added, or an ADR is accepted.

---

## 1. Project Snapshot

- **App Name**: `<Your App Name>`
- **Package Root**: `com.app`
- **SDK Baseline**: JDK 21 LTS | `minSdk = 26` | `compileSdk = latest stable available` | `targetSdk = latest stable available`
- **Architecture**: Core + Feature Onion Architecture | Mandatory `UseCase` Mediation | MVI-Lite | Local-First (Room SSOT + Outbox + WorkManager)
- **Key Stack**: Kotlin, Coroutines/Flow, Koin Constructor DSL, Jetpack Compose, Material 3 (`MaterialTheme`), Navigation 3, Room, Jetpack DataStore, File Storage, Retrofit + OkHttp + Kotlinx Serialization

---

## 2. Module Registry

| Module | Type | Responsibility | Status |
| :--- | :--- | :--- | :--- |
| `:app` | Application | Root Koin graph, Navigation 3 `NavDisplay`, `WorkManager` init | Planned / Active |
| `:core:domain` | Pure Kotlin | `Result<D, E>`, `Error`, `DataError`, `AppDispatchers` | Planned / Active |
| `:core:data` | Android Lib | Retrofit/OkHttp builders, Room DB + `SyncOutboxEntity`, DataStore, File I/O, `safeApiCall` | Planned / Active |
| `:core:ui` | Compose Lib | `designsystem` package (`components`, `color`, `theme`, `typography`), `UiText`, `ObserveAsEvents`, a11y helpers | Planned / Active |

*(Add `:feature:<name>:{domain,data,presentation}` rows as features are created.)*

---

## 3. Active Feature Specs (In Flight)

| Feature Slug | Spec Path | Tasks Path | Current Slice | Owner / Notes |
| :--- | :--- | :--- | :--- | :--- |
| *(None yet)* | — | — | — | Start via SDD playbook |

---

## 4. Completed Specs & Accepted ADRs

### Completed Specs
- *(None yet)*

### Accepted ADRs
- **Baseline Framework (v1.0)**: Core + Feature Onion Architecture, mandatory UseCases, Koin Constructor DSL, MVI-Lite, Navigation 3, Local-First Outbox Sync.

---

## 5. Known Tech Debt & Open Follow-Ups

- *(Record deferred edge cases, performance audits, or upcoming migrations here so context is never lost between sessions.)*

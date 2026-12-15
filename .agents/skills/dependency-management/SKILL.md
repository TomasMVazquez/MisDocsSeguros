---
name: dependency-management
description: >-
  Audits, adds, and updates Android libraries, Gradle plugins, and SDK versions
  safely in gradle/libs.versions.toml and build-logic convention plugins.
---

# Safe Dependency & Android Platform Update Playbook

> **YELLOW-Zone Gate**: Modifying `gradle/libs.versions.toml` or `build-logic/` ALWAYS requires explicit developer approval before editing files.

---

## Step 1: Pre-Proposal Compatibility Audit

Before proposing any new dependency or version upgrade, check:
1. **Necessity (YAGNI)**: Can this be solved cleanly with Kotlin stdlib, Coroutines/Flow, or an already-installed library?
2. **Ecosystem Alignment**:
   - **Kotlin ↔ KSP**: KSP prefix MUST match the exact Kotlin compiler version (or use KSP2 decoupled versioning compatible with your Kotlin 2.x release).
   - **AGP ↔ Gradle Wrapper**: Verify minimum required Gradle version in `gradle-wrapper.properties`.
   - **Compose BOM ↔ Kotlin Compose Compiler**: Ensure the Kotlin plugin's bundled Compose compiler matches Compose runtime expectations.
   - **Navigation 3 (`androidx.navigation3`)**: Keep `navigation3-runtime` and `navigation3-ui` (and lifecycle ViewModel navigation integrations) on aligned versions.
   - **Room (`androidx.room`)**: Verify KSP room-compiler parity and check release notes for schema generation changes.
   - **Koin (`koin-bom`) & OkHttp (`okhttp-bom`)**: Prefer upgrading BOM versions rather than overriding individual artifact versions.
3. **Maintenance & Footprint**: Prefer official Jetpack / Kotlinx / well-maintained KMP-friendly libraries; check method count, R8 compatibility, and license (Apache 2.0 / MIT).

---

## Step 2: Present Approval Proposal to Developer

Present a concise table before touching any Gradle file:

| Coordinate / Bundle | Current | Proposed | Reason & Breaking-Change Check |
| :--- | :--- | :--- | :--- |
| `room` | `2.7.x` | `2.8.x` | Fixes invalidation tracker bug; zero schema migration changes required |

Wait for explicit confirmation.

---

## Step 3: Atomic Catalog & Convention Update

1. Update version keys, `[libraries]`, `[bundles]`, and `[plugins]` inside `gradle/libs.versions.toml` using consistent kebab-case aliases.
2. If the library belongs to a standard architectural layer (e.g., available to all `:feature:*:presentation` modules), wire it inside the corresponding `build-logic` convention plugin rather than repeating it across feature `build.gradle.kts` files.
3. Check whether consumer R8 / ProGuard rules are needed (Retrofit + Kotlinx Serialization keep rules are typically bundled, but verify reflection-free serialization via `kotlinx.serialization` descriptors).

---

## Step 4: Verification Loop

Run the following checks sequentially after updating:
1. `./gradlew help` — Confirms `libs.versions.toml` syntax and `build-logic` compilation.
2. `./gradlew testDebugUnitTest` — Runs all `:domain`, `:data`, `:presentation`, and `:app` Koin `verify()` unit tests.
3. `./gradlew assembleDebug` — Confirms Compose compiler, Room KSP codegen, R8/resource merging, and manifest merging succeed cleanly.
4. Update `docs/context/PROJECT_STATE.md` (and create an ADR in `docs/adr/` when introducing or replacing a major architectural library).

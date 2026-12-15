# Build Logic & Dependency Governance (`build-logic/AGENTS.md`)

> **Permission Reminder**: Editing any file inside `build-logic/`, root `build.gradle.kts`, `settings.gradle.kts`, or `gradle/libs.versions.toml` is a **YELLOW-zone action**—always ask explicit developer approval before writing changes.

---

## 1. Core Principles

1. **Single Version Source of Truth**: Every dependency, BOM, and Gradle plugin coordinate MUST reside in `gradle/libs.versions.toml`. Hardcoded version strings or raw `"group:artifact:version"` literals inside module `build.gradle.kts` files are strictly forbidden.
2. **Thin Feature Gradle Scripts**: Feature modules apply preconfigured convention plugins from `build-logic` and declare module-to-module project dependencies (`implementation(projects.feature.tasks.domain)`) — plus explicit single-artifact catalog aliases like `implementation(libs.tink.android)` **only** when a module encrypts sensitive tokens/secrets. Feature `build.gradle.kts` files MUST stay under 25 lines.
3. **Enable Typesafe Project Accessors**: Keep `enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")` active in `settings.gradle.kts`.
4. **Bounded-Domain Module Granularity (Zero Empty Modules)**: Group cohesive screens belonging to the same business domain inside one `:feature:<name>:{domain,data,presentation}` triad (e.g., list, detail, and editor screens inside `:feature:notes` — **never** create 3 Gradle modules per individual screen). Omit `:feature:<name>:data` entirely when `Feature Footprint` is `UI_ONLY` (`YAGNI`).
5. **Zero Transitive Leakage from `:core:data` (`implementation` Only)**: Inside `:core:data` (and opt-in capability plugins), declare Room, DataStore/Tink, Retrofit/OkHttp, and WorkManager strictly with **`implementation(...)` — NEVER `api(...)`**. Because `convention.android.feature.data` depends on `:core:data`, using `implementation(...)` guarantees `:feature:*:data` modules only compile against infrastructure they explicitly opt into via `build-logic` plugins.

---

## 2. Standard Convention Plugins (`build-logic`)

Maintain the following convention plugins so every Onion module inherits identical SDK targets (`minSdk = 26`, and `compileSdk` / `targetSdk` set to the **latest stable Android SDK available** in `gradle/libs.versions.toml`), Kotlin compiler options (`JvmTarget.JVM_21`), **Java 21 LTS** toolchain (`JavaVersion.VERSION_21` / `jvmToolchain(21)`), and test runners:

| Plugin ID | Applied To | Configures |
| :--- | :--- | :--- |
| `convention.kotlin.domain` | `:core:domain`, `:feature:*:domain` | Pure `org.jetbrains.kotlin.jvm` library (no Android plugin!), `jvmToolchain(21)`, `kotlinx-coroutines-core`, JUnit + `kotlinx-coroutines-test`, `tasks.register("testDebugUnitTest") { dependsOn("test") }` alias, and **Kotlinx Kover (`minBound(80)` — 80% minimum coverage)**. Enforces zero `android.*` classpath access. |
| `convention.android.library` | `:core:data`, shared Android libs | `com.android.library`, `minSdk = 26`, `compileSdk = latest stable`, `JavaVersion.VERSION_21` & `JvmTarget.JVM_21`, **Kotlinx Kover** (exclusion filters for generated/DI/Composable code live in the `:app` aggregate, `AndroidApplicationConventionPlugin`), consumer ProGuard rules, unit test defaults. |
| `convention.android.compose` | `:core:ui` | Composes `convention.android.library` + Compose Compiler plugin + Compose BOM + Material 3 + UI Tooling Preview (`debugImplementation` for UI Tooling). |
| `convention.android.feature.data` | `:feature:*:data` | **Archetype-neutral base**: Composes `convention.android.library` + Koin core/android + `:core:domain` & `:core:data` ONLY (**never** pre-bundles Room, DataStore, Retrofit/OkHttp, or WorkManager). |
| `convention.android.room` *(Opt-in)* | `:core:data`, `:feature:*:data` (`LOCAL_ONLY`, `CACHED_READ_ONLY`, `OFFLINE_FIRST_OUTBOX`) | KSP plugin + `implementation` of `room-runtime` & `room-ktx` + `ksp` `room-compiler` + `room { schemaDirectory("$projectDir/schemas") }`. |
| `convention.android.datastore` *(Opt-in)* | `:core:data`, `:feature:*:data` (settings, cursors, or token stores) | Kotlinx Serialization compiler plugin (`org.jetbrains.kotlin.plugin.serialization`) + `implementation` of `datastore-preferences`, Typed DataStore (`datastore`), and `kotlinx-serialization-json`. **Does NOT bundle Tink** — add `implementation(libs.tink.android)` explicitly only in modules encrypting auth tokens/secrets. |
| `convention.android.remote` *(Opt-in)* | `:core:data`, `:feature:*:data` (`ONLINE_TRANSACTIONAL`, `CACHED_READ_ONLY`, `OFFLINE_FIRST_OUTBOX`) | Kotlinx Serialization plugin + `implementation` of `kotlinx-serialization-json`, `Retrofit`, and `OkHttp` BOM bundle. |
| `convention.android.work` *(Opt-in)* | `:core:data`, `:feature:*:data` (`OFFLINE_FIRST_OUTBOX`), `:app` (when sync used) | `implementation` of `androidx.work:work-runtime-ktx` + `io.insert-koin:koin-androidx-workmanager`. |
| `convention.android.feature.presentation` | `:feature:*:presentation` | Composes `convention.android.compose` + Lifecycle Runtime Compose + ViewModel + Navigation 3 + Koin Compose ViewModel + `:core:domain` & `:core:ui`. |
| `convention.android.application` | `:app` | `com.android.application`, `targetSdk = latest stable`, explicit `debug` (**not applied yet in this project**: postponed to INI-2, `docs/framework/revision-v1.3.4.md` point 8) (`.debug` / `-debug` suffixes, debuggable, non-minified) and `release` (`isDebuggable = false`, R8 full mode + resource shrinking) `buildTypes`, packaging exclusions, Koin + Navigation 3 host wiring, `testImplementation(libs.konsist)` for mechanical `ArchitectureBoundaryTest`, plus **Kotlinx Kover root/merged aggregation enforcing `minBound(70)` (70% global coverage)**. |

---

## 3. Canonical Module & Application `build.gradle.kts` Blueprints

### `:feature:tasks:domain/build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.convention.kotlin.domain)
}

dependencies {
    api(projects.core.domain)
}
```

### `:feature:<domain>:data/build.gradle.kts` (Opt-In Plugins by Data Archetype)
Apply `convention.android.feature.data` plus **only** the capability plugins matching the feature's approved Data Archetype:
- **`LOCAL_ONLY`**: `convention.android.feature.data` + `convention.android.room` and/or `convention.android.datastore` (zero `remote` or `work`)
- **`ONLINE_TRANSACTIONAL`**: `convention.android.feature.data` + `convention.android.remote` (+ `convention.android.datastore` and `implementation(libs.tink.android)` **only** when persisting encrypted auth tokens; zero `room` or `work`)
- **`CACHED_READ_ONLY`**: `convention.android.feature.data` + `convention.android.room` (or `datastore`) + `convention.android.remote` (zero `work`)
- **`OFFLINE_FIRST_OUTBOX`**: `convention.android.feature.data` + `convention.android.room` + `convention.android.remote` + `convention.android.work` (+ `convention.android.datastore` if sync cursors use DataStore)

#### Example A — `LOCAL_ONLY` (`:feature:settings:data/build.gradle.kts`)
```kotlin
plugins {
    alias(libs.plugins.convention.android.feature.data)
    alias(libs.plugins.convention.android.datastore)
}

android {
    namespace = "com.app.feature.settings.data"
}

dependencies {
    implementation(projects.feature.settings.domain)
}
```

#### Example B — `ONLINE_TRANSACTIONAL` (`:feature:auth:data/build.gradle.kts`)
```kotlin
plugins {
    alias(libs.plugins.convention.android.feature.data)
    alias(libs.plugins.convention.android.remote)
    alias(libs.plugins.convention.android.datastore) // Token store only
}

android {
    namespace = "com.app.feature.auth.data"
}

dependencies {
    implementation(projects.feature.auth.domain)
    implementation(libs.tink.android) // Explicit opt-in for encrypted auth tokens
}
```

#### Example C — `OFFLINE_FIRST_OUTBOX` (`:feature:tasks:data/build.gradle.kts`)
```kotlin
plugins {
    alias(libs.plugins.convention.android.feature.data)
    alias(libs.plugins.convention.android.room)
    alias(libs.plugins.convention.android.remote)
    alias(libs.plugins.convention.android.work)
}

android {
    namespace = "com.app.feature.tasks.data"
}

dependencies {
    implementation(projects.feature.tasks.domain)
}
```

### `:feature:tasks:presentation/build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.convention.android.feature.presentation)
}

android {
    namespace = "com.app.feature.tasks.presentation"
}

dependencies {
    implementation(projects.feature.tasks.domain)
}
```

### `:app` / `convention.android.application` — Explicit `debug` & `release` `buildTypes`
Always configure **both** `debug` and `release` `buildTypes` explicitly on `ApplicationExtension` (inside `convention.android.application`, extending in `:app/build.gradle.kts` only when attaching release signing). Use `getByName(...)` so AGP's built-in containers are configured rather than re-created. **NEVER** declare `applicationIdSuffix`, `versionNameSuffix`, or `isShrinkResources` inside `com.android.library` modules (AGP propagates the active variant from `:app` to library modules automatically):

```kotlin
buildTypes {
    getByName("debug") {
        isDebuggable = true
        isMinifyEnabled = false
        isShrinkResources = false
        applicationIdSuffix = ".debug"
        versionNameSuffix = "-debug"
    }

    getByName("release") {
        isDebuggable = false
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
    }
}
```

---

## 4. Safe Dependency & Android SDK Update Rules

1. **Aligned Ecosystem Matrix**: Never bump Kotlin, KSP, AGP, Compose BOM, Room, or Navigation 3 in isolation without verifying cross-version compatibility (especially `kotlin` ↔ `ksp` version alignment).
2. **Prefer BOMs Where Official**: Use `compose-bom`, `koin-bom`, and `okhttp-bom` via `platform(...)` in convention plugins so artifacts within a family never drift out of sync.
3. **Post-Change Verification**: After developer approval and updating `libs.versions.toml` or `build-logic`:
   - Run `./gradlew help` to validate Gradle sync and convention plugin compilation.
   - Run `./gradlew testDebugUnitTest koverVerify` across all modules to verify `:domain` + Android unit tests, `:app` `KoinGraphVerificationTest` (`verify()`), `:app` `ArchitectureBoundaryTest` (`Konsist`), and coverage thresholds (**80% `:domain` / 70% global**) pass.
   - Document major architectural or library migrations in `docs/adr/`.

# Build Logic & Dependency Governance (`build-logic/AGENTS.md`)

> **Permission Reminder**: Editing any file inside `build-logic/`, root `build.gradle.kts`, `settings.gradle.kts`, or `gradle/libs.versions.toml` is a **YELLOW-zone action**—always ask explicit developer approval before writing changes.

---

## 1. Core Principles

1. **Single Version Source of Truth**: Every dependency, BOM, and Gradle plugin coordinate MUST reside in `gradle/libs.versions.toml`. Hardcoded version strings or raw `"group:artifact:version"` literals inside module `build.gradle.kts` files are strictly forbidden.
2. **Thin Feature Gradle Scripts**: Feature modules apply preconfigured convention plugins from `build-logic` and declare only module-to-module project dependencies (`implementation(projects.feature.tasks.domain)`). Feature `build.gradle.kts` files MUST stay under 25 lines.
3. **Enable Typesafe Project Accessors**: Keep `enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")` active in `settings.gradle.kts`.

---

## 2. Standard Convention Plugins (`build-logic`)

Maintain the following convention plugins so every Onion module inherits identical SDK targets (`minSdk = 26`, and `compileSdk` / `targetSdk` set to the **latest stable Android SDK available** in `gradle/libs.versions.toml`), Kotlin compiler options (`JvmTarget.JVM_21`), **Java 21 LTS** toolchain (`JavaVersion.VERSION_21` / `jvmToolchain(21)`), and test runners:

| Plugin ID | Applied To | Configures |
| :--- | :--- | :--- |
| `convention.kotlin.domain` | `:core:domain`, `:feature:*:domain` | Pure `org.jetbrains.kotlin.jvm` library (no Android plugin!), `jvmToolchain(21)`, `kotlinx-coroutines-core`, JUnit + `kotlinx-coroutines-test`, `tasks.register("testDebugUnitTest") { dependsOn("test") }` alias, and **Kotlinx Kover (`minBound(80)` — 80% minimum coverage)**. Enforces zero `android.*` classpath access. |
| `convention.android.library` | `:core:data`, shared Android libs | `com.android.library`, `minSdk = 26`, `compileSdk = latest stable`, `JavaVersion.VERSION_21` & `JvmTarget.JVM_21`, **Kotlinx Kover** (exclusion filters for generated/DI/Composable code live in the `:app` aggregate, `AndroidApplicationConventionPlugin`), consumer ProGuard rules, unit test defaults. |
| `convention.android.compose` | `:core:ui` | Composes `convention.android.library` + Compose Compiler plugin + Compose BOM + Material 3 + UI Tooling Preview (`debugImplementation` for UI Tooling). |
| `convention.android.room` | `:core:data`, `:feature:*:data` | KSP plugin + `room-runtime` + `room-ktx` + `room-compiler` + `room { schemaDirectory("$projectDir/schemas") }`. |
| `convention.android.feature.data` | `:feature:*:data` | Composes `convention.android.library` + Kotlinx Serialization + Koin core/android + WorkManager + Retrofit/OkHttp bundles + `:core:domain` & `:core:data`. |
| `convention.android.feature.presentation` | `:feature:*:presentation` | Composes `convention.android.compose` + Lifecycle Runtime Compose + ViewModel + Navigation 3 + Koin Compose ViewModel + `:core:domain` & `:core:ui`. |
| `convention.android.application` | `:app` | `com.android.application`, `targetSdk = latest stable`, explicit `debug` (`.debug` / `-debug` suffixes, debuggable, non-minified) and `release` (`isDebuggable = false`, R8 full mode + resource shrinking) `buildTypes`, packaging exclusions, Koin + Navigation 3 host wiring, plus **Kotlinx Kover root/merged aggregation enforcing `minBound(70)` (70% global coverage)**. |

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

### `:feature:tasks:data/build.gradle.kts`
```kotlin
plugins {
    alias(libs.plugins.convention.android.feature.data)
    alias(libs.plugins.convention.android.room)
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
   - Run `./gradlew testDebugUnitTest koverVerify` across all modules to verify `:domain` + Android unit tests, Koin `verify()`, and coverage thresholds (**80% `:domain` / 70% global**) pass.
   - Document major architectural or library migrations in `docs/adr/`.

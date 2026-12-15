---
name: android-ci-cd-github-actions
description: >-
  Configures GitHub Actions CI/CD pipelines for Native Android Onion Architecture —
  continuous verification on develop and main (JDK 21 LTS, domain/Android unit tests,
  Koin verify(), Kotlinx Kover 80% domain / 70% global coverage gates, lint,
  debug build), plus manual tag-triggered (v*.*.*) release
  deployment verified against main that builds signed artifacts once and publishes
  to Google Play Internal Track and GitHub Releases, with strict RED-zone secret
  handling. Trigger on phrases like "GitHub Actions", "CI/CD", "workflow yml", "koverVerify", "coverage gate",
  "Play Store internal track", "GitHub Release", "release signing", "tag release",
  or "pipeline".
---

# Native Android CI/CD with GitHub Actions

> **YELLOW-Zone Gate**: Creating or modifying `.github/workflows/*.yml`, Kover/Gradle configs, signing blocks in `:app/build.gradle.kts`, or R8 configuration ALWAYS requires explicit developer approval before writing changes.
>
> **RED-Zone Secret Rule**: **NEVER** commit `.jks` / `.keystore` files, `keystore.properties`, or Google Play Service Account JSON files into Git. All signing and store credentials live exclusively in **GitHub Actions Secrets** and are decoded only into `${{ runner.temp }}` during release jobs.

---

## 1. Pipeline Topology (`develop` Integration + Protected `main` Tag Releases)

> **Branching & Manual Release Policy**:
> 1. **Day-to-day work**: Feature and fix branches (`feat/*`, `fix/*`, `refactor/*`, `chore/*`) branch from `develop` and merge into `develop` via Pull Request.
> 2. **Protected `main`**: `main` mirrors released production-ready milestones only. Merging to `develop` or `main` **NEVER** deploys to Google Play automatically.
> 3. **Manual Release Flow (2 steps)**: Merge a Pull Request `develop → main`, then manually create and push a semantic version tag on `main` (`git checkout main && git pull && git tag v1.0.0 && git push origin v1.0.0`). `cd-release.yml` verifies the tagged commit belongs to `main` before building or publishing.
>
> **Mandatory Gates**: every workflow enforces **100% passing tests AND Kotlinx Kover coverage gates (`>= 80%` in `:domain` modules and `>= 70%` global aggregated)** before succeeding or publishing.

| Workflow File | Trigger | Purpose & Target |
| :--- | :--- | :--- |
| `.github/workflows/ci.yml` | `pull_request` & `push` → `develop`, `main` | Runs unit tests (`:domain`, `:data`, `:presentation`), `:app` `KoinGraphVerificationTest`, **`koverVerify` (`80%` `:domain` / `70%` global)**, `lintDebug`, and `assembleDebug`. |
| `.github/workflows/cd-release.yml` | Manual `push` tag `v*.*.*` (on `main`) | Verifies tag commit is on `main`, runs unit test + `koverVerify` gate, builds R8-minified signed `.aab` + `.apk` **once**, uploads `.aab` + `mapping.txt` to **Google Play Internal Track** (`internal`), and publishes a **GitHub Release**. *(Never use Firebase App Distribution.)* |

---

## 2. Required GitHub Repository Secrets

Document these 5 secrets for the developer to add under **GitHub Repo → Settings → Secrets and variables → Actions**:

| Secret Name | Description |
| :--- | :--- |
| `SIGNING_KEYSTORE_BASE64` | Base64 string of the upload `.jks` keystore (`base64 -w 0 upload-keystore.jks` or `[Convert]::ToBase64String([IO.File]::ReadAllBytes("upload-keystore.jks"))`) |
| `SIGNING_STORE_PASSWORD` | Keystore password |
| `SIGNING_KEY_ALIAS` | Upload key alias |
| `SIGNING_KEY_PASSWORD` | Upload key password |
| `PLAY_SERVICE_ACCOUNT_JSON` | Raw JSON contents of the Google Cloud Service Account linked to Google Play Console (granted *Release to testing tracks* permission) |

---

## 3. Environment-Safe Signing & `versionCode` in `:app/build.gradle.kts`

Configure `:app` with explicit `debug` (side-by-side installable via `.debug` suffix) and `release` `buildTypes` so local builds work out-of-the-box without release secrets, while CI injects credentials via environment variables and guarantees monotonically increasing `versionCode`s for Google Play:

```kotlin
// Inside :app/build.gradle.kts -> android { ... }
val ciVersionCode = providers.gradleProperty("versionCodeOverride")
    .map { it.toInt() }
    .orNull

defaultConfig {
    versionCode = ciVersionCode ?: 1
    versionName = providers.gradleProperty("versionNameOverride").orNull ?: "1.0.0"
}

signingConfigs {
    create("release") {
        val keystorePath = System.getenv("SIGNING_STORE_FILE")
        if (!keystorePath.isNullOrBlank()) {
            storeFile = file(keystorePath)
            storePassword = System.getenv("SIGNING_STORE_PASSWORD")
            keyAlias = System.getenv("SIGNING_KEY_ALIAS")
            keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
        }
    }
}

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
        if (!System.getenv("SIGNING_STORE_FILE").isNullOrBlank()) {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

---

## 3.5 Mandatory Test & Coverage Configuration (`Kotlinx Kover`)

1. **Include Pure JVM `:domain` Tests in `testDebugUnitTest`**:
   Inside `build-logic`'s `convention.kotlin.domain` plugin, register an alias task AND enforce the **80% `:domain` coverage threshold**:
   ```kotlin
   tasks.register("testDebugUnitTest") {
       dependsOn("test")
   }

   kover {
       reports {
           total {
               verify {
                   rule("Domain 80% Minimum Coverage") {
                       minBound(80)
                   }
               }
           }
       }
   }
   ```
2. **Global 70% Aggregated Coverage Gate (Root / `:app`)**:
   Aggregate all modules with `dependencies { kover(projects....) }` and exclude autogenerated/declarative UI boilerplate so coverage measures real domain, data, and ViewModel logic:
   ```kotlin
   kover {
       reports {
           filters {
               excludes {
                   annotatedBy(
                       "androidx.compose.runtime.Composable",
                       "androidx.compose.ui.tooling.preview.Preview"
                   )
                   classes(
                       "*ComposableSingletons*",
                       "*_Impl*",
                       "*BuildConfig*",
                       "*.di.*",
                       "*.navigation.*",
                       "*.designsystem.*"
                   )
               }
           }
           total {
               verify {
                   rule("Global 70% Minimum Coverage") {
                       minBound(70)
                   }
               }
           }
       }
   }
   ```

---

## 4. Workflow 1: Continuous Integration on `develop` & `main` (`.github/workflows/ci.yml`)

```yaml
name: Android CI

on:
  push:
    branches: [ develop, main ]
  pull_request:
    branches: [ develop, main ]

concurrency:
  group: ci-${{ github.workflow }}-${{ github.ref }}
  cancel-in-progress: true

permissions:
  contents: read

jobs:
  verify:
    name: Test, Lint & Assemble Debug
    runs-on: ubuntu-latest
    timeout-minutes: 25

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up JDK 21 LTS
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'

      - name: Setup Gradle with caching
        uses: gradle/actions/setup-gradle@v4

      - name: Run Domain, Data, Presentation & Koin verify() Unit Tests
        run: ./gradlew testDebugUnitTest --continue

      - name: Verify Coverage Thresholds (80% Domain / 70% Global)
        run: ./gradlew koverVerify koverHtmlReport

      - name: Run Android Lint
        run: ./gradlew lintDebug

      - name: Verify Debug APK Assembly
        run: ./gradlew assembleDebug

      - name: Upload Test, Coverage & Lint Reports on Failure
        if: failure()
        uses: actions/upload-artifact@v4
        with:
          name: ci-failure-reports
          path: |
            **/build/reports/tests/**
            **/build/reports/kover/**
            **/build/reports/lint-results-*.html
          retention-days: 7
```

---

## 5. Workflow 2: Manual Tag (`v*.*.*` on `main`) → Google Play Internal Track & GitHub Release (`.github/workflows/cd-release.yml`)

> **First-Upload Caveat**: Google Play Console requires the **very first `.aab`** of a brand-new app ID to be uploaded manually once in Play Console before the Publishing API allows automated uploads. If the app is still in `Draft` status on Play Console, set `status: draft` instead of `status: completed`. Once verified on the `internal` track, promote the release manually to Production in Google Play Console.

```yaml
name: CD — Release on Tag (Play Internal + GitHub Release)

on:
  push:
    tags:
      - 'v*.*.*'

concurrency:
  group: cd-release-${{ github.ref_name }}
  cancel-in-progress: false

permissions:
  contents: write

jobs:
  release:
    name: Verify main Ancestry, Build Signed Artifacts & Publish Release
    runs-on: ubuntu-latest
    timeout-minutes: 30

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4
        with:
          fetch-depth: 0

      - name: Verify Tag Belongs to main Branch
        run: |
          git fetch --no-tags origin main:refs/remotes/origin/main
          if ! git merge-base --is-ancestor HEAD refs/remotes/origin/main; then
            echo "::error::Release tag ${GITHUB_REF_NAME} must point to a commit on 'main'. Merge 'develop' into 'main' via PR before tagging."
            exit 1
          fi

      - name: Set up JDK 21 LTS
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'

      - name: Setup Gradle with caching
        uses: gradle/actions/setup-gradle@v4

      - name: Extract SemVer from Tag
        id: version
        run: echo "name=${GITHUB_REF_NAME#v}" >> "$GITHUB_OUTPUT"

      - name: Run Unit, Koin Graph & Coverage (80% Domain / 70% Global) Gate
        run: ./gradlew testDebugUnitTest koverVerify

      - name: Decode Upload Keystore
        env:
          KEYSTORE_BASE64: ${{ secrets.SIGNING_KEYSTORE_BASE64 }}
        run: |
          echo "$KEYSTORE_BASE64" | base64 --decode > "${{ runner.temp }}/upload-keystore.jks"

      - name: Build Signed Release APK & AAB
        env:
          SIGNING_STORE_FILE: ${{ runner.temp }}/upload-keystore.jks
          SIGNING_STORE_PASSWORD: ${{ secrets.SIGNING_STORE_PASSWORD }}
          SIGNING_KEY_ALIAS: ${{ secrets.SIGNING_KEY_ALIAS }}
          SIGNING_KEY_PASSWORD: ${{ secrets.SIGNING_KEY_PASSWORD }}
        run: >
          ./gradlew :app:assembleRelease :app:bundleRelease
          -PversionCodeOverride=${{ github.run_number }}
          -PversionNameOverride=${{ steps.version.outputs.name }}

      - name: Upload AAB to Google Play Internal Track
        uses: r0adkll/upload-google-play@v1
        with:
          serviceAccountJsonPlainText: ${{ secrets.PLAY_SERVICE_ACCOUNT_JSON }}
          packageName: com.app # Replace with actual applicationId
          releaseFiles: app/build/outputs/bundle/release/app-release.aab
          track: internal
          status: completed
          mappingFile: app/build/outputs/mapping/release/mapping.txt

      - name: Publish GitHub Release
        uses: softprops/action-gh-release@v3
        with:
          generate_release_notes: true
          files: |
            app/build/outputs/apk/release/app-release.apk
            app/build/outputs/bundle/release/app-release.aab
            app/build/outputs/mapping/release/mapping.txt

      - name: Delete Temporary Keystore
        if: always()
        run: rm -f "${{ runner.temp }}/upload-keystore.jks"
```

---

## 6. Checklist: Setting Up CI/CD on a Project

- [ ] Request developer **YELLOW-zone approval** before adding `.github/workflows/*.yml` or editing `:app/build.gradle.kts` signing configs.
- [ ] Replace `packageName: com.app` in `cd-release.yml` with the project's real `applicationId`.
- [ ] Confirm `.gitignore` excludes `*.jks`, `*.keystore`, `keystore.properties`, and `service-account*.json`.
- [ ] Verify `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` passes locally before committing workflows.
- [ ] Recommend enabling **GitHub Branch Protection** on `main` (and `develop`) requiring Pull Requests + passing `Android CI` checks.
- [ ] Provide the developer the checklist of the 5 GitHub Actions Secrets to configure in GitHub Settings, and remind them of the release flow: merge PR `develop → main`, then push a `v*.*.*` tag on `main`.

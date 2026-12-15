# Project State — Living AI Context

> **AI Cold-Start Entrypoint**: Read this file first at the start of every session, and update it whenever a feature spec completes, a module is added, or an ADR is accepted.

---

## 1. Project Snapshot

- **App Name**: `MisDocsSeguros`
- **Package Root / Application ID**: `com.applications.toms.misdocsseguros`
- **Purpose**: guardar, escanear y compartir con marca de agua documentos personales, cifrados y solo en el móvil (`docs/vision.md`).
- **SDK Baseline**: JDK 21 LTS (toolchain) | `minSdk = 26` | `compileSdk = 37.2` | `targetSdk = 37`
- **Build**: Gradle 9.8.1 | AGP 9.5.3 (built-in Kotlin) | Kotlin 2.5.0 | KSP 2.3.15 — versions in `gradle/libs.versions.toml`, approved 2026-12-05
- **Framework**: General Framework IA **v1.3.7** (v1.3.7 adopted 2026-12-13, sprint 12: strings and icons only in `:core:ui`, `docs/framework/revision-v1.3.7.md`; v1.3.5 from 2026-12-09, sprint 7; decisions in `docs/framework/revision-v1.3.5.md`, earlier reviews `revision-v1.3.4.md` and `revision-v1.2.1.md`): Iterative TDD on behavioral code, mandatory skill index (`AGENTS.md` §6), triage Tier S/M/L, `LOCAL_ONLY` data archetype, `given …, when …, then …` tests, Kover gates (≥ 80 % `:domain`, ≥ 70 % global in `:app`, Kover 0.9.11), Konsist `ArchitectureBoundaryTest` in `:app` (Konsist 0.18.1), presentation screens in `screens/<screen>/` (`interactions/`, `mappers/`, `components/`, `<Screen>Screen` + `<Screen>Content`), Composable signature caps (> 3 data → `data class`, ≥ 3 event lambdas → `sealed class` + one `onAction`; not counting `modifier`, `screenState`, `viewModel` or `remember*State` factories; checked by Konsist).
- **Architecture**: Core + Feature Onion | Mandatory `UseCase` Mediation | MVI-Lite (ADR-0008) | Local-only: Room SSOT + DataStore + Files, **no network, Outbox or WorkManager** (ADR-0002)
- **Key Stack**: Kotlin, Coroutines/Flow, Koin Constructor DSL, Jetpack Compose (BOM 2026.12.00), Material 3, Navigation 3 1.2.2, Room 2.8.5 + SQLCipher 4.21.0, AES-GCM file encryption, Coil 3.7.0 (local images only), DataStore 1.3.0, File Storage
- **Local build note**: Android Studio creates `local.properties` on first sync; from a terminal set `ANDROID_HOME` and a JDK 17+ `JAVA_HOME` (JDK 21 toolchain is auto-downloaded via foojay if missing). The Gradle daemon runs on JDK 21 fixed by `gradle/gradle-daemon-jvm.properties` (Daemon JVM criteria, HU-9); update it only with `./gradlew updateDaemonJvm --jvm-version=<N>`. CI: `.github/workflows/ci.yml`; same checks locally with `./gradlew testDebugUnitTest koverVerify lintDebug assembleDebug` (`:core:domain` tests now run under `testDebugUnitTest` through the convention alias).

- **Active sprint**: sprint 16 closing in `sprint/16` (29eed3b) on 2026-12-15: INI-6 Play Store preparation done (icon HU-37, release build HU-38, privacy policy and terms HU-39, store listing HU-40, publishing guide HU-41, README/ADR chore) = 13 pts, plus DEF-18 to DEF-20; manual joint test all OK. MVP closed in code. Waiting for Toms' OK to open `sprint/16` → `develop`, then `develop` → `main` (GitHub Pages) and the Play Console publication. Next: business + PO review meeting to validate the MVP before phase 2 (INI-7, INI-8); no stories planned until then.

- **Estado del proceso** (ver `ORCHESTRATOR.md`):
  - Fase actual: Fase 3 · sprint 7 cerrado el 2026-12-09 (PR #39); sprint 8 cerrado el 2026-12-10 (PR #44).
  - Puertas aprobadas: go de la visión (2026-12-05); prioridades del roadmap (2026-12-05); identidad y sistema de diseño (2026-12-05); arquitectura, ADR y README, sprint 0 (2026-12-05); sprint 1 cerrado; sprint 2: HU-3, HU-8, HU-5 y HU-9 fusionadas y con QA por historia registrado; QA del sprint aprobado, retrospectiva hecha y sprint 2 cerrado (2026-12-07); sprint 3 confirmado por Toms (2026-12-08); HU-6 (PR #14) y HU-2 (PR #15) fusionadas en `sprint/03` con revisión y QA (a); QA del sprint 3 aprobado (CI del PR #16 en verde) y retrospectiva hecha (2026-12-08); PR #16 fusionado y sprint 3 cerrado (2026-12-08); sprint 4 confirmado por Toms con 6 puntos (2026-12-08); revisión del framework v1.2.1 fusionada en `sprint/04` (PR #17, 2026-12-08); paquete `navigation` de la biblioteca fusionado (PR #18, 2026-12-08); HU-7 fusionada con QA (a) 4/4 (PR #19, 2026-12-08); HU-4 fusionada con QA (a) 2/3, TC-2 pendiente hasta INI-6 (PR #20, 2026-12-08); QA del sprint 4 aprobado (CI del PR #21 en verde, primera con `koverVerify`) y retrospectiva hecha (2026-12-08); PR #21 fusionado y sprint 4 cerrado (2026-12-08). Historias de INI-3, mockups de HU-10/HU-18 y sprint 5 confirmados por Toms (2026-12-08). HU-10 (PR #22), HU-18 (PR #23) y HU-11 (PR #24) fusionadas en `sprint/05`; pruebas manuales conjuntas OK, QA del sprint 5 aprobado (CI del PR #25), retrospectiva hecha y PR #25 fusionado: sprint 5 cerrado (2026-12-08).
  - HU-15 (eliminar un documento): spec aprobado por Toms (2026-12-09), RED → GREEN en la nube (103/103), en revisión en la rama `HU-15-eliminar-documento`.
  - HU-16 (crear una categoría propia): spec aprobado por Toms (2026-12-09, incluida la migración de Room 1→2), RED → GREEN en la nube (dominio 38, datos 38, presentación 64, Konsist 5), rama `HU-16-crear-categoria-propia`; pendiente de revisión, QA (a) y de la compilación local de Toms con el `2.json`.
  - HU-17 (renombrar y eliminar categorías propias): spec y la «ñ» como letra propia aprobados por Toms (2026-12-09), RED → GREEN en la nube (dominio 57, datos 49, presentación 112, Konsist 24), sin cambios de Room (versión 2), rama `HU-17-renombrar-eliminar-categorias`; revisión sin bloqueantes y QA (a) automático hechos, PR a `sprint/07` abierto.
  - Sprint 8: HU-20 (PR #40), HU-21 (PR #41, sin cambios de Room), HU-22 (PR #42) y DEF-4 («✕» en el nombre de categoría, PR #43) fusionadas en `sprint/08` con revisión, QA (a) y pruebas manuales PASA (2026-12-10). HU-23 (foto de un documento) añadida a INI-4 junto al escaneo.
  - HU-14 (editar un documento): spec aprobado por Toms (2026-12-09), RED → GREEN en la nube (dominio 24, datos 36, presentación 54), en revisión en la rama `HU-14-editar-documento`.
  - QA del sprint (momento b) sobre `sprint/02`: aprobado el 2026-12-07 (CI en verde en PR #11; HU-9 TC-2 y TC-3 confirmados por Toms).
  - PR `sprint/02 → develop` (PR #11) fusionado el 2026-12-07 antes de cerrar el QA del sprint (desviación anotada en sprint-02.md).
  - Sprint 9 (INI-2 parte 1): framework v1.3.6, HU-24, HU-25 y HU-26 fusionadas; prueba manual conjunta PASA en `689a673` (2026-12-11). DEF-5 a DEF-8 cerrados; PR 54 → `develop` fusionado.
  - Sprint 10 (INI-2 parte 2): HU-27 (PR 55) y HU-28 (PR 56) fusionadas con DEF-9 a DEF-13 (PR 57 a 61); prueba manual conjunta PASA en `b195be5` (2026-12-11). Pendiente: PR `sprint/10` → `develop`.
  - Pendientes menores de sprints anteriores: HU-10 TC-7 (móvil casi lleno), HU-11 TC-4 y TC-5 (aceptados sin probar), HU-18 TC-4 y TC-5.

---

## 2. Module Registry

| Module | Type | Responsibility | Status |
| :--- | :--- | :--- | :--- |
| `build-logic` | Included build | 7 convention plugins (`convention.kotlin.domain`, `.android.library`, `.android.compose`, `.android.room`, `.android.feature.data` without network, `.android.feature.presentation`, `.android.application`) | Active (HU-1) |
| `:app` | Application | `MisDocsSegurosApp` (`startKoin`, no WorkManager), `MainActivity`, Navigation 3 `AppNavigationHost` starting on `LibraryKey` (HU-2), `KoinGraphVerificationTest`; JVM policy tests `ThemeTokensPolicyTest`, `ManifestPolicyTest`, `TranslationsPolicyTest`, `HardcodedTextPolicyTest`, `AccessibilityPolicyTest` (HU-7), `ThirdPartySdkPolicyTest` (HU-4, also scans `build-logic`); APK resources limited to en/es (`localeFilters`, HU-6) | Active (HU-1) |
| `:core:domain` | Pure Kotlin | `Error`, `Result<D, E>` + helpers, `EmptyResult`, `DataError.Local` (no `Network`, ADR-0002), `AppDispatchers` | Active (HU-1) |
| `:core:data` | Android Lib | `safeLocalCall`, `ErrorReporter` (Logcat only, no PII), `DefaultAppDispatchers`, `FileStorage` (relative paths under `filesDir`), Preferences DataStore, `coreDataModule` | Active (HU-1) |
| `:core:ui` | Compose Lib | `designsystem` (`color` with the approved palette since HU-5, `typography`, `theme` with `AppTheme` + `MaterialTheme.spacing`), `designsystem/components/EmptyState` (HU-2), `UiText`, `DataError.toUiText()` (en + es), `app_name` (brand, not translatable), and since chore-textos-core-ui ALL texts of every module (`strings_core.xml`, `strings_library.xml`; referenced as `CoreUiR.string.*`) and ALL icons (`res/drawable`, `CoreUiR.drawable.*`, chore-iconos-core-ui), `ObserveAsEvents`, `AccessibilityExtensions`, `@FontScalePreviews`; strings: `values` = English (default), `values-es` = Spanish (HU-6) | Active (HU-1) |
| `:core:security` | Android Lib | Keystore, cipher, DB key, `BiometricPrompt` (ADR-0003). HU-8: empty module + `coreSecurityModule`; `:core:data` and `:app` depend on it (D1) | Created (HU-8); implementation in INI-2 |
| `:feature:library:domain` | Kotlin JVM | Library models (`Document`, `Category`), `ImportDocumentError`, repositories, UseCases (HU-10) | Active (HU-10) |
| `:feature:library:data` | Android Lib + Room | `LibraryDatabase` v1 (categories seeded, documents; not encrypted until INI-2), `RoomDocumentRepository` (copy to `.part` → move → insert, cleans up on failure), `ContentResolverSourceReader` (HU-10) | Active (HU-10) |
| `:feature:library:presentation` | Compose Lib | `screens/library/` (biblioteca: `LibraryScreen` + `LibraryContent`, `LibraryViewModel`, add sheet, document card with Coil), `screens/details/` («Datos del documento»), `screens/viewer/` (visor de imagen y de PDF con zoom, HU-19), each with `interactions/`, `mappers/`, `components/`; `navigation/` (`LibraryKey`, `DocumentDetailsKey`, `DocumentViewerKey`, `libraryEntries`), `image/` (Coil loader, PDF decoder y `PdfPageRenderer`), `di/`; texts live in `:core:ui` | Active (HU-2, HU-10, HU-11, HU-18, HU-19) |

*(Add `:feature:<name>:{domain,data,presentation}` rows as features are created.)*

---

## 3. Active Feature Specs (In Flight)

| Feature Slug | Spec Path | Tasks Path | Current Slice | Owner / Notes |
| :--- | :--- | :--- | :--- | :--- |

---

## 4. Completed Specs & Accepted ADRs

### Completed Specs
- **HU-30-escanear-documento** (2026-12-14): `docs/specs/HU-30-escanear-documento/` — «Escanear» in the add sheet: camera (HU-23 permission flow) → 4 draggable corners with perspective correction (`Matrix.setPolyToPoly`) → one A4 PDF page → «Datos». No library. PR 71 via `sprint/13`.
- **HU-31-varias-paginas** (2026-12-14): `docs/specs/HU-31-varias-paginas/` — «Ajustar esquinas» now corrects one page and opens «Páginas» (thumbnails, «Añadir otra página», «Terminar»); `PagesKey(pageUris)` carries the corrected pages, so rotation and process death keep them; discard asks first. `ScanDocumentUseCase` replaced by `CorrectScanPageUseCase` + `FinishScanUseCase` + `DiscardScanUseCase`. PR pending on `sprint/14`.
- **HU-32-imagenes-a-pdf** (2026-12-14): `docs/specs/HU-32-imagenes-a-pdf/` — ⋮ → «Crear PDF de imágenes»: select library images with order numbers, A4 page each via `PdfDocument`, originals kept. PR 70 via `sprint/13`.
- **HU-33-compartir-documentos** (2026-12-14): `docs/specs/HU-33-compartir-documentos/` — «Compartir» en el visor (uno) y en el ⋮ de la tarjeta (modo selección, varios); copia descifrada en `cache/share/` (nuevo `cache-path` del FileProvider) que se borra al volver y al abrir la biblioteca; `ShareCompat.IntentBuilder`. En rama `HU-33-compartir-documentos` → `sprint/14`.
- **HU-29-recortar-foto** (2026-12-13): `docs/specs/HU-29-recortar-foto/` — crop screen after the camera photo (free frame, own screen, no library; `BitmapRegionDecoder` + EXIF, JPEG 95, original discarded, TalkBack actions per edge). PR 68 via `sprint/12`.
- **chore-iconos-core-ui** (2026-12-13): `docs/specs/chore-iconos-core-ui/` — icons and texts only in `:core:ui` (framework v1.3.7, `CoreUiR` alias, `strings_core.xml`, vigilance test). PR 67 via `sprint/12`.
- **HU-29-recortar-foto** (2026-12-13): `docs/specs/HU-29-recortar-foto/` — crop screen between the camera and «Datos del documento» (free frame, 8 handles, TalkBack edge actions, JPEG q95 via `BitmapRegionDecoder`, original discarded). Branch `HU-29-recortar-foto` → `sprint/12`; QA (a) in `docs/pruebas/HU-29.md`.
- **HU-23-foto-documento** (2026-12-13): `docs/specs/HU-23-foto-documento/` — «Hacer foto» in the add sheet (system camera via `FileProvider`, `CAMERA` permission requested with denial and «Abrir ajustes» flows, temp copy in `cache/camera/` deleted after save/cancel, suggested name «Foto <fecha>»). PR 65 via `sprint/11`.
- **chore-textos-core-ui** (2026-12-13): `docs/specs/chore-textos-core-ui/` — all strings (es/en) live in `:core:ui` (`strings*.xml` by area); no strings in `:app` or the feature modules. PR 64 via `sprint/11`.
- **HU-28-bienvenida** (2026-12-11): `docs/specs/HU-28-bienvenida/` — welcome screen on first launch («Ahora no» skips it) and Settings (⋮ in the library) to turn the unlock on or off with a notice; without a screen lock the toggles are disabled and the library shows a banner. PR 56 via `sprint/10`; review fixes in DEF-9 (PR 57).
- **HU-27-sqlcipher** (2026-12-11): `docs/specs/HU-27-sqlcipher/` — `LibraryDatabase` encrypted with SQLCipher (`net.zetetic:sqlcipher-android` 4.21.0, Room still v3). `DatabaseKeyProvider` (`:core:security`) keeps a random 256-bit key wrapped by the Keystore key in `noBackupFilesDir/database.key`; the passphrase is its hex text. `DatabaseCipherMigration` (`:core:data`) copies a plain `library.db` table by table into an encrypted copy, verifies row counts and swaps the file, before the file migration in `EncryptionMigrationGate`. PR 55 via `sprint/10`; DEF-10 to DEF-13 (PR 58 to 61).
- **HU-26-cifrar-archivos** (2026-12-11): `docs/specs/HU-26-cifrar-archivos/` — AES-256-GCM per file (`:core:security`, Keystore key), files as `<nombre>.enc`, `.part` → verify → rename, decrypt on display (Coil fetcher, PDF temp file), automatic migration on first start (`MigrateEncryptionUseCase`). PR 48 via `sprint/09`.
- **HU-25-ocultar-recientes** (2026-12-11): `docs/specs/HU-25-ocultar-recientes/` — `FLAG_SECURE` in `MainActivity` before `setContent`; manifest already compliant since HU-8. PR 49 via `sprint/09`.
- **HU-24-bloqueo-al-abrir** (2026-12-11): `docs/specs/HU-24-bloqueo-al-abrir/` — app lock on open and on return from background (`AppLock`, `BiometricPrompt` BIOMETRIC_STRONG or DEVICE_CREDENTIAL), banner without screen lock. PR 47 via `sprint/09`.
- **HU-13-buscar-por-nombre** (2026-12-09): `docs/specs/HU-13-buscar-por-nombre/` — lupa en la barra de la biblioteca, campo de búsqueda que filtra sin mayúsculas ni tildes (`SearchDocumentsByNameUseCase`) y se combina con el chip de categoría; búsqueda en `SavedStateHandle`, mensaje sin resultados. Sin cambios en `:data`, Room ni Gradle (build local y casos manuales en la prueba conjunta de `sprint/07`).
- **HU-12-filtrar-por-categoria** (2026-12-09): `docs/specs/HU-12-filtrar-por-categoria/` — chips «Todos» + categorías en la biblioteca (filtro en `SavedStateHandle`, vuelve a «Todos» si la biblioteca se vacía), estado vacío propio de la categoría, la categoría filtrada llega marcada a «Datos del documento» (`DocumentDetailsKey.categoryId`). Solo `:presentation` (via `sprint/06`; build y pruebas manuales en la prueba conjunta).
- **HU-18-visor-imagen** (2026-12-08): `docs/specs/HU-18-visor-imagen/` — full-screen image viewer (`viewer/`, black `MaterialTheme.viewerColors`), pinch/double-tap zoom up to ×5 kept on screen (`ZoomMath`), `OpenDocumentUseCase`; readable paths resolved in `:data` (`FileStorage.pathOf`/`readablePath`, `DocumentFileLocator`; HU-10 review M3); PDF cards not tappable until HU-19 (PR #23, via `sprint/05`).
- **HU-11-importar-archivos** (2026-12-08): `docs/specs/HU-11-importar-archivos/` — «Import from files» (`OpenDocument`, images + PDF), suggested name = file name without extension, `PdfRendererInspector` rejects protected/damaged PDFs, `PdfPageDecoder` (Coil) renders the first page as thumbnail (PR #24, via `sprint/05`; build and manual tests pending on `sprint/05`).
- **HU-10-importar-galeria** (2026-12-08): `docs/specs/HU-10-importar-galeria/` — new `:feature:library:domain`/`:data` modules, `LibraryDatabase` v1 (Room, predefined categories), `FileStorage` copy `.part` → move → insert with cleanup (also on cancel), gallery import via Photo Picker, «Datos del documento», document card with Coil (PR #22, via `sprint/05`).
- **HU-4-estabilidad** (2026-12-08): `docs/specs/HU-4-estabilidad/` — `ThirdPartySdkPolicyTest` (no crash/analytics/ads SDKs), README «Estabilidad» explains Android vitals (PR #20, via `sprint/04`).
- **HU-7-accesibilidad** (2026-12-08): `docs/specs/HU-7-accesibilidad/` — `AccessibilityPolicyTest`, empty state as one TalkBack stop, `accessibilityClick` with 48 dp minimum (PR #19, via `sprint/04`).
- **HU-2-pantalla-inicio** (2026-12-08): `docs/specs/HU-2-pantalla-inicio/` — home screen = empty library (`:feature:library:presentation`, `EmptyState` in `:core:ui`), no chips/buttons until they have a function (PR #15, via `sprint/03`).
- **HU-6-idiomas** (2026-12-08): `docs/specs/HU-6-idiomas/` — English default + Spanish, APK limited to en/es (`localeFilters`), `TranslationsPolicyTest` and `HardcodedTextPolicyTest` (PR #14, via `sprint/03`).
- **HU-9-daemon-jvm** (2026-12-07): `docs/specs/HU-9-daemon-jvm/` — `gradle/gradle-daemon-jvm.properties` pins the Gradle daemon to JDK 21 (PR #10, via `sprint/02`).
- **HU-5-tema** (2026-12-07): `docs/specs/HU-5-tema/` — light/dark theme with the approved palette, no startup flash (PR #9, via `sprint/02`).
- **HU-8-ajustes-arquitectura** (2026-12-07): `docs/specs/HU-8-ajustes-arquitectura/` — `:core:security` module, `allowBackup="false"`, data extraction rules, D1 dependencies (PR #6).
- **HU-3-ci** (2026-12-07): `docs/specs/HU-3-ci/` — GitHub Actions CI (`ci.yml`) + foojay toolchain resolver; ruleset «CI obligatoria» on `develop` and `main` requires PR + green `Test, Lint & Assemble Debug`.
- **HU-1-bootstrap** (2026-12-05): `docs/specs/HU-1-bootstrap/` — project bootstrap with the General Framework IA. Review: `docs/specs/HU-1-bootstrap/review.md`.

### Accepted ADRs
- ADR-0001 Base técnica: General Framework IA
- ADR-0002 Sin capa de red ni sincronización en el MVP
- ADR-0003 Cifrado local con Android Keystore y SQLCipher
- ADR-0004 Desbloqueo con huella y credencial del dispositivo
- ADR-0005 Escaneo con ML Kit Document Scanner (sustituido por ADR-0009)
- ADR-0006 PDF y marca de agua con APIs de la plataforma
- ADR-0007 FLAG_SECURE y sin copia de seguridad del sistema
- ADR-0008 Patrón de presentación MVI-Lite
- ADR-0009 Escáner propio con APIs de la plataforma

---

## 5. Known Tech Debt & Open Follow-Ups

- **JDK toolchain repositories**: fixed in HU-3 with `foojay-resolver-convention` 1.0.0 in both `settings.gradle.kts` files (CI green on PR #5).
- **Window theme / design system**: fixed in HU-5 (`Theme.MisDocsSeguros` in `values`/`values-night`, approved palette and shapes). Component shapes (FAB 16 dp = `shapes.medium`, bottom sheet 24 dp = `shapes.large`) are applied with their stories.
- **Provisional start screen**: replaced by the library screen in HU-2 (`StartKey`/`StartScreen` removed).
- **Library package layout** (framework v1.3.4, 2026-12-09): one package per screen under `feature.library.presentation.screens.<screen>` with `interactions/`, `mappers/` and `components/` (one `@Composable` per file); `<Screen>Screen` (stateful, `onNavigation: (On<Screen>Navigation) -> Unit`, `screenState`) delegates to stateless `<Screen>Content(state, onAction)`. `libraryEntries()` maps each `On<Screen>Navigation` to the app callbacks. Keep logic out of `navigation` packages: Kover excludes `*.navigation.*` from the global gate.
- **Test names** (retro sprint 3, format updated to the framework's on 2026-12-08): `given …, when …, then …` + `// Given/When/Then` blocks; existing tests are renamed when touched.
- **Kover follow-ups** (review of PR #17): extract the exclusion list into a shared `configureKoverExclusions()` when feature modules gain logic; make `LogErrorReporter`'s log text a pure function and test that the exception message (PII) is never logged; `koverVerify` on Android modules also runs release unit tests (accepted).
- **HU-4 TC-2** (Android vitals shows the crash rate): run after the first internal-testing upload (INI-6), record in `docs/pruebas/HU-4.md`.
- **SQLCipher** (HU-27, sprint 10): `libsqlcipher.so` is loaded in `MisDocsSegurosApp.onCreate` (the AAR does not load it; DEF-10). `androidx.sqlite` 2.7.0 is a compile dependency of `:core:data` and `:feature:library:data` because the SQLCipher POM declares it as runtime only. The passphrase never travels in SQL: the encrypted copy opens with the key through the API (DEF-13). Lost Keystore key = database cannot be opened (HU-28 notice).
- **KSP cache** (sprint 10 retro): `Number of loaded files in snapshots differs` in `kspReleaseKotlin` failed three times in local builds; workaround `./gradlew --stop` and `:feature:library:data:clean`. Permanent fix: `ksp.incremental=false` in `gradle.properties` (approved by Toms, 2026-12-11); if it persists, bump KSP.
- **FLAG_SECURE** (ADR-0007): not in HU-8 criteria; planned with INI-2 lock.
- **App icon**: INI-6.
- **HU-18 review M3** (backlog, Toms 2026-12-08): in error/title bars (`TopAppBar`) a long document name is cut at large font scales; same pattern in every screen (HU-7 debt).
- `FileStorage.delete` is idempotent (success when the file does not exist); revisit in INI-3.

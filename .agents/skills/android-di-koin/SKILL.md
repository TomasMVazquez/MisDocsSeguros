---
name: android-di-koin
description: >-
  Koin Constructor DSL dependency injection for Native Android Onion Architecture —
  module definitions per layer (:core:data, :feature:*:data, :feature:*:presentation),
  pure-Kotlin UseCase factoryOf bindings, WorkManager workerOf setup, Navigation 3
  koinViewModel() injection, :app assembly, and verify() graph testing. Trigger on
  phrases like "set up Koin", "add a Koin module", "inject a dependency", "DI module",
  "koinViewModel", "provide a ViewModel", "bind a UseCase", "workerOf", "startKoin",
  or "singleOf/viewModelOf/factoryOf".
---

# Native Android Dependency Injection (Koin Constructor DSL)

## 1. Core Principles

- **Pure-Kotlin `:domain` (Zero Koin Imports)**: Never add `io.insert-koin:*` dependencies or Koin modules inside `:core:domain` or `:feature:*:domain`. Keep `UseCase`s as plain Kotlin classes and bind them via `factoryOf(::MyUseCase)` in the consuming `:presentation` module (or in `:app` when shared across multiple features/workers).
- **One Koin Module per Outer Layer**: Define `<feature>DataModule` in `:feature:<name>:data` and `<feature>PresentationModule` in `:feature:<name>:presentation` (create only when the layer has bindings to provide).
- **Encapsulate Concrete Implementations**: Mark concrete `:data` classes (`OfflineFirst*Repository`, `*Api`, `*Dao` wrappers) `internal` so only `<feature>DataModule` is public.
- **Assemble Exclusively in `:app`**: Feature modules never call `startKoin` or depend on each other's DI modules.
- **Inject ViewModels Only at `*Screen` Level**: Use `koinViewModel()` in stateful `*Screen` composables; keep `*Content` and `components/*` composables 100% stateless and DI-free.
- **No KSP Annotations**: Always use the Koin Constructor DSL (`singleOf`, `factoryOf`, `viewModelOf`, `workerOf`).

---

## 2. Module Definitions

Prefer constructor-reference overloads (`singleOf`, `factoryOf`, `viewModelOf`, `workerOf`) so Koin resolves constructor parameters automatically. Fall back to lambda blocks (`single { ... }`, `factory { ... }`, `viewModel { ... }`) **only** when calling a builder/factory method (e.g., `Retrofit.Builder`, Room `databaseBuilder`, DAO getters, `DataStore`), passing named qualifiers, or wiring platform `Context`.

### Core Data Module (`:core:data`)

```kotlin
package com.app.core.data.di

import androidx.room.Room
import androidx.work.WorkManager
import com.app.core.data.database.AppDatabase
import com.app.core.data.dispatchers.DefaultAppDispatchers
import com.app.core.data.network.ErrorReporter
import com.app.core.data.network.CrashSafeErrorReporter
import com.app.core.data.network.RetrofitFactory
import com.app.core.data.storage.DataStoreFactory
import com.app.core.data.storage.FileStorageManager
import com.app.core.domain.dispatchers.AppDispatchers
import kotlinx.serialization.json.Json
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val coreDataModule = module {
    singleOf(::DefaultAppDispatchers) { bind<AppDispatchers>() }
    singleOf(::CrashSafeErrorReporter) { bind<ErrorReporter>() }
    singleOf(::FileStorageManager)

    // Lambda overloads required for builders & factory methods
    single {
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }
    }
    single { RetrofitFactory.createOkHttpClient() }
    single { RetrofitFactory.createRetrofit(okHttpClient = get(), json = get()) }
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "app_local_ssot.db"
        ).build()
    }
    single { get<AppDatabase>().syncOutboxDao() }
    single { DataStoreFactory.createPreferences(androidContext()) }
    single { WorkManager.getInstance(androidContext()) }
}
```

### Feature Data Module (`:feature:<name>:data`)

Provides `internal` offline-first repository implementations, Retrofit service instances, Room DAO extractions, and `WorkManager` sync workers:

```kotlin
package com.app.feature.notes.data.di

import com.app.core.data.database.AppDatabase
import com.app.feature.notes.data.remote.NotesApi
import com.app.feature.notes.data.repository.OfflineFirstNoteRepository
import com.app.feature.notes.data.sync.NoteSyncWorker
import com.app.feature.notes.domain.NoteRepository
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.create

val notesDataModule = module {
    single { get<Retrofit>().create<NotesApi>() }
    single { get<AppDatabase>().noteDao() }

    singleOf(::OfflineFirstNoteRepository) { bind<NoteRepository>() }
    workerOf(::NoteSyncWorker)
}
```

### Feature Presentation Module (`:feature:<name>:presentation`)

Binds every feature `UseCase` via `factoryOf` (keeping `:domain` free of Koin) and every screen `ViewModel` via `viewModelOf`:

```kotlin
package com.app.feature.notes.presentation.di

import com.app.feature.notes.domain.CreateNoteUseCase
import com.app.feature.notes.domain.ObserveNoteDetailUseCase
import com.app.feature.notes.domain.ObserveNotesUseCase
import com.app.feature.notes.presentation.screens.detail.NoteDetailViewModel
import com.app.feature.notes.presentation.screens.list.NoteListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val notesPresentationModule = module {
    // Mandatory UseCase bindings (stateless — always factoryOf)
    factoryOf(::ObserveNotesUseCase)
    factoryOf(::ObserveNoteDetailUseCase)
    factoryOf(::CreateNoteUseCase)

    // Screen ViewModels (ViewModels inject UseCases ONLY, never Repositories)
    viewModelOf(::NoteListViewModel)
    viewModelOf(::NoteDetailViewModel)
}
```

*(Note: If a `UseCase` is shared by multiple features or invoked inside a `:data` `SyncWorker`, declare its `factoryOf(::SharedUseCase)` in a shared `:app` domain-wiring module so it is registered only once.)*

---

## 3. Assembly in `:app` & WorkManager Wiring

Expose the full module list as `val appModules` so both `Application` and unit-test graph verification inspect the exact same list:

```kotlin
package com.app.di

import com.app.core.data.di.coreDataModule
import com.app.feature.notes.data.di.notesDataModule
import com.app.feature.notes.presentation.di.notesPresentationModule

val appModules = listOf(
    // Core
    coreDataModule,
    // Features
    notesDataModule,
    notesPresentationModule,
)
```

```kotlin
package com.app

import android.app.Application
import com.app.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@App)
            workManagerFactory()
            modules(appModules)
        }
    }
}
```

> **Important (`WorkManager` Manifest Rule)**: Because `workManagerFactory()` initializes `WorkManager` with `KoinWorkerFactory`, disable AndroidX Startup's default `WorkManagerInitializer` in `:app/src/main/AndroidManifest.xml` to avoid duplicate initialization crashes:
> ```xml
> <provider
>     android:name="androidx.startup.InitializationProvider"
>     android:authorities="${applicationId}.androidx-startup"
>     android:exported="false"
>     tools:node="merge">
>     <meta-data
>         android:name="androidx.work.WorkManagerInitializer"
>         android:value="androidx.startup"
>         tools:node="remove" />
> </provider>
> ```

---

## 4. Injecting in Compose `*Screen`s & Navigation 3

1. **Inject at `*Screen` Only**: Stateful `*Screen` composables resolve `koinViewModel()`; stateless `*Content` composables (in their own `<Screen>Content.kt` file) accept only `(state: UiState, onAction: (UiAction) -> Unit, modifier: Modifier)`.
2. **Navigation 3 Entry Scoping**: Ensure the root `NavDisplay` includes `rememberViewModelStoreNavEntryDecorator()` in `entryDecorators` so `koinViewModel()` scopes ViewModels to each `NavKey` entry and clears them when popped.
3. **Passing Navigation 3 Route IDs (`parametersOf`)**: When a `ViewModel` needs a primitive ID from a Navigation 3 `NavKey` (e.g., `NoteDetailViewModel(private val noteId: String, observeNoteDetailUseCase: ObserveNoteDetailUseCase)`), keep `viewModelOf(::NoteDetailViewModel)` in the module and pass `parametersOf` at the call site:

```kotlin
@Composable
fun NoteListScreen(
    onNavigation: (OnNoteListNavigation) -> Unit,
    viewModel: NoteListViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NoteListContent(state = state, onAction = viewModel::onAction)
}

@Composable
fun NoteDetailScreen(
    noteId: String,
    onNavigation: (OnNoteDetailNavigation) -> Unit,
    viewModel: NoteDetailViewModel = koinViewModel(
        key = noteId,
        parameters = { parametersOf(noteId) }
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NoteDetailContent(state = state, onAction = viewModel::onAction)
}
```

---

## 5. Scoping Rules

| Scope | Preferred Form | Fallback Form | When to Use in This Framework |
| :--- | :--- | :--- | :--- |
| **Singleton** | `singleOf(::Impl) { bind<Contract>() }` | `single { ... }` | App-lifetime stateful/expensive components: `Repository` impls, Room `Database` & DAOs, `Retrofit`, `OkHttpClient`, `DataStore`, `AppDispatchers`, `FileStorageManager` |
| **Factory** | `factoryOf(::MyUseCase)` | `factory { ... }` | **All `:domain` `UseCase`s** (stateless, lightweight, fresh instance per injection) |
| **ViewModel** | `viewModelOf(::MyViewModel)` | `viewModel { ... }` | Compose screen `ViewModel`s scoped to Navigation 3 back-stack entries |
| **Worker** | `workerOf(::MySyncWorker)` | `worker { ... }` | Local-first `CoroutineWorker` classes draining Room `SyncOutboxEntity` queues |

---

## 6. Naming Conventions

| Element | Convention | Example |
| :--- | :--- | :--- |
| Core DI module | `core<Layer>Module` | `coreDataModule` |
| Feature Data DI module | `<feature>DataModule` | `notesDataModule` |
| Feature Presentation DI module | `<feature>PresentationModule` | `notesPresentationModule` |
| Root aggregated list (`:app`) | `appModules` | `val appModules = listOf(...)` |

---

## 7. Graph Verification Test (`:app`)

Every new module binding MUST pass Koin's static graph check during `./gradlew :app:testDebugUnitTest`:

```kotlin
package com.app.di

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.work.WorkerParameters
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.test.verify.verify

class KoinGraphVerificationTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `given appModules, when koin graph is verified, then all bindings resolve without missing dependencies`() {
        // Given
        val rootModule = module { includes(appModules) }
        val allowedRuntimeParameters = listOf(
            Context::class,
            SavedStateHandle::class,
            WorkerParameters::class,
            String::class // For Navigation 3 primitive ID parametersOf(...)
        )

        // When / Then (verify throws MissingKoinDefinitionException if any binding is unresolved)
        rootModule.verify(extraTypes = allowedRuntimeParameters)
    }
}
```

---

## 8. Checklist: Adding DI for a New Feature

- [ ] Keep `:feature:<name>:domain` 100% free of Koin imports (`UseCase`s have plain Kotlin constructors).
- [ ] Mark concrete repository/network/DB adapters `internal` in `:feature:<name>:data`.
- [ ] Define `val <feature>DataModule = module { ... }` in `:feature:<name>:data` using `singleOf(...) { bind<...>() }` and `workerOf(::...)`.
- [ ] Define `val <feature>PresentationModule = module { ... }` in `:feature:<name>:presentation` binding all feature `UseCase`s with `factoryOf` and ViewModels with `viewModelOf`.
- [ ] Add both modules to `appModules` in `:app`.
- [ ] Inject ViewModels exclusively via `koinViewModel()` inside `*Screen` composables (keeping `*Content` stateless).
- [ ] Run `./gradlew :app:testDebugUnitTest` to confirm `KoinGraphVerificationTest` passes.

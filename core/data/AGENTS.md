# Data Module Rules (`:core:data` & `:feature:*:data`)

> **Placement**: Copy this file to `core/data/AGENTS.md` and `feature/<name>/data/AGENTS.md`.
> **Permission Reminder**: Changing Room `@Database` versions, entity schemas, or migrations is a **YELLOW-zone action**—ask developer approval before modifying schemas.

---

## 1. 4 Explicit Data Archetypes (Select Deterministically per Feature `spec.md`)

Never force an offline outbox onto transactional/ephemeral features, and never improvise ad-hoc data flows. `:core:data` MUST declare Room, DataStore/Tink, Retrofit/OkHttp, and WorkManager with `implementation(...)` (never `api(...)`) so each `:feature:*:data` module opts into **only** the `build-logic` capability plugins permitted by its approved **Data Archetype**:

| Data Archetype | Use When | Opt-In `build-logic` Plugins & Plumbing | Explicitly Forbidden (YAGNI) |
| :--- | :--- | :--- | :--- |
| **`LOCAL_ONLY`** | On-device utilities, local notes/files, app settings (zero remote API) | `convention.android.feature.data` + `convention.android.room` and/or `convention.android.datastore` (includes Kotlinx Serialization compiler plugin for Typed DataStore; zero Tink unless encrypting secrets); File Storage wrapped in `safeLocalCall` | `convention.android.remote` (`Retrofit`/`OkHttp`), `convention.android.work` (`WorkManager`), `safeApiCall`, `SyncOutboxEntity`, unrequested `tink-android` |
| **`ONLINE_TRANSACTIONAL`** | Auth/OTP login, payment checkout, live search, AI streaming, one-shot server commands | `convention.android.feature.data` + `convention.android.remote` (+ `convention.android.datastore` & explicit `implementation(libs.tink.android)` strictly when persisting Keystore+Tink encrypted auth tokens): direct `Retrofit` + `safeApiCall` → `Result<D, DataError.Network>` | `convention.android.room`, `convention.android.work`, Room cache entities, optimistic offline writes, `SyncOutboxEntity` |
| **`CACHED_READ_ONLY`** | Catalogs, feeds, dashboards, remote reference data | `convention.android.feature.data` + `convention.android.room` (or `datastore`) + `convention.android.remote`: local SSOT (`Flow` reads) + `safeApiCall` pull-refresh upsert | `convention.android.work`, `SyncOutboxEntity`, `WorkManager` write queues, `409 Conflict` write resolvers |
| **`OFFLINE_FIRST_OUTBOX`** | User-authored offline creates/edits/deletes needing guaranteed eventual server sync | `convention.android.feature.data` + `convention.android.room` + `convention.android.remote` + `convention.android.work` (+ `datastore` if sync cursors use DataStore): Room SSOT + `@Transaction` (`*Entity` + `SyncOutboxEntity`) + `WorkManager` + `409 Conflict` resolver (**load `.agents/skills/local-first-sync/SKILL.md`**) | Direct UI-blocking network mutations bypassing Room SSOT |

---

## 2. Storage Selection Matrix

| Storage Engine | Use When | Mandatory Best Practices |
| :--- | :--- | :--- |
| **Room (`androidx.room`)** | Structured/relational domain models, queryable/sortable lists, offline outbox queues, ACID multi-table writes. | Enable `exportSchema = true` and commit schema JSONs. Index foreign keys and query columns. Never expose `@Entity` outside `:data`. |
| **Jetpack DataStore** | Small key-value preferences, feature toggles, onboarding flags, last-sync cursors/timestamps, session metadata. | Use Preferences DataStore for simple primitives or Typed DataStore (Kotlinx Serialization) for structured config. **Encrypt auth tokens/secrets via Android Keystore + Tink—never store tokens in plain text, and exclude sensitive stores from cloud/transfer backups via `data_extraction_rules.xml` / `backup_rules.xml`.** |
| **File Storage (`filesDir` / `cacheDir`)** | Media (images, audio, video), PDFs, offline attachments, or large JSON exports (`> 100 KB`). | Store **only relative file paths + metadata** in Room—**NEVER** store large `ByteArray` BLOBs in SQLite rows. Canonicalize paths and verify resolved `File`s stay inside `filesDir`/`cacheDir` (reject `../` traversal and untrusted `ContentResolver` display names). Execute all file I/O on `dispatchers.io` and handle `IOException` / disk-space errors explicitly. |

---

## 3. Strict Model Isolation & Mappers

Keep active representations decoupled inside `:data` (create only the models required by the feature's Data Archetype):
- `*Dto` (`internal`, `@Serializable` with explicit `@SerialName` on every property) — Network wire format (`ONLINE_TRANSACTIONAL`, `CACHED_READ_ONLY`, `OFFLINE_FIRST_OUTBOX`).
- `*Entity` (`internal` where possible, `@Entity`) — Room table format (`LOCAL_ONLY`, `CACHED_READ_ONLY`, and `OFFLINE_FIRST_OUTBOX` — add sync columns `syncStatus`, `baseVersion`, `localUpdatedAt` **only** for `OFFLINE_FIRST_OUTBOX`).
- Pure mapper extension functions (`TaskDto.toDomain()`, `TaskDto.toEntity()`, `TaskEntity.toDomain()`) live in `mapper/` files inside `:data`.

---

## 4. Networking & Bulletproof Error Boundary

- **Stack**: `Retrofit` + `OkHttp` + `kotlinx-serialization-json` (`Json { ignoreUnknownKeys = true; explicitNulls = false }`).
- **Transport & Logging Hardening**: Enforce HTTPS-only (`cleartextTrafficPermitted="false"` in `network_security_config.xml`; never install trust-all TLS verifiers), configure explicit OkHttp connect/read/write timeouts, and **NEVER** enable `HttpLoggingInterceptor` `HEADERS`/`BODY` logging in release builds (redact `Authorization` / `Cookie` headers even in debug).
- **Zero Leaked Exceptions**: Wrap every Retrofit call and local DB/File write in `safeApiCall` / `safeLocalCall`.
  1. **Always rethrow `CancellationException`** (`coroutineContext.ensureActive()`).
  2. Never pass raw HTTP bodies, SQLite messages, or `Throwable.message` into domain errors.
  3. Report unexpected exceptions and 5xx faults to the internal `ErrorReporter` (redacting auth headers and PII).

### Canonical `safeApiCall` & `safeLocalCall` (`:core:data`)

```kotlin
package com.app.core.data.network

import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteFullException
import com.app.core.domain.result.DataError
import com.app.core.domain.result.Result
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

suspend inline fun <T> safeApiCall(
    errorReporter: ErrorReporter,
    crossinline execute: suspend () -> Response<T>
): Result<T, DataError.Network> {
    val response = try {
        execute()
    } catch (e: SocketTimeoutException) {
        return Result.Failure(DataError.Network.REQUEST_TIMEOUT)
    } catch (e: SerializationException) {
        errorReporter.recordNonFatal(e, tag = "network_serialization")
        return Result.Failure(DataError.Network.SERIALIZATION)
    } catch (e: IOException) {
        return Result.Failure(DataError.Network.NO_INTERNET)
    } catch (e: HttpException) {
        return Result.Failure(mapHttpCode(e.code()))
    } catch (t: Throwable) {
        coroutineContext.ensureActive()
        errorReporter.recordNonFatal(t, tag = "network_unknown")
        return Result.Failure(DataError.Network.UNKNOWN)
    }

    if (response.isSuccessful) {
        val body = response.body()
        if (body != null) return Result.Success(body)
        errorReporter.recordMessage("Empty successful body for ${response.raw().request.url}")
        return Result.Failure(DataError.Network.SERIALIZATION)
    }

    if (response.code() in 500..599) {
        errorReporter.recordMessage("Server error HTTP ${response.code()}")
    }
    return Result.Failure(mapHttpCode(response.code()))
}

@PublishedApi
internal fun mapHttpCode(code: Int): DataError.Network = when (code) {
    400 -> DataError.Network.BAD_REQUEST
    401 -> DataError.Network.UNAUTHORIZED
    403 -> DataError.Network.FORBIDDEN
    404 -> DataError.Network.NOT_FOUND
    408 -> DataError.Network.REQUEST_TIMEOUT
    409 -> DataError.Network.CONFLICT
    413 -> DataError.Network.PAYLOAD_TOO_LARGE
    429 -> DataError.Network.TOO_MANY_REQUESTS
    503 -> DataError.Network.SERVICE_UNAVAILABLE
    in 500..599 -> DataError.Network.SERVER_ERROR
    else -> DataError.Network.UNKNOWN
}

suspend inline fun <T> safeLocalCall(
    errorReporter: ErrorReporter,
    crossinline action: suspend () -> T
): Result<T, DataError.Local> = try {
    Result.Success(action())
} catch (e: SQLiteFullException) {
    Result.Failure(DataError.Local.DISK_FULL)
} catch (e: SQLiteException) {
    errorReporter.recordNonFatal(e, tag = "sqlite_error")
    Result.Failure(DataError.Local.CORRUPTED)
} catch (e: SecurityException) {
    Result.Failure(DataError.Local.PERMISSION_DENIED)
} catch (e: IOException) {
    errorReporter.recordNonFatal(e, tag = "local_io")
    Result.Failure(DataError.Local.UNKNOWN)
} catch (t: Throwable) {
    coroutineContext.ensureActive()
    errorReporter.recordNonFatal(t, tag = "local_unknown")
    Result.Failure(DataError.Local.UNKNOWN)
}
```

---

## 5. Koin Constructor DSL Module (`:feature:<name>:data`)

Load `.agents/skills/android-di-koin/SKILL.md` whenever wiring DI modules. Mark concrete `*Repository`, `*Api`, and `*Dao` adapters `internal` and expose a single Koin `Module` registering only the bindings used by the feature's Data Archetype (`OFFLINE_FIRST_OUTBOX` example shown below; omit `workerOf` for non-outbox archetypes, omit `Retrofit` for `LOCAL_ONLY`, and omit Room DAO for `ONLINE_TRANSACTIONAL`):

```kotlin
package com.app.feature.tasks.data.di

import com.app.core.data.database.AppDatabase
import com.app.feature.tasks.data.remote.TasksApi
import com.app.feature.tasks.data.repository.OfflineFirstTaskRepository
import com.app.feature.tasks.data.sync.TaskSyncWorker
import com.app.feature.tasks.domain.TaskRepository
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.create

val tasksDataModule = module {
    single { get<Retrofit>().create<TasksApi>() }
    single { get<AppDatabase>().taskDao() }

    singleOf(::OfflineFirstTaskRepository) { bind<TaskRepository>() }
    workerOf(::TaskSyncWorker)
}
```

---

## 6. Data TDD & Verification Gate (`RED → GREEN → REFACTOR`)

- Develop mappers, `safeApiCall`/`safeLocalCall` error boundaries (via `MockWebServer` or fake Retrofit services), Outbox coalescing transactions, `OfflineFirst*Repository` logic, and `409 Conflict` resolvers strictly via **Iterative TDD** (`.agents/skills/android-testing/SKILL.md`):
  1. **`RED`**: Create minimal mapper/repository/worker stubs, write initial failing **`GIVEN - WHEN - THEN`** unit/DAO tests (`// Given`, `// When`, `// Then` + `` `given ..., when ..., then ...` `` names), and run `./gradlew :feature:<name>:data:testDebugUnitTest` to confirm expected failure.
  2. **`GREEN`**: Implement only the minimal persistence, mapping, or sync code required to pass those initial tests.
  3. **`REFACTOR`**: Refactor incrementally (iterating `RED → GREEN → REFACTOR` for remaining offline/conflict/error edge cases) while keeping all tests green.
- **Definition of Done**: Run `./gradlew :feature:<name>:data:testDebugUnitTest` and verify zero leaked internal types or raw exceptions.

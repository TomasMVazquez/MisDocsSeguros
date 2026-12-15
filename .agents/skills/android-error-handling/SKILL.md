---
name: android-error-handling
description: >-
  Typed Result wrapper, DataError & domain Error hierarchies, extension helpers,
  Retrofit/Room safe call boundaries, non-fatal telemetry, and UiText error mapping
  across :core:domain, :core:data, :core:ui, and feature Onion modules. Trigger on
  phrases like "Result wrapper", "error handling", "DataError", "onSuccess",
  "onFailure", "EmptyResult", "safeApiCall", "safeLocalCall", "validation error",
  "toUiText", or "typed errors".
---

# Native Android Typed Error Handling

## 1. Core `Result` Wrapper (`:core:domain`)

A zero-dependency, typed `Result<D, E>` used across `:domain`, `:data`, and `:presentation` whenever an operation can succeed or fail with an expected typed error.

> **Important**: `Error` is a plain `interface` (not `sealed`) so any `:feature:<name>:domain` module can implement it with its own `enum class` or `sealed interface`.

```kotlin
package com.app.core.domain.result

interface Error

sealed interface Result<out D, out E : Error> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Failure<out E : Error>(val error: E) : Result<Nothing, E>
}

typealias EmptyResult<E> = Result<Unit, E>
```

---

## 2. Chaining & Transformation Helpers (`:core:domain`)

```kotlin
package com.app.core.domain.result

inline fun <T, E : Error, R> Result<T, E>.map(
    transform: (T) -> R
): Result<R, E> = when (this) {
    is Result.Failure -> this
    is Result.Success -> Result.Success(transform(data))
}

inline fun <T, E : Error, F : Error> Result<T, E>.mapError(
    transform: (E) -> F
): Result<T, F> = when (this) {
    is Result.Failure -> Result.Failure(transform(error))
    is Result.Success -> this
}

inline fun <T, E : Error> Result<T, E>.onSuccess(
    action: (T) -> Unit
): Result<T, E> = apply {
    if (this is Result.Success) action(data)
}

inline fun <T, E : Error> Result<T, E>.onFailure(
    action: (E) -> Unit
): Result<T, E> = apply {
    if (this is Result.Failure) action(error)
}

fun <T, E : Error> Result<T, E>.asEmptyResult(): EmptyResult<E> = map { }
```

All helpers return `Result` for clean chaining in `UseCase`s and `ViewModel`s:
```kotlin
createNoteUseCase(draftTitle)
    .onSuccess { /* reset draft */ }
    .onFailure { error -> /* map error.toUiText() */ }
```

---

## 3. Shared & Feature Error Types

### Shared `DataError` (`:core:domain`)

```kotlin
package com.app.core.domain.result

sealed interface DataError : Error {
    enum class Network : DataError {
        BAD_REQUEST,
        UNAUTHORIZED,
        FORBIDDEN,
        NOT_FOUND,
        REQUEST_TIMEOUT,
        CONFLICT,
        PAYLOAD_TOO_LARGE,
        TOO_MANY_REQUESTS,
        SERVER_ERROR,
        SERVICE_UNAVAILABLE,
        NO_INTERNET,
        SERIALIZATION,
        UNKNOWN
    }

    enum class Local : DataError {
        DISK_FULL,
        CORRUPTED,
        NOT_FOUND,
        PERMISSION_DENIED,
        UNKNOWN
    }
}
```

### Feature-Specific Errors (`:feature:<name>:domain`)

Features define domain validation or workflow errors implementing `Error`. Always return a single typed error per `Result`:

```kotlin
package com.app.feature.auth.domain

import com.app.core.domain.result.DataError
import com.app.core.domain.result.EmptyResult
import com.app.core.domain.result.Error

enum class PasswordValidationError : Error {
    TOO_SHORT,
    NO_UPPERCASE,
    NO_DIGIT
}

// Combining domain validation + data errors in a UseCase:
sealed interface CreateNoteError : Error {
    data object BlankTitle : CreateNoteError
    data class Persistence(val error: DataError.Local) : CreateNoteError
}
```

---

## 4. Exception Ownership & Non-negotiable Safety Rules

Never throw exceptions across module boundaries for expected failures, and never let raw server/SQL messages reach users:

| Failure Origin | Caught & Mapped In | Rule |
| :--- | :--- | :--- |
| HTTP / Socket / JSON (`Retrofit`, `OkHttp`, `SerializationException`) | `:data` (`safeApiCall`) | Map to `DataError.Network.*`; report 5xx/serialization/unknown faults to `ErrorReporter` |
| Room / DataStore / File I/O (`SQLiteException`, `IOException`) | `:data` (`safeLocalCall`) | Map to `DataError.Local.*`; report unexpected I/O faults to `ErrorReporter` |
| Domain validation & invariants | `:domain` (`UseCase`) | Return `Result.Failure(<Feature>Error.*)` |
| Coroutine cancellation (`CancellationException`) | **NEVER swallow** | Always call `coroutineContext.ensureActive()` before catching `Throwable` |

**Forbidden**: Calling `e.printStackTrace()` in production code or passing `Throwable.message` / HTTP response bodies into `UiText.DynamicString`.

---

## 5. Safe Call Boundaries (`:core:data`)

Wrap every `Retrofit` `Response<T>` and local Room/File write with `safeApiCall` and `safeLocalCall`:

```kotlin
package com.app.core.data.network

import android.database.sqlite.SQLiteException
import android.database.sqlite.SQLiteFullException
import com.app.core.domain.result.DataError
import com.app.core.domain.result.Result
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import retrofit2.Response

interface ErrorReporter {
    fun recordNonFatal(throwable: Throwable, tag: String)
    fun recordMessage(message: String)
}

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
        errorReporter.recordMessage("Unexpected null body on HTTP ${response.code()}")
        return Result.Failure(DataError.Network.SERIALIZATION)
    }

    if (response.code() in 500..599) {
        errorReporter.recordMessage("Server failure HTTP ${response.code()}")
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

## 6. Mapping Errors to `UiText` (`:core:ui` & `:feature:*:presentation`)

Every user-facing error type defines a `.toUiText()` mapper returning localized `UiText.StringResource(R.string.*)`:
- **Shared `DataError.toUiText()`** → lives in `:core:ui`.
- **Feature `<Feature>Error.toUiText()`** → lives in the screen's `mappers/` package (`screens/<screen>/mappers/`) inside `:feature:<name>:presentation` (never inside `<Screen>ViewModel`).
- Internal-only sync/retry markers never shown to users do not need `.toUiText()`.

```kotlin
package com.app.core.ui

import com.app.core.domain.result.DataError

fun DataError.toUiText(): UiText = when (this) {
    DataError.Network.NO_INTERNET -> UiText.StringResource(R.string.error_no_internet)
    DataError.Network.REQUEST_TIMEOUT -> UiText.StringResource(R.string.error_timeout)
    DataError.Network.UNAUTHORIZED -> UiText.StringResource(R.string.error_unauthorized)
    DataError.Network.TOO_MANY_REQUESTS -> UiText.StringResource(R.string.error_rate_limited)
    DataError.Network.SERVER_ERROR,
    DataError.Network.SERVICE_UNAVAILABLE -> UiText.StringResource(R.string.error_server_unavailable)
    DataError.Local.DISK_FULL -> UiText.StringResource(R.string.error_disk_full)
    else -> UiText.StringResource(R.string.error_generic)
}
```

---

## 7. Quick Selection Guide

| Scenario | Error Type | Return Signature |
| :--- | :--- | :--- |
| Retrofit network call | `DataError.Network` | `Result<List<NoteDto>, DataError.Network>` |
| Local Room / File mutation | `DataError.Local` | `EmptyResult<DataError.Local>` |
| Sync / multi-source operation | `DataError` | `EmptyResult<DataError>` |
| Pure domain validation | `<Feature>ValidationError` | `EmptyResult<PasswordValidationError>` |
| Combined validation + persistence `UseCase` | Sealed `<Feature>Error` | `Result<NoteId, CreateNoteError>` |

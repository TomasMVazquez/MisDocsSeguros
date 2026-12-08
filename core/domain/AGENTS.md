# Domain Module Rules (`:core:domain` & `:feature:*:domain`)

> **Placement**: Copy this file to `core/domain/AGENTS.md` and `feature/<name>/domain/AGENTS.md`.

---

## 1. Purity & Import Boundaries (STRICT)

- **Allowed Imports**: `kotlin.*`, `kotlinx.coroutines.*` (and `java.time.*` since `minSdk = 26`).
- **Strictly Forbidden Imports**:
  - `android.*` or `androidx.*` (enforced by applying `convention.kotlin.domain` JVM plugin).
  - `org.koin.*`, `androidx.room.*`, `retrofit2.*`, `okhttp3.*`, or `kotlinx.serialization.*` network/DB annotations.
- **Dependency Direction**: `:feature:<name>:domain` depends **only** on `:core:domain` (and explicitly approved shared contract `:domain` modules).

---

## 2. Typed Error & `Result` Contract (`:core:domain`)

> Load `.agents/skills/android-error-handling/SKILL.md` and `.agents/skills/android-testing/SKILL.md` when authoring domain contracts and tests.

Domain and Repository methods **NEVER** throw expected domain, I/O, or network exceptions across boundaries. Use the canonical typed `Result<D, E>` hierarchy (`Error` is a plain `interface` so feature modules can declare their own `enum class` or `sealed interface` errors):

```kotlin
package com.app.core.domain.result

interface Error

sealed interface Result<out D, out E : Error> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Failure<out E : Error>(val error: E) : Result<Nothing, E>
}

inline fun <D, E : Error, R> Result<D, E>.map(transform: (D) -> R): Result<R, E> = when (this) {
    is Result.Success -> Result.Success(transform(data))
    is Result.Failure -> this
}

inline fun <D, E : Error, F : Error> Result<D, E>.mapError(transform: (E) -> F): Result<D, F> = when (this) {
    is Result.Success -> this
    is Result.Failure -> Result.Failure(transform(error))
}

inline fun <D, E : Error> Result<D, E>.onSuccess(action: (D) -> Unit): Result<D, E> = apply {
    if (this is Result.Success) action(data)
}

inline fun <D, E : Error> Result<D, E>.onFailure(action: (E) -> Unit): Result<D, E> = apply {
    if (this is Result.Failure) action(error)
}

fun <D, E : Error> Result<D, E>.asEmptyResult(): EmptyResult<E> = map { }

typealias EmptyResult<E> = Result<Unit, E>
```

### Canonical `DataError` (`:core:domain`)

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

Feature-specific business validation rules define their own `sealed interface <Feature>Error : Error` inside `:feature:<name>:domain`.

---

## 3. Mandatory `UseCase` Standard

1. **100% Mediation**: Every interaction originating from `:presentation` MUST pass through a `UseCase`. `ViewModel`s never inject `Repository` interfaces directly.
2. **Naming**: `<Verb><Noun>UseCase` (e.g., `ObserveTasksUseCase`, `CreateTaskUseCase`, `SyncTasksUseCase`).
3. **Single Entrypoint**: Expose exactly one public `operator fun invoke(...)` method.
4. **Stateless by Default**: Hold no mutable state inside a `UseCase` so Koin can bind it safely via `factoryOf(::MyUseCase)` without importing Koin into `:domain`.
5. **Return Signatures**:
   - **Continuous Local-First Reads (SSOT)**: `operator fun invoke(...): Flow<List<Task>>`
   - **Commands / Mutations / Validation**: `suspend operator fun invoke(...): Result<D, E>` (or `EmptyResult<E>`)

### Canonical Repository & UseCase Blueprints

```kotlin
package com.app.feature.tasks.domain

import com.app.core.domain.result.DataError
import com.app.core.domain.result.EmptyResult
import com.app.core.domain.result.Result
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(includeCompleted: Boolean): Flow<List<Task>>
    suspend fun createTask(title: String): EmptyResult<DataError.Local>
    suspend fun syncPendingTasks(): EmptyResult<DataError>
}

class ObserveTasksUseCase(
    private val repository: TaskRepository
) {
    operator fun invoke(includeCompleted: Boolean): Flow<List<Task>> =
        repository.observeTasks(includeCompleted)
}

sealed interface CreateTaskError : com.app.core.domain.result.Error {
    data object BlankTitle : CreateTaskError
    data class Storage(val cause: DataError.Local) : CreateTaskError
}

class CreateTaskUseCase(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(rawTitle: String): EmptyResult<CreateTaskError> {
        val normalized = rawTitle.trim()
        if (normalized.isEmpty()) return Result.Failure(CreateTaskError.BlankTitle)
        return when (val res = repository.createTask(normalized)) {
            is Result.Success -> Result.Success(Unit)
            is Result.Failure -> Result.Failure(CreateTaskError.Storage(res.error))
        }
    }
}
```

---

## 4. Domain TDD & Verification Gate (`RED → GREEN → REFACTOR`)

- Develop every `UseCase` and domain invariant strictly via **Iterative TDD** (`.agents/skills/android-testing/SKILL.md`):
  1. **`RED`**: Define minimal `UseCase` stubs (`TODO("TDD RED")`), write initial failing **`GIVEN - WHEN - THEN`** unit tests (`// Given`, `// When`, `// Then` + `` `given ..., when ..., then ...` `` names) using handwritten **Fake** `Repository` implementations and `kotlinx-coroutines-test` (`runTest`), and run Gradle to confirm expected failure.
  2. **`GREEN`**: Write only the minimal domain/validation logic required to make those initial tests pass.
  3. **`REFACTOR`**: Refactor incrementally (repeating `RED → GREEN → REFACTOR` micro-cycles for remaining invariants and edge cases) while keeping tests 100% green.
- **Definition of Done**: Run `./gradlew :core:domain:koverVerify` and `./gradlew :feature:<name>:domain:koverVerify` (tests + **>= 80% Kover coverage**)—zero warnings, 100% pass rate before moving to `:data`.

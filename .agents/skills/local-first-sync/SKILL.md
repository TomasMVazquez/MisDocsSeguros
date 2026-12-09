---
name: local-first-sync
description: >-
  Implements OFFLINE_FIRST_OUTBOX features using Room Single Source of Truth (SSOT),
  transactional SyncOutbox queues, WorkManager background syncing, and version/timestamp
  conflict resolution. Activate ONLY when a feature's approved spec.md selects the
  OFFLINE_FIRST_OUTBOX Data Archetype.
---

# Local-First & Outbox Sync Playbook (`OFFLINE_FIRST_OUTBOX` Archetype)

> **Archetype Scope Rule**: Use this skill **ONLY** when a feature's approved `spec.md` selects the **`OFFLINE_FIRST_OUTBOX`** Data Archetype. Do **NOT** add `SyncOutboxEntity`, `WorkManager` write queues, or `409` conflict engines to `LOCAL_ONLY`, `ONLINE_TRANSACTIONAL` (e.g., auth/OTP, payments, live search), or `CACHED_READ_ONLY` features (see `docs/templates/module-rules/data.AGENTS.md`).

---

## 1. Core Data Flow Architecture

1. **Observe (UI → UseCase → Repository → Room DAO)**:
   - UI observes `Flow<List<DomainModel>>` backed directly by Room (`WHERE syncStatus != 'PENDING_DELETE'`).
   - App works 100% offline with zero loading spinners blocking local cached reads.
2. **Mutate Locally (Optimistic Offline Write)**:
   - Inside a single Room `@Transaction`, upsert the `*Entity` with `syncStatus = SyncStatus.PENDING_UPSERT` (or mark `PENDING_DELETE`) AND insert/coalesce a `SyncOutboxEntity` item.
   - Room automatically emits the updated state to all active `Flow` collectors immediately.
3. **Schedule Background Sync**:
   - Enqueue an idempotent `WorkManager` `OneTimeWorkRequest` constrained to `NetworkType.CONNECTED` with `BackoffPolicy.EXPONENTIAL`.
4. **Drain Outbox & Reconcile Conflicts (`CoroutineWorker`)**:
   - Read oldest pending `SyncOutboxEntity` items in order.
   - Send mutation + `baseVersion` to Retrofit API via `safeApiCall`.
   - On `Success`: update Room entity with canonical server `version`/`updatedAt`, set `syncStatus = SyncStatus.SYNCED`, and delete the outbox entry in one `@Transaction`.
   - On `CONFLICT` (`HTTP 409`): fetch/parse server version and run the feature's deterministic `ConflictResolver`.
   - On transient network/5xx error: return `ListenableWorker.Result.retry()`.
   - On permanent 4xx error (`BAD_REQUEST`, `FORBIDDEN`): mark entity `SYNC_FAILED`, remove blocking outbox head (or quarantine), and log non-fatal diagnostic without crashing.

---

## 2. Canonical Room Sync & Outbox Schema (`:core:data` / `:feature:*:data`)

```kotlin
package com.app.core.data.sync

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class SyncStatus {
    SYNCED,
    PENDING_CREATE,
    PENDING_UPDATE,
    PENDING_DELETE,
    CONFLICT,
    SYNC_FAILED
}

enum class SyncOperationType {
    CREATE,
    UPDATE,
    DELETE
}

@Entity(
    tableName = "sync_outbox",
    indices = [Index(value = ["entityType", "entityId"], unique = true)]
)
data class SyncOutboxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val entityType: String,
    val entityId: String,
    val operation: SyncOperationType,
    val baseVersion: Long,
    val createdAtEpochMillis: Long,
    val retryCount: Int = 0
)
```

### Coalescing Rule inside Room `@Transaction`
- If an entity is `PENDING_CREATE` locally and updated again before syncing → keep operation as `CREATE` with the latest local fields.
- If an entity is `PENDING_CREATE` locally and deleted before syncing → delete both the local entity and its `SyncOutboxEntity` immediately (no server call needed).
- If an entity is `SYNCED` and updated offline → set `PENDING_UPDATE`, preserve `baseVersion`, and upsert the `SyncOutboxEntity`.

---

## 3. Canonical WorkManager Enqueue Helper

```kotlin
package com.app.core.data.sync

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

inline fun <reified W : CoroutineWorker> WorkManager.enqueueUniqueSync(uniqueWorkName: String) {
    val request = OneTimeWorkRequestBuilder<W>()
        .setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        )
        .setBackoffCriteria(
            BackoffPolicy.EXPONENTIAL,
            15,
            TimeUnit.SECONDS
        )
        .build()

    enqueueUniqueWork(
        uniqueWorkName,
        ExistingWorkPolicy.APPEND_OR_REPLACE,
        request
    )
}
```

---

## 4. Conflict Resolution Standard (`HTTP 409`)

Every feature `spec.md` must declare which conflict policy applies to each entity:
1. **Field-Level / Version Merge (Recommended Default)**:
   - Compare local dirty fields against `baseVersion` and incoming `serverDto`. Non-overlapping field edits merge cleanly and re-submit with `serverDto.version`.
2. **Server-Timestamp / Version Winner with Local Backup**:
   - When concurrent edits touch the exact same scalar field and automatic merge is ambiguous, apply the spec's tie-breaker (e.g., latest `updatedAt` UTC server timestamp or preserving user text in a conflict copy / `SyncStatus.CONFLICT` badge in UI) so user work is **never silently lost**.
3. **Pull Refresh Reconciliation**:
   - When pulling remote page/delta updates (`pullLatest()`), **never overwrite** local Room rows whose `syncStatus` is `PENDING_*`! Only upsert rows where local `syncStatus == SyncStatus.SYNCED`.

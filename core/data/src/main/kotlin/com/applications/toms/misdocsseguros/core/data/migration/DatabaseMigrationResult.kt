package com.applications.toms.misdocsseguros.core.data.migration

sealed interface DatabaseMigrationResult {
    data object Migrated : DatabaseMigrationResult
    data object AlreadyEncrypted : DatabaseMigrationResult
    data object NotEnoughSpace : DatabaseMigrationResult
    data object Interrupted : DatabaseMigrationResult
}

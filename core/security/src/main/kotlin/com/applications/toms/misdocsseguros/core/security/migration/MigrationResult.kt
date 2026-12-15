package com.applications.toms.misdocsseguros.core.security.migration

sealed interface MigrationResult {
    data class Done(val migrated: Int) : MigrationResult
    data class Interrupted(val migrated: Int) : MigrationResult
    data object NotEnoughSpace : MigrationResult
}

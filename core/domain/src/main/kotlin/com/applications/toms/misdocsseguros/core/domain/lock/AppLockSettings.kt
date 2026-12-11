package com.applications.toms.misdocsseguros.core.domain.lock

import kotlinx.coroutines.flow.Flow

/** Non-sensitive preferences of the app lock (HU-28). */
data class AppLockSettings(
    val lockEnabled: Boolean,
    val welcomeSeen: Boolean,
)

interface AppLockSettingsRepository {
    fun observe(): Flow<AppLockSettings>
    suspend fun setLockEnabled(enabled: Boolean)
    suspend fun markWelcomeSeen()
}

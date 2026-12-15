package com.applications.toms.misdocsseguros.core.data.storage

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.applications.toms.misdocsseguros.core.domain.lock.AppLockSettings
import com.applications.toms.misdocsseguros.core.domain.lock.AppLockSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class AppLockSettingsStore(private val preferences: DataStore<Preferences>) : AppLockSettingsRepository {

    override fun observe(): Flow<AppLockSettings> = preferences.data.map { prefs ->
        AppLockSettings(
            lockEnabled = prefs[LOCK_ENABLED] ?: false,
            welcomeSeen = prefs[WELCOME_SEEN] ?: false,
        )
    }

    override suspend fun setLockEnabled(enabled: Boolean) {
        preferences.edit { it[LOCK_ENABLED] = enabled }
    }

    override suspend fun markWelcomeSeen() {
        preferences.edit { it[WELCOME_SEEN] = true }
    }

    private companion object {
        val LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        val WELCOME_SEEN = booleanPreferencesKey("welcome_seen")
    }
}

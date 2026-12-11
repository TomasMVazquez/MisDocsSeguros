package com.applications.toms.misdocsseguros.feature.library.presentation.fake

import com.applications.toms.misdocsseguros.core.domain.lock.AppLockSettings
import com.applications.toms.misdocsseguros.core.domain.lock.AppLockSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeAppLockSettingsRepository(
    initial: AppLockSettings = AppLockSettings(lockEnabled = false, welcomeSeen = false),
) : AppLockSettingsRepository {
    private val settings = MutableStateFlow(initial)

    override fun observe(): Flow<AppLockSettings> = settings

    override suspend fun setLockEnabled(enabled: Boolean) {
        settings.update { it.copy(lockEnabled = enabled) }
    }

    override suspend fun markWelcomeSeen() {
        settings.update { it.copy(welcomeSeen = true) }
    }

    fun current(): AppLockSettings = settings.value
}

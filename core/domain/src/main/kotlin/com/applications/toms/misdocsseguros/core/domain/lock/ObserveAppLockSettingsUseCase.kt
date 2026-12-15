package com.applications.toms.misdocsseguros.core.domain.lock

import kotlinx.coroutines.flow.Flow

class ObserveAppLockSettingsUseCase(private val repository: AppLockSettingsRepository) {
    operator fun invoke(): Flow<AppLockSettings> = repository.observe()
}

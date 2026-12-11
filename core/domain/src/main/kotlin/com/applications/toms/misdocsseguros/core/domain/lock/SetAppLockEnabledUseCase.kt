package com.applications.toms.misdocsseguros.core.domain.lock

class SetAppLockEnabledUseCase(private val repository: AppLockSettingsRepository) {
    suspend operator fun invoke(enabled: Boolean) = repository.setLockEnabled(enabled)
}

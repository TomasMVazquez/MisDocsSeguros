package com.applications.toms.misdocsseguros.core.domain.lock

class MarkWelcomeSeenUseCase(private val repository: AppLockSettingsRepository) {
    suspend operator fun invoke() = repository.markWelcomeSeen()
}

package com.applications.toms.misdocsseguros.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.lock.AppLockSettings
import com.applications.toms.misdocsseguros.core.domain.lock.ObserveAppLockSettingsUseCase
import com.applications.toms.misdocsseguros.core.security.lock.AppLock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Keeps the in-memory lock across rotations; [settings] is null until DataStore answers once. */
class AppLockViewModel(observeAppLockSettings: ObserveAppLockSettingsUseCase) : ViewModel() {
    val appLock = AppLock()

    private val storedSettings: Flow<AppLockSettings?> = observeAppLockSettings()

    val settings: StateFlow<AppLockSettings?> = storedSettings.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}

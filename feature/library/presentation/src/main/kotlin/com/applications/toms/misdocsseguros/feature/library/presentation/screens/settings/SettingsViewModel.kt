package com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.lock.ObserveAppLockSettingsUseCase
import com.applications.toms.misdocsseguros.core.domain.lock.SetAppLockEnabledUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions.SettingsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions.SettingsUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions.SettingsUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    observeAppLockSettings: ObserveAppLockSettingsUseCase,
    private val setAppLockEnabled: SetAppLockEnabledUseCase,
) : ViewModel() {

    private val enableNoticeShown = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        observeAppLockSettings(),
        enableNoticeShown,
    ) { settings, noticeShown ->
        SettingsUiState(lockEnabled = settings.lockEnabled, showEnableNotice = noticeShown)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsUiState())

    private val _effects = Channel<SettingsUiEffect>(Channel.BUFFERED)
    val effects: Flow<SettingsUiEffect> = _effects.receiveAsFlow()

    fun onAction(action: SettingsUiAction) {
        when (action) {
            is SettingsUiAction.OnUnlockToggle ->
                if (action.checked) enableNoticeShown.update { true } else requestDisable()
            is SettingsUiAction.OnEnableConfirm -> {
                enableNoticeShown.update { false }
                if (action.hasScreenLock) viewModelScope.launch { setAppLockEnabled(true) }
            }
            SettingsUiAction.OnEnableDismiss -> enableNoticeShown.update { false }
            SettingsUiAction.OnDisableConfirmed -> viewModelScope.launch { setAppLockEnabled(false) }
            SettingsUiAction.OnPrivacyPolicyClick -> sendEffect(SettingsUiEffect.OpenPrivacyPolicy)
            SettingsUiAction.OnTermsOfUseClick -> sendEffect(SettingsUiEffect.OpenTermsOfUse)
            SettingsUiAction.OnBackClick -> viewModelScope.launch { _effects.send(SettingsUiEffect.NavigateBack) }
        }
    }

    private fun requestDisable() = sendEffect(SettingsUiEffect.RequestDeviceConfirmation)

    private fun sendEffect(effect: SettingsUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }
}

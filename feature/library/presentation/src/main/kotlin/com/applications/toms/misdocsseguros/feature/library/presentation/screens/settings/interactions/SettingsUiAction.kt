package com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions

sealed interface SettingsUiAction {
    data class OnUnlockToggle(val checked: Boolean) : SettingsUiAction
    data object OnEnableConfirm : SettingsUiAction
    data object OnEnableDismiss : SettingsUiAction

    /** Sent once the phone's unlock has confirmed that the user may turn the unlock off. */
    data object OnDisableConfirmed : SettingsUiAction
    data object OnBackClick : SettingsUiAction
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions

sealed interface SettingsUiAction {
    data class OnUnlockToggle(val checked: Boolean) : SettingsUiAction
    /** [hasScreenLock] comes from the screen: without a screen lock the unlock cannot be activated. */
    data class OnEnableConfirm(val hasScreenLock: Boolean) : SettingsUiAction
    data object OnEnableDismiss : SettingsUiAction

    /** Sent once the phone's unlock has confirmed that the user may turn the unlock off. */
    data object OnDisableConfirmed : SettingsUiAction

    data object OnPrivacyPolicyClick : SettingsUiAction
    data object OnTermsOfUseClick : SettingsUiAction
    data object OnBackClick : SettingsUiAction
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions

sealed interface SettingsUiEffect {
    data object NavigateBack : SettingsUiEffect
    data object RequestDeviceConfirmation : SettingsUiEffect
    data object OpenPrivacyPolicy : SettingsUiEffect
    data object OpenTermsOfUse : SettingsUiEffect
}

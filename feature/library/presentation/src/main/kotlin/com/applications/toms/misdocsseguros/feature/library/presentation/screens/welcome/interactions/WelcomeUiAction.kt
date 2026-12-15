package com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions

sealed interface WelcomeUiAction {
    data object OnActivateClick : WelcomeUiAction
    data object OnNotNowClick : WelcomeUiAction
    data object OnBackClick : WelcomeUiAction
    /** [hasScreenLock] comes from the screen: without a screen lock the unlock cannot be activated. */
    data class OnConfirmActivateClick(val hasScreenLock: Boolean) : WelcomeUiAction
}

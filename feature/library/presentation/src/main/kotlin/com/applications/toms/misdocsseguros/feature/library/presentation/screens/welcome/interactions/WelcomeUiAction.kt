package com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions

sealed interface WelcomeUiAction {
    data object OnActivateClick : WelcomeUiAction
    data object OnNotNowClick : WelcomeUiAction
    data object OnBackClick : WelcomeUiAction
    data object OnConfirmActivateClick : WelcomeUiAction
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions

sealed interface WelcomeUiEffect {
    data object NavigateToLibrary : WelcomeUiEffect
}

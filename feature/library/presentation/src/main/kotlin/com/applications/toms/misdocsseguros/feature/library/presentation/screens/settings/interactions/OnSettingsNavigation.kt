package com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions

sealed class OnSettingsNavigation {
    data object OnBack : OnSettingsNavigation()
}

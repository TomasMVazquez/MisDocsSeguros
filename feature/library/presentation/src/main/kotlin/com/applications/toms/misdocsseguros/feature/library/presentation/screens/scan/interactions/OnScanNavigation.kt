package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions

sealed class OnScanNavigation {
    data class OnOpenPages(val pageUri: String) : OnScanNavigation()
    data object OnBack : OnScanNavigation()
}

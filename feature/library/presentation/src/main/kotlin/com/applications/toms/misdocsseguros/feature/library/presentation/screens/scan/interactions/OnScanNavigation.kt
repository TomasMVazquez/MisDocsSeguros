package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions

sealed class OnScanNavigation {
    data class OnOpenDetails(val pdfUri: String) : OnScanNavigation()
    data object OnBack : OnScanNavigation()
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions

sealed class OnPagesNavigation {
    data class OnOpenScan(val photoUri: String, val pageUris: List<String>) : OnPagesNavigation()
    data class OnOpenDetails(val pdfUri: String) : OnPagesNavigation()
    data object OnBack : OnPagesNavigation()
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions

sealed class OnPdfSelectionNavigation {
    /** [suggestedName] is «PDF <fecha>», made by the screen because it needs the device language. */
    data class OnOpenDetails(val pdfUri: String, val suggestedName: String) : OnPdfSelectionNavigation()
    data object OnBack : OnPdfSelectionNavigation()
}

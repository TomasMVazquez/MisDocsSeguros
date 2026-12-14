package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions

import com.applications.toms.misdocsseguros.core.ui.UiText

sealed interface PdfSelectionUiEffect {
    data class NavigateToDetails(val pdfUri: String) : PdfSelectionUiEffect
    data object NavigateBack : PdfSelectionUiEffect
    data class ShowError(val message: UiText) : PdfSelectionUiEffect
}

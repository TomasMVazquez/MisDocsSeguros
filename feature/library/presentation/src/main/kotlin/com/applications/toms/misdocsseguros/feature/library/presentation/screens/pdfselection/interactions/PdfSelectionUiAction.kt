package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions

sealed interface PdfSelectionUiAction {
    data class OnImageClick(val id: String) : PdfSelectionUiAction
    data object OnCreateClick : PdfSelectionUiAction
    data object OnCancelClick : PdfSelectionUiAction
}

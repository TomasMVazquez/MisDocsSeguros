package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions

sealed class OnDocumentViewerNavigation {
    data object OnBack : OnDocumentViewerNavigation()
    data class OnOpenWatermark(val documentId: String) : OnDocumentViewerNavigation()
}

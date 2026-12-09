package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions

sealed class OnLibraryNavigation {
    /** [suggestedName] is null when the details screen should propose its default name. */
    data class OnOpenDocumentDetails(val sourceUri: String, val suggestedName: String?) : OnLibraryNavigation()
    data class OnOpenDocument(val documentId: String) : OnLibraryNavigation()
}

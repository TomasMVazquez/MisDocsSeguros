package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions

sealed class OnLibraryNavigation {
    /**
     * [suggestedName] is null when the details screen should propose its default name; [categoryId]
     * is the library's active filter (null with «All»).
     */
    data class OnOpenDocumentDetails(val sourceUri: String, val suggestedName: String?, val categoryId: Long?) : OnLibraryNavigation()
    data class OnOpenCrop(val photoUri: String, val suggestedName: String?, val categoryId: Long?) : OnLibraryNavigation()
    data class OnOpenScan(val photoUri: String, val suggestedName: String?, val categoryId: Long?) : OnLibraryNavigation()
    data class OnOpenDocument(val documentId: String) : OnLibraryNavigation()
    data object OnOpenCategories : OnLibraryNavigation()
    data object OnOpenSettings : OnLibraryNavigation()
    data object OnOpenPdfSelection : OnLibraryNavigation()
    data class OnOpenWatermark(val documentIds: List<String>) : OnLibraryNavigation()
    data class OnEditDocument(val documentId: String) : OnLibraryNavigation()
}

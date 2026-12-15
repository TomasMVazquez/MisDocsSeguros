package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions

sealed interface ViewerContent {
    data object Loading : ViewerContent
    data class Image(val path: String) : ViewerContent

    /** [pageCount] stays 0 until the screen has opened the file; [currentPage] is 0-based. */
    data class Pdf(val path: String, val pageCount: Int = 0, val currentPage: Int = 0) : ViewerContent
    data object Error : ViewerContent
}

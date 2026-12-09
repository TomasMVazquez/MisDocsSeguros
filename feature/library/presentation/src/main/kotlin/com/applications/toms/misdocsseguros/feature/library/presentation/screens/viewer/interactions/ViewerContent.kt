package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions

sealed interface ViewerContent {
    data object Loading : ViewerContent
    data class Image(val path: String) : ViewerContent
    data object Error : ViewerContent
}

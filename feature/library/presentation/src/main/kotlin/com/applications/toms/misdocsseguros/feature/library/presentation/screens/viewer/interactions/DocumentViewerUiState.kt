package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions

import androidx.compose.runtime.Immutable

@Immutable
data class DocumentViewerUiState(
    /** Null until the document loads, or when it could not be found. */
    val name: String? = null,
    val content: ViewerContent = ViewerContent.Loading,
    val areBarsVisible: Boolean = true,
    val isPreparingShare: Boolean = false,
    val isShareOptionsVisible: Boolean = false,
)

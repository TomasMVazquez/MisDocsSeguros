package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions

import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile

sealed interface DocumentViewerUiEffect {
    data object NavigateBack : DocumentViewerUiEffect
    data class NavigateToWatermark(val documentId: String) : DocumentViewerUiEffect
    data class LaunchShare(val files: List<ShareFile>) : DocumentViewerUiEffect
    data class ShowError(val message: UiText) : DocumentViewerUiEffect
}

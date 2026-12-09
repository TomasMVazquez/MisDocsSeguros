package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions

sealed interface DocumentViewerUiEffect {
    data object NavigateBack : DocumentViewerUiEffect
}

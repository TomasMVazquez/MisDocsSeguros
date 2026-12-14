package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions

import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile

sealed interface WatermarkUiEffect {
    data class LaunchShare(val files: List<ShareFile>) : WatermarkUiEffect
    data class ShowError(val message: UiText) : WatermarkUiEffect
    data object NavigateBack : WatermarkUiEffect
}

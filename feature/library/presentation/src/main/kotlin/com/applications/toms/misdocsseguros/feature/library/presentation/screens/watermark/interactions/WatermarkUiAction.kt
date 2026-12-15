package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions

import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkColor

sealed interface WatermarkUiAction {
    data class OnTextChanged(val text: String) : WatermarkUiAction
    data class OnIncludeDateChanged(val include: Boolean) : WatermarkUiAction
    data class OnDateLabelReady(val label: String) : WatermarkUiAction

    data class OnPositionChanged(val x: Float, val y: Float) : WatermarkUiAction
    data class OnSizeChanged(val size: Float) : WatermarkUiAction
    data class OnRotationChanged(val degrees: Float) : WatermarkUiAction
    data class OnTextColorChanged(val color: WatermarkColor) : WatermarkUiAction
    data class OnTextOpacityChanged(val opacity: Float) : WatermarkUiAction
    data class OnSecurityLayerChanged(val enabled: Boolean) : WatermarkUiAction
    data class OnSecurityLayerIntensityChanged(val intensity: Float) : WatermarkUiAction
    data object OnPreviousDocumentClick : WatermarkUiAction
    data object OnNextDocumentClick : WatermarkUiAction
    data object OnShareClick : WatermarkUiAction
    data object OnBackClick : WatermarkUiAction

    /** The screen came back to the foreground, possibly from the system share sheet. */
    data object OnScreenResumed : WatermarkUiAction

    /** The share sheet was opened; only from then on does coming back mean the copies can go. */
    data object OnShareLaunched : WatermarkUiAction
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions

/** The frame as fractions (0f..1f) of the photo, with the size the screen announces. */
data class CropFrameUi(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
    val widthPercent: Int,
    val heightPercent: Int,
)

data class CropUiState(
    val photoUri: String,
    val frame: CropFrameUi,
    val isSaving: Boolean = false,
)

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.mappers

import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi
import kotlin.math.roundToInt

internal fun CropRect.toFrameUi(): CropFrameUi = CropFrameUi(
    left = left,
    top = top,
    right = right,
    bottom = bottom,
    widthPercent = (width * 100).roundToInt(),
    heightPercent = (height * 100).roundToInt(),
)

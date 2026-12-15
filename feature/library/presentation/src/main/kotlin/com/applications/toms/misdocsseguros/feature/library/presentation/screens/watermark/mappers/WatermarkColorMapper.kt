package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.mappers

import androidx.annotation.StringRes
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkColor
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@StringRes
internal fun WatermarkColor.nameRes(): Int = when (this) {
    WatermarkColor.WHITE -> CoreUiR.string.watermark_color_white
    WatermarkColor.BLACK -> CoreUiR.string.watermark_color_black
    WatermarkColor.RED -> CoreUiR.string.watermark_color_red
    WatermarkColor.BLUE -> CoreUiR.string.watermark_color_blue
    WatermarkColor.GREY -> CoreUiR.string.watermark_color_grey
}

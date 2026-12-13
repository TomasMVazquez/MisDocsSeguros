package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.mappers

import androidx.annotation.StringRes
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropEdge
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@StringRes
internal fun CropEdge.moveInLabel(): Int = when (this) {
    CropEdge.Left -> CoreUiR.string.crop_move_left_in
    CropEdge.Top -> CoreUiR.string.crop_move_top_in
    CropEdge.Right -> CoreUiR.string.crop_move_right_in
    CropEdge.Bottom -> CoreUiR.string.crop_move_bottom_in
}

@StringRes
internal fun CropEdge.moveOutLabel(): Int = when (this) {
    CropEdge.Left -> CoreUiR.string.crop_move_left_out
    CropEdge.Top -> CoreUiR.string.crop_move_top_out
    CropEdge.Right -> CoreUiR.string.crop_move_right_out
    CropEdge.Bottom -> CoreUiR.string.crop_move_bottom_out
}

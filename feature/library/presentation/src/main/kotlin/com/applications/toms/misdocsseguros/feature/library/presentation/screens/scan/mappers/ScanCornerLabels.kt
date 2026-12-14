package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.mappers

import androidx.annotation.StringRes
import com.applications.toms.misdocsseguros.feature.library.domain.model.NudgeDirection
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadCorner
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@StringRes
internal fun QuadCorner.label(): Int = when (this) {
    QuadCorner.TopLeft -> CoreUiR.string.scan_corner_top_left
    QuadCorner.TopRight -> CoreUiR.string.scan_corner_top_right
    QuadCorner.BottomRight -> CoreUiR.string.scan_corner_bottom_right
    QuadCorner.BottomLeft -> CoreUiR.string.scan_corner_bottom_left
}

/** Takes the corner's [label] as its argument, e.g. «Move %1$s up». */
@StringRes
internal fun NudgeDirection.moveLabel(): Int = when (this) {
    NudgeDirection.Up -> CoreUiR.string.scan_move_up
    NudgeDirection.Down -> CoreUiR.string.scan_move_down
    NudgeDirection.Left -> CoreUiR.string.scan_move_left
    NudgeDirection.Right -> CoreUiR.string.scan_move_right
}

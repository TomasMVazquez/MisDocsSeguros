package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions

import com.applications.toms.misdocsseguros.feature.library.domain.model.NudgeDirection
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadCorner

sealed interface ScanUiAction {
    /** [dx] and [dy] are fractions of the photo's width and height. */
    data class OnCornerDrag(val corner: QuadCorner, val dx: Float, val dy: Float) : ScanUiAction
    data class OnNudge(val corner: QuadCorner, val direction: NudgeDirection) : ScanUiAction
    data object OnScanClick : ScanUiAction

    /** Uses the whole photo as the page. */
    data object OnSkipClick : ScanUiAction
    data object OnCancelClick : ScanUiAction

    /** The photo is gone (the system cleared the cache after the app was killed), so there is nothing to scan. */
    data object OnPhotoLoadFailed : ScanUiAction
}

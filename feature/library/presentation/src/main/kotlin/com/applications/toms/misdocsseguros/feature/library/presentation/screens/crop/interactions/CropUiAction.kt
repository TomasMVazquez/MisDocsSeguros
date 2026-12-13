package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions

import com.applications.toms.misdocsseguros.feature.library.domain.model.CropEdge
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropHandle

sealed interface CropUiAction {
    /** [dx] and [dy] are fractions of the photo's width and height. */
    data class OnHandleDrag(val handle: CropHandle, val dx: Float, val dy: Float) : CropUiAction
    data class OnNudge(val edge: CropEdge, val delta: Float) : CropUiAction
    data object OnCropClick : CropUiAction
    data object OnSkipClick : CropUiAction
    data object OnCancelClick : CropUiAction

    /** The photo is gone (the system cleared the cache after the app was killed), so there is nothing to crop. */
    data object OnPhotoLoadFailed : CropUiAction
}

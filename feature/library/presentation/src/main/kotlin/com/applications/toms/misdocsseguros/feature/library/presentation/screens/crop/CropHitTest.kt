package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop

import com.applications.toms.misdocsseguros.feature.library.domain.model.CropHandle
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi

/**
 * The handle a touch at ([x], [y]) grabs, in pixels from the photo's top left corner, for a photo
 * of [width] x [height] px; null when it is outside the frame and farther than [radius] from it.
 * Corners win over edges and edges over the inside, so a small frame can still be enlarged.
 */
internal fun handleAt(frame: CropFrameUi, x: Float, y: Float, width: Float, height: Float, radius: Float): CropHandle? =
    TODO("TDD RED")

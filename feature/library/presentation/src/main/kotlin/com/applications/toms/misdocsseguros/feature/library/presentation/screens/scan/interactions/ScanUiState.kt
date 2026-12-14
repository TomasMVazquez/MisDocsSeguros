package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions

import com.applications.toms.misdocsseguros.feature.library.domain.model.Quad

/** The quad as fractions (0f..1f) of the photo, with the share of the photo it covers, which the screen announces. */
data class ScanUiState(
    val photoUri: String,
    val quad: Quad,
    val coverageWidthPercent: Int,
    val coverageHeightPercent: Int,
    val isProcessing: Boolean = false,
)

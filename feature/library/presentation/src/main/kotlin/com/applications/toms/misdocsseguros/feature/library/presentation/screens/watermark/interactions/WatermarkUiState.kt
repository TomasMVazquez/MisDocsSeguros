package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions

import androidx.compose.runtime.Immutable
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkColor
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkLayout
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkText

@Immutable
data class WatermarkUiState(
    val documents: List<WatermarkDocumentUi> = emptyList(),
    val currentIndex: Int = 0,
    val text: String = "",
    val includeDate: Boolean = false,
    /** Today, formatted by the screen for the phone's language. */
    val dateLabel: String = "",
    val x: Float = WatermarkLayout.DEFAULT_X,
    val y: Float = WatermarkLayout.DEFAULT_Y,
    val size: Float = WatermarkLayout.DEFAULT_SIZE,
    val rotation: Float = WatermarkLayout.DEFAULT_ROTATION,
    val color: WatermarkColor = WatermarkColor.WHITE,
    val textOpacity: Float = WatermarkLayout.MAX_TEXT_OPACITY,
    val securityLayerEnabled: Boolean = false,
    val securityLayerIntensity: Float = WatermarkLayout.DEFAULT_SECURITY_LAYER,
    val isPreparing: Boolean = false,
) {
    /** What is printed; null while the user has typed nothing. */
    val label: String? get() = WatermarkText.of(text, includeDate, dateLabel)

    val canShare: Boolean get() = label != null && documents.isNotEmpty() && !isPreparing

    val watermark: Watermark? get() = label?.let {
        Watermark(it, x, y, size, rotation, color, textOpacity, securityLayerIntensity.takeIf { securityLayerEnabled })
    }
}

@Immutable
data class WatermarkDocumentUi(val id: String, val name: String, val previewPath: String?)

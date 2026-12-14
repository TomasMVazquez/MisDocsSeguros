package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkLayout
import kotlin.math.roundToInt
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

private const val PERCENT = 100

@Composable
internal fun WatermarkOpacitySlider(opacity: Float, onOpacityChange: (Float) -> Unit, modifier: Modifier = Modifier) {
    val percent = (opacity * PERCENT).roundToInt()
    val spec = WatermarkSliderSpec(
        label = stringResource(CoreUiR.string.watermark_opacity_label),
        valueText = stringResource(CoreUiR.string.watermark_percent_value, percent),
        stateText = stringResource(CoreUiR.string.watermark_opacity_state, percent),
        range = WatermarkLayout.MIN_TEXT_OPACITY..WatermarkLayout.MAX_TEXT_OPACITY,
    )
    WatermarkSliderRow(spec = spec, value = opacity, onValueChange = onOpacityChange, modifier = modifier)
}

@PreviewLightDark
@Composable
private fun WatermarkOpacitySliderPreview() {
    AppTheme { WatermarkOpacitySlider(opacity = 0.6f, onOpacityChange = {}) }
}

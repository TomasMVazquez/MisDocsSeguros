package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkLayout
import kotlin.math.roundToInt
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

private val STEPS_BETWEEN_LIMITS = ((WatermarkLayout.MAX_ROTATION - WatermarkLayout.MIN_ROTATION) / WatermarkLayout.ROTATION_STEP).toInt() - 1

@Composable
internal fun WatermarkRotationSlider(degrees: Float, onDegreesChange: (Float) -> Unit, modifier: Modifier = Modifier) {
    val rounded = degrees.roundToInt()
    val spec = WatermarkSliderSpec(
        label = stringResource(CoreUiR.string.watermark_rotation_label),
        valueText = stringResource(CoreUiR.string.watermark_rotation_value, rounded),
        stateText = stringResource(CoreUiR.string.watermark_rotation_state, rounded),
        range = WatermarkLayout.MIN_ROTATION..WatermarkLayout.MAX_ROTATION,
        steps = STEPS_BETWEEN_LIMITS,
    )
    WatermarkSliderRow(spec = spec, value = degrees, onValueChange = onDegreesChange, modifier = modifier)
}

@PreviewLightDark
@Composable
private fun WatermarkRotationSliderPreview() {
    AppTheme { WatermarkRotationSlider(degrees = -20f, onDegreesChange = {}) }
}

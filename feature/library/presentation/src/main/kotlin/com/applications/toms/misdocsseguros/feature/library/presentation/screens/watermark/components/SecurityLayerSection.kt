package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkLayout
import kotlin.math.roundToInt
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

private const val PERCENT = 100

@Composable
internal fun SecurityLayerSection(
    enabled: Boolean,
    intensity: Float,
    onEnabledChange: (Boolean) -> Unit,
    onIntensityChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val percent = (intensity * PERCENT).roundToInt()
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = enabled, role = Role.Checkbox, onValueChange = onEnabledChange)
                .minimumInteractiveComponentSize(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(checked = enabled, onCheckedChange = null)
            Text(text = stringResource(CoreUiR.string.watermark_layer_label), style = MaterialTheme.typography.bodyLarge)
        }
        if (enabled) {
            val spec = WatermarkSliderSpec(
                label = stringResource(CoreUiR.string.watermark_layer_intensity_label),
                valueText = stringResource(CoreUiR.string.watermark_percent_value, percent),
                stateText = stringResource(CoreUiR.string.watermark_layer_intensity_state, percent),
                range = WatermarkLayout.MIN_SECURITY_LAYER..WatermarkLayout.MAX_SECURITY_LAYER,
            )
            WatermarkSliderRow(spec = spec, value = intensity, onValueChange = onIntensityChange)
        }
    }
}

@PreviewLightDark
@Composable
private fun SecurityLayerSectionPreview() {
    AppTheme { SecurityLayerSection(enabled = true, intensity = 0.25f, onEnabledChange = {}, onIntensityChange = {}) }
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme

/** What a slider row shows: [valueText] next to the [label], and [stateText] announced instead of the raw fraction. */
@Immutable
internal data class WatermarkSliderSpec(
    val label: String,
    val valueText: String,
    val stateText: String,
    val range: ClosedFloatingPointRange<Float>,
    val steps: Int = 0,
)

@Composable
internal fun WatermarkSliderRow(spec: WatermarkSliderSpec, value: Float, onValueChange: (Float) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = spec.label, style = MaterialTheme.typography.bodyMedium)
            Text(text = spec.valueText, style = MaterialTheme.typography.bodyMedium)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = spec.range,
            steps = spec.steps,
            modifier = Modifier.fillMaxWidth().semantics { stateDescription = spec.stateText },
        )
    }
}

@PreviewLightDark
@Composable
private fun WatermarkSliderRowPreview() {
    AppTheme {
        WatermarkSliderRow(
            spec = WatermarkSliderSpec(label = "Giro", valueText = "15°", stateText = "15 grados", range = -90f..90f),
            value = 15f,
            onValueChange = {},
        )
    }
}

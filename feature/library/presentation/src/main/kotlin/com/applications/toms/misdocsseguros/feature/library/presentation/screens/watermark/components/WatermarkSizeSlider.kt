package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkLayout
import kotlin.math.roundToInt
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

private const val PERCENT = 100f

@Composable
internal fun WatermarkSizeSlider(size: Float, onSizeChange: (Float) -> Unit, modifier: Modifier = Modifier) {
    val percent = ((size - WatermarkLayout.MIN_SIZE) / (WatermarkLayout.MAX_SIZE - WatermarkLayout.MIN_SIZE) * PERCENT).roundToInt()
    val state = stringResource(CoreUiR.string.watermark_size_state, percent)
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = stringResource(CoreUiR.string.watermark_size_label), style = MaterialTheme.typography.bodyMedium)
        Slider(
            value = size,
            onValueChange = onSizeChange,
            valueRange = WatermarkLayout.MIN_SIZE..WatermarkLayout.MAX_SIZE,
            modifier = Modifier.fillMaxWidth().semantics { stateDescription = state },
        )
    }
}

@PreviewLightDark
@Composable
private fun WatermarkSizeSliderPreview() {
    AppTheme { WatermarkSizeSlider(size = WatermarkLayout.DEFAULT_SIZE, onSizeChange = {}) }
}

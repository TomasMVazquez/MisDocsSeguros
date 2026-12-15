package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun WatermarkField(text: String, onTextChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        label = { Text(stringResource(CoreUiR.string.watermark_text_label)) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge,
        modifier = modifier.fillMaxWidth(),
    )
}

@PreviewLightDark
@Composable
private fun WatermarkFieldPreview() {
    AppTheme { WatermarkField(text = "Solo para alquiler", onTextChange = {}) }
}

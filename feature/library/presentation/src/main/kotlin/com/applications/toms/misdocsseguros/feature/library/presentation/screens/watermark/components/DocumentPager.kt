package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiAction
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

/** «‹ DNI · 1 of 3 ›»: lets the user check the same watermark on each document. */
@Composable
internal fun DocumentPager(name: String, index: Int, count: Int, onAction: (WatermarkUiAction) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = { onAction(WatermarkUiAction.OnPreviousDocumentClick) }, enabled = index > 0) {
            Icon(painterResource(CoreUiR.drawable.ic_chevron_left), contentDescription = stringResource(CoreUiR.string.watermark_previous_document))
        }
        Text(
            text = stringResource(CoreUiR.string.watermark_document_indicator, name, index + 1, count),
            style = MaterialTheme.typography.bodyMedium,
        )
        IconButton(onClick = { onAction(WatermarkUiAction.OnNextDocumentClick) }, enabled = index < count - 1) {
            Icon(painterResource(CoreUiR.drawable.ic_chevron_right), contentDescription = stringResource(CoreUiR.string.watermark_next_document))
        }
    }
}

@PreviewLightDark
@Composable
private fun DocumentPagerPreview() {
    AppTheme { DocumentPager(name = "DNI", index = 0, count = 3, onAction = {}) }
}

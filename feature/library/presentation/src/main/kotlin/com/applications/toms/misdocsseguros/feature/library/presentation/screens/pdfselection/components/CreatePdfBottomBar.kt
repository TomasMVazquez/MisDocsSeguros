package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.PdfSelectionUiAction
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun CreatePdfBottomBar(enabled: Boolean, onAction: (PdfSelectionUiAction) -> Unit, modifier: Modifier = Modifier) {
    BottomAppBar(modifier = modifier) {
        Spacer(modifier = Modifier.weight(1f))
        Button(onClick = { onAction(PdfSelectionUiAction.OnCreateClick) }, enabled = enabled) {
            Text(stringResource(CoreUiR.string.pdf_selection_create))
        }
        Spacer(modifier = Modifier.width(MaterialTheme.spacing.medium))
    }
}

@PreviewLightDark
@Composable
private fun CreatePdfBottomBarPreview() {
    AppTheme { CreatePdfBottomBar(enabled = true, onAction = {}) }
}

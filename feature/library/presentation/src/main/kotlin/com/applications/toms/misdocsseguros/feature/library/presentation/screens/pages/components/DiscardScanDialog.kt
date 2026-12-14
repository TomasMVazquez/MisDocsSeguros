package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun DiscardScanDialog(pageCount: Int, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val body = if (pageCount == 1) {
        stringResource(CoreUiR.string.scan_discard_body_one)
    } else {
        stringResource(CoreUiR.string.scan_discard_body_other, pageCount)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(CoreUiR.string.scan_discard_title)) },
        text = { Text(body) },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(CoreUiR.string.scan_discard_keep)) }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(stringResource(CoreUiR.string.scan_discard_confirm))
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun DiscardScanDialogPreview() {
    AppTheme { DiscardScanDialog(pageCount = 4, onConfirm = {}, onDismiss = {}) }
}

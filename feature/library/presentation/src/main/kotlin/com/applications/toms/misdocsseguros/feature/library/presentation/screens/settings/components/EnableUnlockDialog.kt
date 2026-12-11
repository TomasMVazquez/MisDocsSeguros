package com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.feature.library.presentation.R

@Composable
internal fun EnableUnlockDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.unlock_notice_title)) },
        text = { Text(stringResource(R.string.unlock_notice_body)) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(stringResource(R.string.unlock_confirm_activate)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) }
        },
    )
}

@PreviewLightDark
@Composable
private fun EnableUnlockDialogPreview() {
    AppTheme { EnableUnlockDialog(onConfirm = {}, onDismiss = {}) }
}

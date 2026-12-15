package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun DeleteDocumentDialog(
    name: String,
    isDeleting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(CoreUiR.string.delete_document_title, name)) },
        text = { Text(stringResource(CoreUiR.string.delete_document_message)) },
        // Material places dismiss before confirm, so «Cancelar» comes first for TalkBack too.
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) {
                Text(stringResource(CoreUiR.string.action_cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = !isDeleting,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(stringResource(CoreUiR.string.document_menu_delete))
            }
        },
    )
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun DeleteDocumentDialogPreview() {
    AppTheme { DeleteDocumentDialog(name = "DNI", isDeleting = false, onConfirm = {}, onDismiss = {}) }
}

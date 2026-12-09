package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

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
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.PendingCategoryDeletionUi

@Composable
internal fun DeleteCategoryDialog(
    pending: PendingCategoryDeletionUi,
    onAction: (CategoriesUiAction) -> Unit,
) {
    val message = when (pending.documentCount) {
        0 -> stringResource(R.string.category_delete_message_none)
        1 -> stringResource(R.string.category_delete_message_one)
        else -> stringResource(R.string.category_delete_message_many, pending.documentCount)
    }
    AlertDialog(
        onDismissRequest = { onAction(CategoriesUiAction.OnDeleteDismiss) },
        title = { Text(stringResource(R.string.category_delete_title, pending.name)) },
        text = { Text(message) },
        dismissButton = {
            TextButton(onClick = { onAction(CategoriesUiAction.OnDeleteDismiss) }, enabled = !pending.isDeleting) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAction(CategoriesUiAction.OnDeleteConfirm) },
                enabled = !pending.isDeleting,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(stringResource(R.string.category_menu_delete))
            }
        },
    )
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun DeleteCategoryDialogPreview() {
    AppTheme {
        DeleteCategoryDialog(pending = PendingCategoryDeletionUi(id = 6, name = "Hogar", documentCount = 2), onAction = {})
    }
}

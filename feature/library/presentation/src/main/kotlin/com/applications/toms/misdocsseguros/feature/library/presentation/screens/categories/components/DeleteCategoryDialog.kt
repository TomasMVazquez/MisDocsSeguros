package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.UiText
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
    val destination = pending.destinationName.asString()
    val message = when {
        pending.documentCount == 0 -> stringResource(R.string.category_delete_message_none)
        pending.documentCount == 1 && pending.recreatesDestination -> stringResource(R.string.category_delete_message_recreate_one, destination)
        pending.recreatesDestination -> stringResource(R.string.category_delete_message_recreate_many, pending.documentCount, destination)
        pending.documentCount == 1 -> stringResource(R.string.category_delete_message_one, destination)
        else -> stringResource(R.string.category_delete_message_many, pending.documentCount, destination)
    }
    AlertDialog(
        onDismissRequest = { onAction(CategoriesUiAction.OnDeleteDismiss) },
        title = { Text(stringResource(R.string.category_delete_title, pending.name.asString())) },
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

private val previewPending = PendingCategoryDeletionUi(
    id = 6,
    name = UiText.DynamicString("Hogar"),
    documentCount = 2,
    destinationName = UiText.StringResource(R.string.category_other),
    recreatesDestination = false,
)

@PreviewLightDark
@FontScalePreviews
@Composable
private fun DeleteCategoryDialogPreview() {
    AppTheme {
        DeleteCategoryDialog(pending = previewPending, onAction = {})
    }
}

@PreviewLightDark
@Composable
private fun DeleteCategoryDialogRecreatePreview() {
    AppTheme {
        DeleteCategoryDialog(pending = previewPending.copy(recreatesDestination = true), onAction = {})
    }
}

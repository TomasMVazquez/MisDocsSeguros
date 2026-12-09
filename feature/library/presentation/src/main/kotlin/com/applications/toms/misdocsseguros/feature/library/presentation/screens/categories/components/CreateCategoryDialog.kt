package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CreateCategoryDialogUi

@Composable
internal fun CreateCategoryDialog(
    dialog: CreateCategoryDialogUi,
    onAction: (CategoriesUiAction) -> Unit,
) {
    AlertDialog(
        onDismissRequest = { onAction(CategoriesUiAction.OnCreateDismiss) },
        title = { Text(stringResource(R.string.category_create_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                val error = dialog.error
                OutlinedTextField(
                    value = dialog.name,
                    onValueChange = { onAction(CategoriesUiAction.OnNameChanged(it)) },
                    label = { Text(stringResource(R.string.category_name_label)) },
                    isError = error != null,
                    supportingText = error?.let { message ->
                        { Text(text = message.asString(), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onAction(CategoriesUiAction.OnCreateConfirm) }),
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.category_icon_label),
                    style = MaterialTheme.typography.labelLarge,
                )
                CategoryIconGrid(
                    selectedIcon = dialog.icon,
                    onIconSelected = { onAction(CategoriesUiAction.OnIconSelected(it)) },
                )
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(CategoriesUiAction.OnCreateDismiss) }, enabled = !dialog.isSaving) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = { onAction(CategoriesUiAction.OnCreateConfirm) }, enabled = !dialog.isSaving) {
                Text(stringResource(R.string.category_create_confirm))
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun CreateCategoryDialogPreview() {
    AppTheme { CreateCategoryDialog(dialog = CreateCategoryDialogUi(name = "Hogar"), onAction = {}) }
}

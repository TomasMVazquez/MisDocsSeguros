package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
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
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryDialogUi

@Composable
internal fun CategoryDialog(
    dialog: CategoryDialogUi,
    onAction: (CategoriesUiAction) -> Unit,
) {
    val isRenaming = dialog.editingId != null
    AlertDialog(
        onDismissRequest = { onAction(CategoriesUiAction.OnDialogDismiss) },
        title = { Text(stringResource(if (isRenaming) R.string.category_rename_title else R.string.category_create_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                val error = dialog.error
                val nameFocusRequester = remember { FocusRequester() }
                OutlinedTextField(
                    value = dialog.name,
                    onValueChange = { onAction(CategoriesUiAction.OnNameChanged(it)) },
                    label = { Text(stringResource(R.string.category_name_label)) },
                    isError = error != null,
                    supportingText = error?.let { message ->
                        { Text(text = message.asString(), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
                    },
                    trailingIcon = if (dialog.canClearName) {
                        {
                            IconButton(
                                onClick = {
                                    onAction(CategoriesUiAction.OnNameChanged(""))
                                    nameFocusRequester.requestFocus()
                                },
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_close),
                                    contentDescription = stringResource(R.string.category_name_clear),
                                )
                            }
                        }
                    } else {
                        null
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onAction(CategoriesUiAction.OnSaveConfirm) }),
                    modifier = Modifier.fillMaxWidth().focusRequester(nameFocusRequester),
                )
                if (dialog.canPickIcon) {
                    Text(
                        text = stringResource(R.string.category_icon_label),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    CategoryIconGrid(
                        selectedIcon = dialog.icon,
                        onIconSelected = { onAction(CategoriesUiAction.OnIconSelected(it)) },
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(CategoriesUiAction.OnDialogDismiss) }, enabled = !dialog.isSaving) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        confirmButton = {
            TextButton(onClick = { onAction(CategoriesUiAction.OnSaveConfirm) }, enabled = !dialog.isSaving) {
                Text(stringResource(if (isRenaming) R.string.category_rename_confirm else R.string.category_create_confirm))
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun CategoryDialogPreview() {
    AppTheme { CategoryDialog(dialog = CategoryDialogUi(name = "Hogar"), onAction = {}) }
}

@PreviewLightDark
@Composable
private fun RenameCategoryDialogPreview() {
    AppTheme { CategoryDialog(dialog = CategoryDialogUi(editingId = 6, name = "Hogar"), onAction = {}) }
}

@PreviewLightDark
@Composable
private fun RenamePredefinedCategoryDialogPreview() {
    AppTheme { CategoryDialog(dialog = CategoryDialogUi(editingId = 2, name = "Trabajo", canPickIcon = false), onAction = {}) }
}

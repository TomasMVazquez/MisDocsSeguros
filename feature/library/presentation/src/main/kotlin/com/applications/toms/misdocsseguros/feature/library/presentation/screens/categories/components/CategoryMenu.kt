package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction

@Composable
internal fun CategoryMenu(categoryId: Long, expanded: Boolean, onAction: (CategoriesUiAction) -> Unit) {
    DropdownMenu(expanded = expanded, onDismissRequest = { onAction(CategoriesUiAction.OnCategoryMenuDismiss) }) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.category_menu_rename)) },
            onClick = { onAction(CategoriesUiAction.OnRenameClick(categoryId)) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_edit), contentDescription = null) },
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.category_menu_delete)) },
            onClick = { onAction(CategoriesUiAction.OnDeleteClick(categoryId)) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_delete), contentDescription = null) },
            colors = MenuDefaults.itemColors(
                textColor = MaterialTheme.colorScheme.error,
                leadingIconColor = MaterialTheme.colorScheme.error,
            ),
        )
    }
}

@PreviewLightDark
@Composable
private fun CategoryMenuPreview() {
    AppTheme { CategoryMenu(categoryId = 6, expanded = true, onAction = {}) }
}

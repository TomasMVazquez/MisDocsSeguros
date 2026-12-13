package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryRowUi
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun CategoryMenu(category: CategoryRowUi, expanded: Boolean, onAction: (CategoriesUiAction) -> Unit) {
    DropdownMenu(expanded = expanded, onDismissRequest = { onAction(CategoriesUiAction.OnCategoryMenuDismiss) }) {
        DropdownMenuItem(
            text = { Text(stringResource(CoreUiR.string.category_menu_rename)) },
            onClick = { onAction(CategoriesUiAction.OnRenameClick(category.id)) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_edit), contentDescription = null) },
        )
        DropdownMenuItem(
            text = { Text(stringResource(CoreUiR.string.category_menu_delete)) },
            onClick = { onAction(CategoriesUiAction.OnDeleteClick(category.id)) },
            enabled = category.deleteBlockedReason == null,
            leadingIcon = { Icon(painterResource(R.drawable.ic_delete), contentDescription = null) },
            colors = MenuDefaults.itemColors(
                textColor = MaterialTheme.colorScheme.error,
                leadingIconColor = MaterialTheme.colorScheme.error,
            ),
        )
        category.deleteBlockedReason?.let { reason ->
            Text(
                text = reason.asString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryMenuPreview() {
    AppTheme { CategoryMenu(category = CategoryRowUi(6, UiText.DynamicString("Hogar"), R.drawable.ic_category_home), expanded = true, onAction = {}) }
}

@PreviewLightDark
@Composable
private fun CategoryMenuDeleteBlockedPreview() {
    AppTheme {
        CategoryMenu(
            category = CategoryRowUi(
                id = 5,
                label = UiText.StringResource(CoreUiR.string.category_other),
                icon = R.drawable.ic_category_other,
                deleteBlockedReason = UiText.StringResource(CoreUiR.string.category_delete_blocked_other_with_documents),
            ),
            expanded = true,
            onAction = {},
        )
    }
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.accessibility.accessibilityBlock
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryRowUi

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun CategoryRow(
    category: CategoryRowUi,
    isMenuOpen: Boolean,
    onAction: (CategoriesUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val moreLabel = stringResource(R.string.document_card_more_options_action)
    val openMenu = { onAction(CategoriesUiAction.OnCategoryMenuClick(category.id)) }
    val rowModifier = if (category.isCustom) {
        modifier.combinedClickable(
            role = Role.Button,
            onClickLabel = moreLabel,
            onClick = openMenu,
            onLongClickLabel = moreLabel,
            onLongClick = openMenu,
        ).accessibilityBlock()
    } else {
        modifier
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = rowModifier
            .fillMaxWidth()
            .heightIn(min = MaterialTheme.sizes.categoryIconCell)
            .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small),
    ) {
        Icon(
            painter = painterResource(category.icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(MaterialTheme.spacing.medium))
        Text(text = category.label.asString(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        if (category.isCustom) {
            Box {
                IconButton(onClick = openMenu) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more_vert),
                        contentDescription = stringResource(R.string.category_more_options, category.label.asString()),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                CategoryMenu(categoryId = category.id, expanded = isMenuOpen, onAction = onAction)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryRowPreview() {
    AppTheme {
        CategoryRow(
            category = CategoryRowUi(6, UiText.DynamicString("Hogar"), R.drawable.ic_category_home, isCustom = true),
            isMenuOpen = false,
            onAction = {},
        )
    }
}

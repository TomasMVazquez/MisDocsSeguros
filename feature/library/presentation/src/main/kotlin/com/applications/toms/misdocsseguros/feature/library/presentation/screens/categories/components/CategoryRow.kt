package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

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
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.accessibility.accessibilityBlock
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryRowUi
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun CategoryRow(
    category: CategoryRowUi,
    isMenuOpen: Boolean,
    onAction: (CategoriesUiAction) -> Unit,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier? = null,
) {
    val moreLabel = stringResource(CoreUiR.string.document_card_more_options_action)
    val openMenu = { onAction(CategoriesUiAction.OnCategoryMenuClick(category.id)) }
    val position = stringResource(CoreUiR.string.category_position, category.position, category.count)
    val moveUpLabel = stringResource(CoreUiR.string.category_move_up)
    val moveDownLabel = stringResource(CoreUiR.string.category_move_down)
    val index = category.position - 1
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .combinedClickable(
                role = Role.Button,
                onClickLabel = moreLabel,
                onClick = openMenu,
                onLongClickLabel = moreLabel,
                onLongClick = openMenu,
            )
            .semantics {
                if (category.count > 1) stateDescription = position
                customActions = buildList {
                    if (category.moveUpAvailable) {
                        add(CustomAccessibilityAction(moveUpLabel) { onAction(CategoriesUiAction.OnCategoryMoved(category.id, index - 1)); true })
                    }
                    if (category.moveDownAvailable) {
                        add(CustomAccessibilityAction(moveDownLabel) { onAction(CategoriesUiAction.OnCategoryMoved(category.id, index + 1)); true })
                    }
                }
            }
            .accessibilityBlock()
            .fillMaxWidth()
            .heightIn(min = MaterialTheme.sizes.categoryIconCell)
            .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small),
    ) {
        dragHandleModifier?.let { CategoryDragHandle(it) }
        Icon(
            painter = painterResource(category.icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(MaterialTheme.spacing.medium))
        Text(text = category.label.asString(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Box {
            IconButton(onClick = openMenu) {
                Icon(
                    painter = painterResource(R.drawable.ic_more_vert),
                    contentDescription = stringResource(CoreUiR.string.category_more_options, category.label.asString()),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            CategoryMenu(category = category, expanded = isMenuOpen, onAction = onAction)
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryRowPreview() {
    AppTheme {
        CategoryRow(
            category = CategoryRowUi(6, UiText.DynamicString("Hogar"), R.drawable.ic_category_home),
            isMenuOpen = false,
            onAction = {},
        )
    }
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiState

@Composable
internal fun CategoriesList(
    state: CategoriesUiState,
    contentPadding: PaddingValues,
    onAction: (CategoriesUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(
            start = contentPadding.calculateStartPadding(layoutDirection),
            top = contentPadding.calculateTopPadding(),
            end = contentPadding.calculateEndPadding(layoutDirection),
            bottom = contentPadding.calculateBottomPadding() + MaterialTheme.sizes.fabClearance,
        ),
    ) {
        items(state.predefined, key = { it.id }) { category -> CategoryRow(category, isMenuOpen = false, onAction = onAction) }
        item(key = MY_CATEGORIES_HEADER_KEY) {
            Text(
                text = stringResource(R.string.categories_mine),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small)
                    .semantics { heading() },
            )
        }
        if (state.custom.isEmpty()) {
            item(key = NONE_YET_KEY) {
                Text(
                    text = stringResource(R.string.categories_none_yet),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small),
                )
            }
        } else {
            items(state.custom, key = { it.id }) { category ->
                CategoryRow(category, isMenuOpen = category.id == state.menuCategoryId, onAction = onAction)
            }
        }
    }
}

private const val MY_CATEGORIES_HEADER_KEY = "my-categories-header"
private const val NONE_YET_KEY = "none-yet"

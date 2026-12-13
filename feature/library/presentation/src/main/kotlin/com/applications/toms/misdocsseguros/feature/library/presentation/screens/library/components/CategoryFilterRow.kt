package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.CategoryFilterUi
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun CategoryFilterRow(
    filters: List<CategoryFilterUi>,
    onFilterClick: (categoryId: Long?) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = MaterialTheme.spacing.medium),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding)
            // Groups the chips so TalkBack announces the position, e.g. "3 of 6".
            .selectableGroup()
            .semantics { collectionInfo = CollectionInfo(rowCount = 1, columnCount = filters.size) },
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        filters.forEachIndexed { index, filter ->
            FilterChip(
                selected = filter.isSelected,
                onClick = { onFilterClick(filter.categoryId) },
                label = { Text(text = filter.label.asString()) },
                leadingIcon = if (filter.isSelected) {
                    {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            modifier = Modifier.size(FilterChipDefaults.IconSize),
                        )
                    }
                } else {
                    null
                },
                // Only one filter at a time: TalkBack announces them as radio buttons.
                modifier = Modifier.semantics {
                    role = Role.RadioButton
                    collectionItemInfo = CollectionItemInfo(rowIndex = 0, rowSpan = 1, columnIndex = index, columnSpan = 1)
                },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CategoryFilterRowPreview() {
    AppTheme {
        CategoryFilterRow(
            filters = listOf(
                CategoryFilterUi(null, UiText.StringResource(CoreUiR.string.library_filter_all), isSelected = false),
                CategoryFilterUi(1, UiText.StringResource(CoreUiR.string.category_identity), isSelected = false),
                CategoryFilterUi(2, UiText.StringResource(CoreUiR.string.category_work), isSelected = true),
                CategoryFilterUi(3, UiText.StringResource(CoreUiR.string.category_vehicle), isSelected = false),
            ),
            onFilterClick = {},
        )
    }
}

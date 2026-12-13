package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.EmptyState
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun CategoryEmptyState(categoryLabel: UiText, onAddClick: () -> Unit, modifier: Modifier = Modifier) {
    // Same scroll as LibraryEmptyState: landscape or large fonts must never cut the texts.
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(vertical = MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EmptyState(
                title = stringResource(CoreUiR.string.library_category_empty_title, categoryLabel.asString()),
                message = stringResource(CoreUiR.string.library_category_empty_message),
            )
            Button(onClick = onAddClick) {
                Text(text = stringResource(CoreUiR.string.library_add_document))
            }
        }
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun CategoryEmptyStatePreview() {
    AppTheme { CategoryEmptyState(categoryLabel = UiText.StringResource(CoreUiR.string.category_health), onAddClick = {}) }
}

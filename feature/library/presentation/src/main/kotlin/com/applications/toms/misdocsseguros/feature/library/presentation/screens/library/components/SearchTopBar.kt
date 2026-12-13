package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchTopBar(query: String, onAction: (LibraryUiAction) -> Unit, modifier: Modifier = Modifier) {
    TopAppBar(
        modifier = modifier,
        navigationIcon = {
            IconButton(onClick = { onAction(LibraryUiAction.OnSearchClose) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(CoreUiR.string.library_search_close),
                )
            }
        },
        title = {
            SearchField(query = query, onQueryChange = { onAction(LibraryUiAction.OnSearchQueryChange(it)) })
        },
        actions = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onAction(LibraryUiAction.OnSearchQueryChange("")) }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(CoreUiR.string.library_search_clear),
                    )
                }
            }
        },
    )
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun SearchTopBarPreview() {
    AppTheme { SearchTopBar(query = "nomina", onAction = {}) }
}

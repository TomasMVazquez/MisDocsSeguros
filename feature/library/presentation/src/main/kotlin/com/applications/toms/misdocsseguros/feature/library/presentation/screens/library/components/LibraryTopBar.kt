package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LibraryTopBar(
    searchQuery: String?,
    canSearch: Boolean,
    canCreatePdf: Boolean,
    isMenuVisible: Boolean,
    onAction: (LibraryUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (searchQuery != null) {
        SearchTopBar(query = searchQuery, onAction = onAction, modifier = modifier)
        return
    }
    TopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = stringResource(CoreUiR.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
        },
        actions = {
            if (canSearch) {
                IconButton(onClick = { onAction(LibraryUiAction.OnSearchOpen) }) {
                    Icon(
                        painter = painterResource(CoreUiR.drawable.ic_search),
                        contentDescription = stringResource(CoreUiR.string.library_search_open),
                    )
                }
            }
            LibraryTopMenu(expanded = isMenuVisible, canCreatePdf = canCreatePdf, onAction = onAction)
        },
    )
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun LibraryTopBarPreview() {
    AppTheme { LibraryTopBar(searchQuery = null, canSearch = true, canCreatePdf = true, isMenuVisible = false, onAction = {}) }
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.AppTopBar
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiState
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LibraryTopBar(
    state: LibraryUiState,
    onAction: (LibraryUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.searchQuery != null) {
        SearchTopBar(query = state.searchQuery, onAction = onAction, modifier = modifier)
        return
    }
    if (state.selection != null) {
        SelectionTopBar(
            selectedCount = state.selection.size,
            canShare = state.selection.isNotEmpty() && !state.isPreparingShare,
            onAction = onAction,
            modifier = modifier,
        )
        return
    }
    AppTopBar(
        modifier = modifier,
        title = {
            Text(
                text = stringResource(CoreUiR.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
        },
        actions = {
            if (state.canSearch) {
                IconButton(onClick = { onAction(LibraryUiAction.OnSearchOpen) }) {
                    Icon(
                        painter = painterResource(CoreUiR.drawable.ic_search),
                        contentDescription = stringResource(CoreUiR.string.library_search_open),
                    )
                }
            }
            LibraryTopMenu(
                expanded = state.isTopMenuVisible,
                canShareMany = state.canSearch,
                canCreatePdf = state.hasImages,
                onAction = onAction,
            )
        },
    )
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun LibraryTopBarPreview() {
    AppTheme { LibraryTopBar(state = LibraryUiState(isLoading = false, canSearch = true, hasImages = true), onAction = {}) }
}

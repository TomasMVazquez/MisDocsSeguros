package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.AddDocumentSheet
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.CategoryEmptyState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.CategoryFilterRow
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.DeleteDocumentDialog
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.DocumentList
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.LibraryEmptyState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.CategoryFilterUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.DocumentCardUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiState
import kotlin.time.Instant
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryContent(
    state: LibraryUiState,
    onAction: (LibraryUiAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(CoreUiR.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                },
            )
        },
        floatingActionButton = {
            if (!state.isLoading) {
                FloatingActionButton(onClick = { onAction(LibraryUiAction.OnAddClick) }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = stringResource(R.string.library_add_document),
                    )
                }
            }
        },
    ) { innerPadding ->
        when {
            // Nothing until the first list arrives, so the empty state never flashes.
            state.isLoading -> Box(Modifier.fillMaxSize().padding(innerPadding))
            // No chips without documents: the general empty state, as before HU-12.
            state.filters.isEmpty() -> LibraryEmptyState(
                onAddClick = { onAction(LibraryUiAction.OnAddClick) },
                modifier = Modifier.padding(innerPadding),
            )
            else -> Column(Modifier.fillMaxSize().padding(top = innerPadding.calculateTopPadding())) {
                CategoryFilterRow(
                    filters = state.filters,
                    onFilterClick = { onAction(LibraryUiAction.OnCategoryFilterClick(it)) },
                    modifier = Modifier.padding(vertical = MaterialTheme.spacing.small),
                )
                val emptyCategoryLabel = state.emptyCategoryLabel
                if (emptyCategoryLabel != null) {
                    CategoryEmptyState(
                        categoryLabel = emptyCategoryLabel,
                        onAddClick = { onAction(LibraryUiAction.OnAddClick) },
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = innerPadding.calculateBottomPadding()),
                    )
                } else {
                    DocumentList(
                        documents = state.documents,
                        onDocumentClick = { onAction(LibraryUiAction.OnDocumentClick(it)) },
                        menuDocumentId = state.menuDocumentId,
                        onMoreClick = { onAction(LibraryUiAction.OnDocumentMenuClick(it)) },
                        onMenuDismiss = { onAction(LibraryUiAction.OnDocumentMenuDismiss) },
                        onDeleteClick = { onAction(LibraryUiAction.OnDeleteDocumentClick(it)) },
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
    if (state.isAddSheetVisible) {
        AddDocumentSheet(
            onImportFromGallery = { onAction(LibraryUiAction.OnImportFromGalleryClick) },
            onImportFromFiles = { onAction(LibraryUiAction.OnImportFromFilesClick) },
            onDismiss = { onAction(LibraryUiAction.OnAddSheetDismiss) },
        )
    }
    state.pendingDeletion?.let { pending ->
        DeleteDocumentDialog(
            name = pending.name,
            isDeleting = state.isDeleting,
            onConfirm = { onAction(LibraryUiAction.OnDeleteConfirm) },
            onDismiss = { onAction(LibraryUiAction.OnDeleteCancel) },
        )
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun LibraryContentEmptyPreview() {
    AppTheme { LibraryContent(state = LibraryUiState(isLoading = false), onAction = {}) }
}

@PreviewLightDark
@Composable
private fun LibraryContentPreview() {
    AppTheme {
        LibraryContent(
            state = LibraryUiState(
                isLoading = false,
                filters = listOf(
                    CategoryFilterUi(null, UiText.StringResource(R.string.library_filter_all), isSelected = true),
                    CategoryFilterUi(1, UiText.StringResource(R.string.category_identity), isSelected = false),
                    CategoryFilterUi(2, UiText.StringResource(R.string.category_work), isSelected = false),
                ),
                documents = listOf(
                    DocumentCardUi("1", "DNI", UiText.StringResource(R.string.category_identity), Instant.fromEpochMilliseconds(1_765_180_800_000), null, isViewable = true),
                    DocumentCardUi("2", "Nómina noviembre", UiText.StringResource(R.string.category_work), Instant.fromEpochMilliseconds(1_764_662_400_000), null, isViewable = true),
                ),
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun LibraryContentEmptyCategoryPreview() {
    AppTheme {
        LibraryContent(
            state = LibraryUiState(
                isLoading = false,
                filters = listOf(
                    CategoryFilterUi(null, UiText.StringResource(R.string.library_filter_all), isSelected = false),
                    CategoryFilterUi(4, UiText.StringResource(R.string.category_health), isSelected = true),
                ),
                emptyCategoryLabel = UiText.StringResource(R.string.category_health),
            ),
            onAction = {},
        )
    }
}

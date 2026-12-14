package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.AddDocumentSheet
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.CameraPermissionSettingsDialog
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.CategoryEmptyState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.CategoryFilterRow
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.DeleteDocumentDialog
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.DocumentList
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.LibraryEmptyState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.LibraryTopBar
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.NoScreenLockBanner
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.SearchEmptyState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.components.SharePreparingIndicator
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.CategoryFilterUi
import com.applications.toms.misdocsseguros.feature.library.presentation.share.OnShareOptionsAction
import com.applications.toms.misdocsseguros.feature.library.presentation.share.ShareOptionsSheet
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.DocumentCardUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryBanner
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiState
import kotlin.time.Instant
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
fun LibraryContent(
    state: LibraryUiState,
    onAction: (LibraryUiAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    banner: LibraryBanner = LibraryBanner.None,
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                LibraryTopBar(
                    state = state,
                    onAction = onAction,
                )
                if (state.isPreparingShare) SharePreparingIndicator()
                when (banner) {
                    LibraryBanner.None -> Unit
                    LibraryBanner.NoScreenLock -> NoScreenLockBanner(text = stringResource(CoreUiR.string.library_no_screen_lock_banner))
                    LibraryBanner.UnlockOff -> NoScreenLockBanner(text = stringResource(CoreUiR.string.library_unlock_off_banner))
                }
            }
        },
        floatingActionButton = {
            if (!state.isLoading && state.searchQuery == null && state.selection == null) {
                FloatingActionButton(onClick = { onAction(LibraryUiAction.OnAddClick) }) {
                    Icon(
                        painter = painterResource(CoreUiR.drawable.ic_add),
                        contentDescription = stringResource(CoreUiR.string.library_add_document),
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
                when {
                    emptyCategoryLabel != null -> CategoryEmptyState(
                        categoryLabel = emptyCategoryLabel,
                        onAddClick = { onAction(LibraryUiAction.OnAddClick) },
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = innerPadding.calculateBottomPadding()),
                    )
                    state.noSearchResults -> SearchEmptyState(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = innerPadding.calculateBottomPadding()),
                    )
                    else -> DocumentList(
                        documents = state.documents,
                        menuDocumentId = state.menuDocumentId,
                        bottomPadding = innerPadding.calculateBottomPadding(),
                        onAction = onAction,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
    if (state.isAddSheetVisible) {
        AddDocumentSheet(canTakePhoto = state.canTakePhoto, onAction = onAction)
    }
    if (state.pendingShareIds != null) {
        ShareOptionsSheet(
            onAction = { option ->
                onAction(
                    when (option) {
                        OnShareOptionsAction.OnAsIs -> LibraryUiAction.OnShareAsIsClick
                        OnShareOptionsAction.OnWithWatermark -> LibraryUiAction.OnShareWithWatermarkClick
                        OnShareOptionsAction.OnDismiss -> LibraryUiAction.OnShareOptionsDismiss
                    },
                )
            },
        )
    }
    if (state.isCameraSettingsDialogVisible) {
        CameraPermissionSettingsDialog(
            onOpenSettings = { onAction(LibraryUiAction.OnOpenAppSettingsClick) },
            onDismiss = { onAction(LibraryUiAction.OnCameraSettingsDialogDismiss) },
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
                    CategoryFilterUi(null, UiText.StringResource(CoreUiR.string.library_filter_all), isSelected = true),
                    CategoryFilterUi(1, UiText.StringResource(CoreUiR.string.category_identity), isSelected = false),
                    CategoryFilterUi(2, UiText.StringResource(CoreUiR.string.category_work), isSelected = false),
                ),
                documents = listOf(
                    DocumentCardUi("1", "DNI", UiText.StringResource(CoreUiR.string.category_identity), Instant.fromEpochMilliseconds(1_765_180_800_000), null),
                    DocumentCardUi("2", "Nómina noviembre", UiText.StringResource(CoreUiR.string.category_work), Instant.fromEpochMilliseconds(1_764_662_400_000), null),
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
                    CategoryFilterUi(null, UiText.StringResource(CoreUiR.string.library_filter_all), isSelected = false),
                    CategoryFilterUi(4, UiText.StringResource(CoreUiR.string.category_health), isSelected = true),
                ),
                emptyCategoryLabel = UiText.StringResource(CoreUiR.string.category_health),
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun LibraryContentNoSearchResultsPreview() {
    AppTheme {
        LibraryContent(
            state = LibraryUiState(
                isLoading = false,
                searchQuery = "pasaporte",
                canSearch = true,
                noSearchResults = true,
                filters = listOf(CategoryFilterUi(null, UiText.StringResource(CoreUiR.string.library_filter_all), isSelected = true)),
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun LibraryContentSelectionPreview() {
    AppTheme {
        LibraryContent(
            state = LibraryUiState(
                isLoading = false,
                selection = setOf("1"),
                filters = listOf(CategoryFilterUi(null, UiText.StringResource(CoreUiR.string.library_filter_all), isSelected = true)),
                documents = listOf(
                    DocumentCardUi("1", "DNI", UiText.StringResource(CoreUiR.string.category_identity), Instant.fromEpochMilliseconds(1_765_180_800_000), null, isSelected = true),
                    DocumentCardUi("2", "Nómina noviembre", UiText.StringResource(CoreUiR.string.category_work), Instant.fromEpochMilliseconds(1_764_662_400_000), null, isSelected = false),
                ),
            ),
            onAction = {},
        )
    }
}

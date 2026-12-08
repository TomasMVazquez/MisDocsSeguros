package com.applications.toms.misdocsseguros.feature.library.presentation.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.EmptyState
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.navigation.DocumentDetailsKey
import kotlin.time.Instant
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.androidx.compose.koinViewModel
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
fun LibraryRoute(
    onOpenDocumentDetails: (DocumentDetailsKey) -> Unit,
    onOpenDocument: (documentId: String) -> Unit,
    viewModel: LibraryViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onAction(LibraryUiAction.OnPhotoPicked(uri?.toString()))
    }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        viewModel.onAction(LibraryUiAction.OnFilePicked(uri?.toString()))
    }
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            LibraryUiEffect.LaunchPhotoPicker ->
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            is LibraryUiEffect.NavigateToDocumentViewer -> onOpenDocument(effect.documentId)
            LibraryUiEffect.LaunchFilePicker -> filePicker.launch(IMPORTABLE_MIME_TYPES)
            is LibraryUiEffect.NavigateToDocumentDetails ->
                onOpenDocumentDetails(DocumentDetailsKey(effect.sourceUri, effect.suggestedName))
            is LibraryUiEffect.ShowError -> scope.launch {
                snackbarHostState.showSnackbar(effect.message.asString(context))
            }
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        LibraryScreen(state = state, onAction = viewModel::onAction, snackbarHostState = snackbarHostState)
    }
}

private val IMPORTABLE_MIME_TYPES = arrayOf("image/*", "application/pdf")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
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
            state.documents.isEmpty() -> EmptyLibrary(
                onAddClick = { onAction(LibraryUiAction.OnAddClick) },
                modifier = Modifier.padding(innerPadding),
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(
                    start = MaterialTheme.spacing.medium,
                    end = MaterialTheme.spacing.medium,
                    top = innerPadding.calculateTopPadding() + MaterialTheme.spacing.small,
                    // Room for the FAB so it never covers the last card.
                    bottom = innerPadding.calculateBottomPadding() + MaterialTheme.sizes.fabClearance,
                ),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall),
            ) {
                items(state.documents, key = { it.id }) { document ->
                    DocumentCard(
                        document,
                        onClick = if (document.isViewable) {
                            { onAction(LibraryUiAction.OnDocumentClick(document.id)) }
                        } else {
                            null
                        },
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
}

@Composable
private fun EmptyLibrary(onAddClick: () -> Unit, modifier: Modifier = Modifier) {
    // Scrollable so that landscape or very large font scales never cut the texts; centred
    // vertically while it fits (min height = the visible area).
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
                title = stringResource(R.string.library_empty_title),
                message = stringResource(R.string.library_empty_message),
            )
            Button(onClick = onAddClick) {
                Text(text = stringResource(R.string.library_add_document))
            }
        }
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun LibraryScreenEmptyPreview() {
    AppTheme { LibraryScreen(state = LibraryUiState(isLoading = false), onAction = {}) }
}

@PreviewLightDark
@Composable
private fun LibraryScreenContentPreview() {
    AppTheme {
        LibraryScreen(
            state = LibraryUiState(
                isLoading = false,
                documents = listOf(
                    DocumentCardUi("1", "DNI", UiText.StringResource(R.string.category_identity), Instant.fromEpochMilliseconds(1_765_180_800_000), null, isViewable = true),
                    DocumentCardUi("2", "Nómina noviembre", UiText.StringResource(R.string.category_work), Instant.fromEpochMilliseconds(1_764_662_400_000), null, isViewable = true),
                ),
            ),
            onAction = {},
        )
    }
}

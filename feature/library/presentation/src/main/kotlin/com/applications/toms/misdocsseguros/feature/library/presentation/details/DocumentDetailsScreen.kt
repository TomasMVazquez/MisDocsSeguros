package com.applications.toms.misdocsseguros.feature.library.presentation.details

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.model.formatDocumentDate
import kotlin.time.Clock
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun DocumentDetailsRoute(
    sourceUri: String,
    suggestedName: String?,
    onBack: () -> Unit,
    viewModel: DocumentDetailsViewModel = koinViewModel { parametersOf(sourceUri) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val retryLabel = stringResource(R.string.action_retry)

    // The default name needs string resources and today's date, so the screen provides it once.
    val locale = LocalConfiguration.current.locales[0]
    val defaultName = stringResource(R.string.document_default_name, formatDocumentDate(Clock.System.now(), locale))
    LaunchedEffect(Unit) { viewModel.onAction(DocumentDetailsUiAction.OnNameSuggested(suggestedName ?: defaultName)) }

    // Leaving mid-save would cancel the copy; system back is held like the Close button until it ends.
    BackHandler(enabled = state.isSaving) {}

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            DocumentDetailsUiEffect.NavigateBack -> onBack()
            is DocumentDetailsUiEffect.ShowError -> scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = effect.message.asString(context),
                    actionLabel = retryLabel,
                )
                if (result == SnackbarResult.ActionPerformed) viewModel.onAction(DocumentDetailsUiAction.OnSaveClick)
            }
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        DocumentDetailsScreen(state = state, onAction = viewModel::onAction, snackbarHostState = snackbarHostState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentDetailsScreen(
    state: DocumentDetailsUiState,
    onAction: (DocumentDetailsUiAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { onAction(DocumentDetailsUiAction.OnCloseClick) }, enabled = !state.isSaving) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.document_details_close),
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.document_details_title),
                        modifier = Modifier.semantics { heading() },
                    )
                },
            )
        },
    ) { innerPadding ->
        if (state.isSaving) {
            Saving(modifier = Modifier.padding(innerPadding))
        } else {
            DocumentDetailsForm(state = state, onAction = onAction, modifier = Modifier.padding(innerPadding))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DocumentDetailsForm(
    state: DocumentDetailsUiState,
    onAction: (DocumentDetailsUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(MaterialTheme.spacing.medium),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        AsyncImage(
            model = state.sourceUri,
            imageLoader = currentDocumentImageLoader(),
            contentDescription = stringResource(R.string.document_details_preview_description),
            contentScale = ContentScale.Fit,
            error = painterResource(R.drawable.ic_document),
            modifier = Modifier
                .fillMaxWidth()
                .height(MaterialTheme.sizes.documentPreviewHeight)
                .clip(MaterialTheme.shapes.medium),
        )
        val nameError = state.nameError
        OutlinedTextField(
            value = state.name.orEmpty(),
            onValueChange = { onAction(DocumentDetailsUiAction.OnNameChange(it)) },
            label = { Text(text = stringResource(R.string.document_details_name)) },
            isError = nameError != null,
            supportingText = if (nameError != null) {
                { Text(text = nameError.asString()) }
            } else {
                null
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.document_details_category),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            // Groups the chips so TalkBack announces the position, e.g. "1 of 5".
            modifier = Modifier.selectableGroup(),
        ) {
            state.categories.forEach { category ->
                FilterChip(
                    selected = category.id == state.selectedCategoryId,
                    onClick = { onAction(DocumentDetailsUiAction.OnCategoryClick(category.id)) },
                    label = { Text(text = category.label.asString()) },
                    // Only one category per document: TalkBack announces them as radio buttons.
                    modifier = Modifier.semantics { role = Role.RadioButton },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small, Alignment.End),
        ) {
            TextButton(onClick = { onAction(DocumentDetailsUiAction.OnCloseClick) }) {
                Text(text = stringResource(R.string.document_details_cancel))
            }
            Button(onClick = { onAction(DocumentDetailsUiAction.OnSaveClick) }, enabled = state.canSave) {
                Text(text = stringResource(R.string.document_details_save))
            }
        }
    }
}

@Composable
private fun Saving(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall),
        ) {
            CircularProgressIndicator()
            Text(text = stringResource(R.string.document_details_saving))
        }
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun DocumentDetailsScreenPreview() {
    AppTheme {
        DocumentDetailsScreen(
            state = DocumentDetailsUiState(
                sourceUri = "",
                name = "DNI",
                categories = listOf(
                    CategoryChipUi(1, UiText.StringResource(R.string.category_identity)),
                    CategoryChipUi(5, UiText.StringResource(R.string.category_other)),
                ),
                selectedCategoryId = 1,
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun DocumentDetailsScreenErrorPreview() {
    AppTheme {
        DocumentDetailsScreen(
            state = DocumentDetailsUiState(
                sourceUri = "",
                name = "",
                nameError = UiText.StringResource(R.string.document_name_required),
                selectedCategoryId = 5,
            ),
            onAction = {},
        )
    }
}

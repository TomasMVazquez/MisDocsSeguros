package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.OnDocumentDetailsNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun DocumentDetailsScreen(
    sourceUri: String,
    suggestedName: String?,
    suggestedCategoryId: Long?,
    onNavigation: (OnDocumentDetailsNavigation) -> Unit,
    screenState: DocumentDetailsState = rememberDocumentDetailsState(),
    viewModel: DocumentDetailsViewModel = koinViewModel { parametersOf(sourceUri) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.onAction(DocumentDetailsUiAction.OnNameSuggested(suggestedName ?: screenState.defaultName()))
        suggestedCategoryId?.let { viewModel.onAction(DocumentDetailsUiAction.OnCategorySuggested(it)) }
    }

    // Leaving mid-save would cancel the copy; system back is held like the Close button until it ends.
    // Otherwise it goes through the Close action, which also discards a camera photo.
    BackHandler { if (!state.isSaving) viewModel.onAction(DocumentDetailsUiAction.OnCloseClick) }

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            DocumentDetailsUiEffect.NavigateBack -> onNavigation(OnDocumentDetailsNavigation.OnBack)
            is DocumentDetailsUiEffect.ShowError -> screenState.showError(
                message = effect.message,
                onRetry = { viewModel.onAction(DocumentDetailsUiAction.OnSaveClick) },
            )
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        DocumentDetailsContent(state = state, onAction = viewModel::onAction, snackbarHostState = screenState.snackbarHostState)
    }
}

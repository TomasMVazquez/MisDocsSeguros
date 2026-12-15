package com.applications.toms.misdocsseguros.feature.library.presentation.screens.edit

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.DocumentDetailsContent
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.edit.interactions.OnEditDocumentNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun EditDocumentScreen(
    documentId: String,
    onNavigation: (OnEditDocumentNavigation) -> Unit,
    screenState: EditDocumentState = rememberEditDocumentState(),
    viewModel: EditDocumentViewModel = koinViewModel { parametersOf(documentId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Leaving mid-save would drop the result; system back is held like the Close button until it ends.
    BackHandler(enabled = state.isSaving) {}

    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            DocumentDetailsUiEffect.NavigateBack -> onNavigation(OnEditDocumentNavigation.OnBack)
            is DocumentDetailsUiEffect.ShowError -> screenState.showError(
                message = effect.message,
                onRetry = { viewModel.onAction(DocumentDetailsUiAction.OnSaveClick) },
            )
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        DocumentDetailsContent(
            state = state,
            onAction = viewModel::onAction,
            snackbarHostState = screenState.snackbarHostState,
        )
    }
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.OnPdfSelectionNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.PdfSelectionUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.PdfSelectionUiEffect
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun PdfSelectionScreen(
    onNavigation: (OnPdfSelectionNavigation) -> Unit,
    screenState: PdfSelectionState = rememberPdfSelectionState(),
    viewModel: PdfSelectionViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler { viewModel.onAction(PdfSelectionUiAction.OnCancelClick) }
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is PdfSelectionUiEffect.NavigateToDetails -> onNavigation(OnPdfSelectionNavigation.OnOpenDetails(effect.pdfUri, screenState.pdfName()))
            PdfSelectionUiEffect.NavigateBack -> onNavigation(OnPdfSelectionNavigation.OnBack)
            is PdfSelectionUiEffect.ShowError -> screenState.showError(effect.message)
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        PdfSelectionContent(state = state, onAction = viewModel::onAction, snackbarHostState = screenState.snackbarHostState)
    }
}

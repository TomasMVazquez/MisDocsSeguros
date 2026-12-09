package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.OnDocumentViewerNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun DocumentViewerScreen(
    documentId: String,
    onNavigation: (OnDocumentViewerNavigation) -> Unit,
    viewModel: DocumentViewerViewModel = koinViewModel { parametersOf(documentId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            DocumentViewerUiEffect.NavigateBack -> onNavigation(OnDocumentViewerNavigation.OnBack)
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        DocumentViewerContent(state = state, onAction = viewModel::onAction)
    }
}

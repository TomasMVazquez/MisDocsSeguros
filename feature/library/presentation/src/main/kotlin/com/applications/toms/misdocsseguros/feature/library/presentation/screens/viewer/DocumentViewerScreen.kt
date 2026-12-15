package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import com.applications.toms.misdocsseguros.feature.library.presentation.share.SharePreparingOverlay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.core.ui.device.LocalExternalActivityLaunches
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.OnDocumentViewerNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.ViewerContent
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun DocumentViewerScreen(
    documentId: String,
    onNavigation: (OnDocumentViewerNavigation) -> Unit,
    screenState: DocumentViewerState = rememberDocumentViewerState(),
    viewModel: DocumentViewerViewModel = koinViewModel { parametersOf(documentId) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val externalLaunches = LocalExternalActivityLaunches.current
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            DocumentViewerUiEffect.NavigateBack -> onNavigation(OnDocumentViewerNavigation.OnBack)
            is DocumentViewerUiEffect.LaunchShare -> {
                externalLaunches.beforeLaunch()
                screenState.share(effect.files)
                viewModel.onAction(DocumentViewerUiAction.OnShareLaunched)
            }
            is DocumentViewerUiEffect.NavigateToWatermark -> onNavigation(OnDocumentViewerNavigation.OnOpenWatermark(effect.documentId))
            is DocumentViewerUiEffect.ShowError -> screenState.showMessage(effect.message)
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onAction(DocumentViewerUiAction.OnScreenResumed) }

    val pdfPath = (state.content as? ViewerContent.Pdf)?.path
    if (pdfPath != null) {
        LaunchedEffect(pdfPath) {
            screenState.keepPdfOpen(
                path = pdfPath,
                onOpened = { pageCount -> viewModel.onAction(DocumentViewerUiAction.OnPdfOpened(pageCount)) },
                onFailed = { viewModel.onAction(DocumentViewerUiAction.OnContentLoadFailed) },
            )
        }
        LaunchedEffect(screenState) {
            snapshotFlow { screenState.currentPage }.collect { page ->
                viewModel.onAction(DocumentViewerUiAction.OnCurrentPageChanged(page))
            }
        }
    }

    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        Box(Modifier.fillMaxSize()) {
            DocumentViewerContent(
                state = state,
                onAction = viewModel::onAction,
                pdfRenderer = screenState.pdfRenderer,
                pagesListState = screenState.pagesListState,
            )
            SnackbarHost(hostState = screenState.snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
            if (state.isPreparingShare) SharePreparingOverlay()
        }
    }
}

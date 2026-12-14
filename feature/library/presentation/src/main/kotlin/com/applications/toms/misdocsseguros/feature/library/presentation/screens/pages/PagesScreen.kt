package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.core.ui.device.LocalExternalActivityLaunches
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.OnPagesNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.PagesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.PagesUiEffect
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun PagesScreen(
    pageUris: List<String>,
    onNavigation: (OnPagesNavigation) -> Unit,
    screenState: PagesState = rememberPagesState(),
    viewModel: PagesViewModel = koinViewModel { parametersOf(pageUris) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val externalLaunches = LocalExternalActivityLaunches.current
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        viewModel.onAction(PagesUiAction.OnPhotoTaken(success))
    }
    BackHandler { viewModel.onAction(PagesUiAction.OnBackClick) }
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is PagesUiEffect.LaunchCamera ->
                if (screenState.hasCameraPermission()) {
                    externalLaunches.beforeLaunch()
                    try {
                        camera.launch(Uri.parse(effect.outputUri))
                    } catch (e: ActivityNotFoundException) {
                        viewModel.onAction(PagesUiAction.OnCameraLaunchFailed)
                    }
                } else {
                    viewModel.onAction(PagesUiAction.OnCameraPermissionRevoked)
                }
            is PagesUiEffect.NavigateToScan -> onNavigation(OnPagesNavigation.OnOpenScan(effect.photoUri, effect.pageUris))
            is PagesUiEffect.NavigateToDetails -> onNavigation(OnPagesNavigation.OnOpenDetails(effect.pdfUri))
            PagesUiEffect.NavigateBack -> onNavigation(OnPagesNavigation.OnBack)
            is PagesUiEffect.ShowError -> screenState.showError(effect.message)
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        PagesContent(state = state, onAction = viewModel::onAction, snackbarHostState = screenState.snackbarHostState)
    }
}

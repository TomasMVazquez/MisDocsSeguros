package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.OnScanNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiEffect
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun ScanScreen(
    photoUri: String,
    onNavigation: (OnScanNavigation) -> Unit,
    screenState: ScanState = rememberScanState(),
    viewModel: ScanViewModel = koinViewModel { parametersOf(photoUri) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler { viewModel.onAction(ScanUiAction.OnCancelClick) }
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is ScanUiEffect.NavigateToDetails -> onNavigation(OnScanNavigation.OnOpenDetails(effect.pdfUri))
            ScanUiEffect.NavigateBack -> onNavigation(OnScanNavigation.OnBack)
            is ScanUiEffect.ShowError -> screenState.showError(effect.message)
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        ScanContent(state = state, onAction = viewModel::onAction, screenState = screenState)
    }
}

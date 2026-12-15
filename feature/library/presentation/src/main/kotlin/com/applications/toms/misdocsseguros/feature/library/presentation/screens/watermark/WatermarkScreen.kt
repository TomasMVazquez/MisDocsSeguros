package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark

import com.applications.toms.misdocsseguros.feature.library.presentation.share.SharePreparingOverlay
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.core.ui.device.LocalExternalActivityLaunches
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.OnWatermarkNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiEffect
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun WatermarkScreen(
    documentIds: List<String>,
    onNavigation: (OnWatermarkNavigation) -> Unit,
    screenState: WatermarkState = rememberWatermarkState(),
    viewModel: WatermarkViewModel = koinViewModel { parametersOf(documentIds) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val externalLaunches = LocalExternalActivityLaunches.current
    LaunchedEffect(screenState.todayLabel) { viewModel.onAction(WatermarkUiAction.OnDateLabelReady(screenState.todayLabel)) }
    BackHandler { viewModel.onAction(WatermarkUiAction.OnBackClick) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onAction(WatermarkUiAction.OnScreenResumed) }
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            WatermarkUiEffect.NavigateBack -> onNavigation(OnWatermarkNavigation.OnBack)
            is WatermarkUiEffect.LaunchShare -> {
                externalLaunches.beforeLaunch()
                screenState.share(effect.files)
                viewModel.onAction(WatermarkUiAction.OnShareLaunched)
            }
            is WatermarkUiEffect.ShowError -> screenState.showMessage(effect.message)
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        Box(Modifier.fillMaxSize()) {
            WatermarkContent(state = state, onAction = viewModel::onAction, snackbarHostState = screenState.snackbarHostState)
            if (state.isPreparing) SharePreparingOverlay()
        }
    }
}

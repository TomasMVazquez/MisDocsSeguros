package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.feature.library.presentation.image.LocalDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.OnCropNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Composable
fun CropScreen(
    photoUri: String,
    onNavigation: (OnCropNavigation) -> Unit,
    screenState: CropState = rememberCropState(),
    viewModel: CropViewModel = koinViewModel { parametersOf(photoUri) },
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler { viewModel.onAction(CropUiAction.OnCancelClick) }
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            is CropUiEffect.NavigateToDetails -> onNavigation(OnCropNavigation.OnOpenDetails(effect.photoUri))
            CropUiEffect.NavigateBack -> onNavigation(OnCropNavigation.OnBack)
            is CropUiEffect.ShowError -> screenState.showError(effect.message)
        }
    }
    CompositionLocalProvider(LocalDocumentImageLoader provides koinInject()) {
        CropContent(state = state, onAction = viewModel::onAction, screenState = screenState)
    }
}

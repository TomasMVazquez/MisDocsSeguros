package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.OnCategoriesNavigation
import org.koin.androidx.compose.koinViewModel

@Composable
fun CategoriesScreen(
    onNavigation: (OnCategoriesNavigation) -> Unit,
    screenState: CategoriesState = rememberCategoriesState(),
    viewModel: CategoriesViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(screenState) {
        viewModel.onAction(CategoriesUiAction.OnPredefinedNamesResolved(screenState.predefinedNames()))
    }
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            CategoriesUiEffect.NavigateBack -> onNavigation(OnCategoriesNavigation.OnBack)
            is CategoriesUiEffect.ShowError -> screenState.showMessage(effect.message)
        }
    }
    CategoriesContent(
        state = state,
        onAction = viewModel::onAction,
        snackbarHostState = screenState.snackbarHostState,
        dragState = screenState.dragState,
    )
}

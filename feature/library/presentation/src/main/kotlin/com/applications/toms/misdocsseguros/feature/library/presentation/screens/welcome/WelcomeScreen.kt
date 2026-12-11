package com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.OnWelcomeNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.WelcomeUiEffect
import org.koin.androidx.compose.koinViewModel

@Composable
fun WelcomeScreen(
    onNavigation: (OnWelcomeNavigation) -> Unit,
    screenState: WelcomeState = rememberWelcomeState(),
    viewModel: WelcomeViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            WelcomeUiEffect.NavigateToLibrary -> onNavigation(OnWelcomeNavigation.OnFinished)
        }
    }
    WelcomeContent(
        state = state,
        hasScreenLock = screenState.hasScreenLock,
        onAction = viewModel::onAction,
    )
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.applications.toms.misdocsseguros.core.ui.ObserveAsEvents
import com.applications.toms.misdocsseguros.core.ui.device.LocalExternalActivityLaunches
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions.OnSettingsNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions.SettingsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions.SettingsUiEffect
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsScreen(
    onNavigation: (OnSettingsNavigation) -> Unit,
    screenState: SettingsState = rememberSettingsState(),
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val externalLaunches = LocalExternalActivityLaunches.current
    ObserveAsEvents(viewModel.effects) { effect ->
        when (effect) {
            SettingsUiEffect.NavigateBack -> onNavigation(OnSettingsNavigation.OnBack)
            SettingsUiEffect.OpenPrivacyPolicy -> {
                externalLaunches.beforeLaunch()
                screenState.openPrivacyPolicy()
            }
            SettingsUiEffect.OpenTermsOfUse -> {
                externalLaunches.beforeLaunch()
                screenState.openTermsOfUse()
            }
            SettingsUiEffect.RequestDeviceConfirmation -> screenState.confirmDeviceUnlock { confirmed ->
                if (confirmed) viewModel.onAction(SettingsUiAction.OnDisableConfirmed)
            }
        }
    }
    SettingsContent(
        state = state,
        hasScreenLock = screenState.hasScreenLock,
        snackbarHostState = screenState.snackbarHostState,
        onAction = viewModel::onAction,
    )
}

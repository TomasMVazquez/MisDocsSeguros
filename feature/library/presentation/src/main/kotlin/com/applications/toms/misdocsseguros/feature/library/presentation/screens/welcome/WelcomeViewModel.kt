package com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.lock.MarkWelcomeSeenUseCase
import com.applications.toms.misdocsseguros.core.domain.lock.SetAppLockEnabledUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.WelcomeStep
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.WelcomeUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.WelcomeUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.WelcomeUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WelcomeViewModel(
    private val setAppLockEnabled: SetAppLockEnabledUseCase,
    private val markWelcomeSeen: MarkWelcomeSeenUseCase,
) : ViewModel() {

    private var finishing = false
    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    private val _effects = Channel<WelcomeUiEffect>(Channel.BUFFERED)
    val effects: Flow<WelcomeUiEffect> = _effects.receiveAsFlow()

    fun onAction(action: WelcomeUiAction) {
        when (action) {
            WelcomeUiAction.OnActivateClick -> _uiState.update { it.copy(step = WelcomeStep.Notice) }
            WelcomeUiAction.OnBackClick -> _uiState.update { it.copy(step = WelcomeStep.Intro) }
            WelcomeUiAction.OnNotNowClick -> finish(lockEnabled = false)
            is WelcomeUiAction.OnConfirmActivateClick ->
                if (action.hasScreenLock) finish(lockEnabled = true)
        }
    }

    private fun finish(lockEnabled: Boolean) {
        if (finishing) return
        finishing = true
        viewModelScope.launch {
            if (lockEnabled) setAppLockEnabled(true)
            markWelcomeSeen()
            _effects.send(WelcomeUiEffect.NavigateToLibrary)
        }
    }
}

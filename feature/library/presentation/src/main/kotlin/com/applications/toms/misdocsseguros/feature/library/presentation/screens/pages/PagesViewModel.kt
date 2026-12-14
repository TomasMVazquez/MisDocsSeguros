package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ConfirmCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardScanUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.FinishScanUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.PagesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.PagesUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.PagesUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.ScanPageUi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class PagesViewModel(
    pageUris: List<String>,
    private val savedStateHandle: SavedStateHandle,
    private val prepareCameraCapture: PrepareCameraCaptureUseCase,
    private val confirmCameraCapture: ConfirmCameraCaptureUseCase,
    private val discardCameraCapture: DiscardCameraCaptureUseCase,
    private val finishScan: FinishScanUseCase,
    private val discardScan: DiscardScanUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PagesUiState(pageUris.mapIndexed { index, uri -> ScanPageUi(uri, uri, index + 1) }))
    val uiState: StateFlow<PagesUiState> = _uiState

    private val _effects = Channel<PagesUiEffect>(Channel.BUFFERED)
    val effects: Flow<PagesUiEffect> = _effects.receiveAsFlow()

    fun onAction(action: PagesUiAction) {
        TODO("TDD RED")
    }
}

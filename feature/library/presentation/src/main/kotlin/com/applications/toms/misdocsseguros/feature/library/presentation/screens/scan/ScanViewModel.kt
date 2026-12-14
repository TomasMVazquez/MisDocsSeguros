package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.Corner
import com.applications.toms.misdocsseguros.feature.library.domain.model.Quad
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadMath
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanPage
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanSession
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ScanDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class ScanViewModel(
    private val photoUri: String,
    private val savedStateHandle: SavedStateHandle,
    private val scanDocument: ScanDocumentUseCase,
    private val discardCameraCapture: DiscardCameraCaptureUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(stateFor(quad))
    val uiState: StateFlow<ScanUiState> = _uiState

    private val _effects = Channel<ScanUiEffect>(Channel.BUFFERED)
    val effects: Flow<ScanUiEffect> = _effects.receiveAsFlow()

    private var quad: Quad
        get() = savedStateHandle.get<FloatArray>(KEY_QUAD)?.toQuad() ?: QuadMath.default()
        set(value) {
            savedStateHandle[KEY_QUAD] = value.toFloats()
            _uiState.update { stateFor(value).copy(isProcessing = it.isProcessing) }
        }

    fun onAction(action: ScanUiAction) {
        if (_uiState.value.isProcessing) return
        when (action) {
            is ScanUiAction.OnCornerDrag -> quad = QuadMath.drag(quad, action.corner, action.dx, action.dy)
            is ScanUiAction.OnNudge -> quad = QuadMath.nudge(quad, action.corner, action.direction)
            ScanUiAction.OnScanClick -> scan(quad)
            ScanUiAction.OnSkipClick -> scan(Quad.FULL)
            ScanUiAction.OnCancelClick, ScanUiAction.OnPhotoLoadFailed -> {
                // Leaving locks the screen, so a double tap can't navigate back twice.
                _uiState.update { it.copy(isProcessing = true) }
                discardCameraCapture(photoUri)
                send(ScanUiEffect.NavigateBack)
            }
        }
    }

    private fun scan(area: Quad) {
        _uiState.update { it.copy(isProcessing = true) }
        viewModelScope.launch {
            when (val result = scanDocument(ScanSession().append(ScanPage(photoUri, area)))) {
                is Result.Success -> _effects.send(ScanUiEffect.NavigateToDetails(result.data))
                is Result.Failure -> {
                    _uiState.update { it.copy(isProcessing = false) }
                    _effects.send(ScanUiEffect.ShowError(UiText.StringResource(CoreUiR.string.scan_error)))
                }
            }
        }
    }

    private fun send(effect: ScanUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private fun stateFor(quad: Quad): ScanUiState {
        val (widthPercent, heightPercent) = QuadMath.coveragePercent(quad)
        return ScanUiState(photoUri, quad, widthPercent, heightPercent)
    }

    private fun Quad.toFloats() = floatArrayOf(topLeft.x, topLeft.y, topRight.x, topRight.y, bottomRight.x, bottomRight.y, bottomLeft.x, bottomLeft.y)

    private fun FloatArray.toQuad() = Quad(Corner(this[0], this[1]), Corner(this[2], this[3]), Corner(this[4], this[5]), Corner(this[6], this[7]))

    private companion object {
        const val KEY_QUAD = "quad"
    }
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropMath
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CropPhotoUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.mappers.toFrameUi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class CropViewModel(
    private val photoUri: String,
    private val savedStateHandle: SavedStateHandle,
    private val cropPhoto: CropPhotoUseCase,
    private val discardCameraCapture: DiscardCameraCaptureUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CropUiState(photoUri, frame.toFrameUi()))
    val uiState: StateFlow<CropUiState> = _uiState

    private val _effects = Channel<CropUiEffect>(Channel.BUFFERED)
    val effects: Flow<CropUiEffect> = _effects.receiveAsFlow()

    private var frame: CropRect
        get() = savedStateHandle.get<FloatArray>(KEY_FRAME)?.let { CropRect(it[0], it[1], it[2], it[3]) } ?: CropRect.FULL
        set(value) {
            savedStateHandle[KEY_FRAME] = floatArrayOf(value.left, value.top, value.right, value.bottom)
            _uiState.update { it.copy(frame = value.toFrameUi()) }
        }

    fun onAction(action: CropUiAction) {
        if (_uiState.value.isSaving) return
        when (action) {
            is CropUiAction.OnHandleDrag -> frame = CropMath.drag(frame, action.handle, action.dx, action.dy)
            is CropUiAction.OnNudge -> frame = CropMath.nudge(frame, action.edge, action.delta)
            CropUiAction.OnCropClick -> crop()
            CropUiAction.OnSkipClick -> send(CropUiEffect.NavigateToDetails(photoUri))
            CropUiAction.OnPhotoLoadFailed -> Unit
            CropUiAction.OnCancelClick -> {
                discardCameraCapture(photoUri)
                send(CropUiEffect.NavigateBack)
            }
        }
    }

    private fun crop() {
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            when (val result = cropPhoto(photoUri, frame)) {
                is Result.Success -> _effects.send(CropUiEffect.NavigateToDetails(result.data))
                is Result.Failure -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _effects.send(CropUiEffect.ShowError(UiText.StringResource(CoreUiR.string.crop_error)))
                }
            }
        }
    }

    private fun send(effect: CropUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        const val KEY_FRAME = "frame"
    }
}

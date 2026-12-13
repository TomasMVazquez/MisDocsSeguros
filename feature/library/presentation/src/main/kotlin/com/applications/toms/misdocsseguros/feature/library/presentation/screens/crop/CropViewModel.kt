package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CropPhotoUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class CropViewModel(
    private val photoUri: String,
    private val savedStateHandle: SavedStateHandle,
    private val cropPhoto: CropPhotoUseCase,
    private val discardCameraCapture: DiscardCameraCaptureUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CropUiState(photoUri, CropFrameUi(0f, 0f, 1f, 1f, 100, 100)))
    val uiState: StateFlow<CropUiState> = _uiState

    private val _effects = Channel<CropUiEffect>(Channel.BUFFERED)
    val effects: Flow<CropUiEffect> = _effects.receiveAsFlow()

    fun onAction(action: CropUiAction): Unit = TODO("TDD RED")
}

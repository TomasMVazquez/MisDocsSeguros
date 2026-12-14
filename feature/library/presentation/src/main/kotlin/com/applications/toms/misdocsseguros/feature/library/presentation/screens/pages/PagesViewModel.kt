package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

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

    init {
        viewModelScope.launch { dropLostPages() }
    }

    private var pendingCapture: String?
        get() = savedStateHandle.get<String>(KEY_PENDING_CAPTURE)
        set(value) {
            savedStateHandle[KEY_PENDING_CAPTURE] = value
        }

    private val pageUris: List<String> get() = _uiState.value.pages.map { it.imageUri }

    fun onAction(action: PagesUiAction) {
        if (_uiState.value.isWorking) return
        when (action) {
            PagesUiAction.OnAddPageClick -> addPage()
            is PagesUiAction.OnPhotoTaken -> onPhotoTaken(action.success)
            PagesUiAction.OnCameraLaunchFailed -> {
                discardPendingCapture()
                send(PagesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_camera_unavailable)))
            }
            PagesUiAction.OnCameraPermissionRevoked -> {
                discardPendingCapture()
                discardAndLeave()
            }
            PagesUiAction.OnFinishClick -> finish()
            PagesUiAction.OnBackClick -> _uiState.update { it.copy(isDiscardDialogVisible = true) }
            PagesUiAction.OnDiscardDismiss -> _uiState.update { it.copy(isDiscardDialogVisible = false) }
            PagesUiAction.OnDiscardConfirm -> discardAndLeave()
        }
    }

    private fun addPage() {
        if (pendingCapture != null) return
        viewModelScope.launch {
            when (val target = prepareCameraCapture()) {
                is Result.Success -> {
                    pendingCapture = target.data
                    _effects.send(PagesUiEffect.LaunchCamera(target.data))
                }
                is Result.Failure -> _effects.send(PagesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_camera_unavailable)))
            }
        }
    }

    private fun onPhotoTaken(success: Boolean) {
        val uri = pendingCapture ?: return
        viewModelScope.launch {
            when {
                !success -> discardPendingCapture()
                // Confirming already removed the empty file.
                !confirmCameraCapture(uri) -> pendingCapture = null
                else -> {
                    pendingCapture = null
                    _effects.send(PagesUiEffect.NavigateToScan(uri, pageUris))
                }
            }
        }
    }

    private fun finish() {
        // Left on after success until the screen is replaced, so a late tap can't make a second PDF.
        _uiState.update { it.copy(isWorking = true) }
        viewModelScope.launch {
            when (val result = finishScan(pageUris)) {
                is Result.Success -> _effects.send(PagesUiEffect.NavigateToDetails(result.data))
                is Result.Failure -> {
                    _uiState.update { it.copy(isWorking = false) }
                    _effects.send(PagesUiEffect.ShowError(UiText.StringResource(CoreUiR.string.pdf_selection_error)))
                }
            }
        }
    }

    private fun discardAndLeave() {
        // Leaving locks the screen, so a double tap can't navigate back twice.
        _uiState.update { it.copy(isWorking = true, isDiscardDialogVisible = false) }
        discardScan(pageUris)
        send(PagesUiEffect.NavigateBack)
    }

    private fun discardPendingCapture() {
        pendingCapture?.let { discardCameraCapture(it) }
        pendingCapture = null
    }

    /** The system may have cleared the cache while the app was dead. */
    private suspend fun dropLostPages() {
        val kept = pageUris.filter { confirmCameraCapture(it) }
        if (kept.size == pageUris.size) return
        _uiState.update { state ->
            state.copy(pages = kept.mapIndexed { index, uri -> ScanPageUi(uri, uri, index + 1) })
        }
        if (kept.isEmpty()) _effects.send(PagesUiEffect.NavigateBack)
    }

    private fun send(effect: PagesUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        const val KEY_PENDING_CAPTURE = "pendingCapture"
    }
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.OpenDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareShareUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ReleaseDocumentFileUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SweepShareFilesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.DocumentViewerUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.ViewerContent
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class DocumentViewerViewModel(
    private val documentId: String,
    private val openDocument: OpenDocumentUseCase,
    private val releaseDocument: ReleaseDocumentFileUseCase,
    private val prepareShare: PrepareShareUseCase,
    private val sweepShareFiles: SweepShareFilesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentViewerUiState())
    val uiState: StateFlow<DocumentViewerUiState> = _uiState.asStateFlow()

    private val _effects = Channel<DocumentViewerUiEffect>(Channel.BUFFERED)
    val effects: Flow<DocumentViewerUiEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            _uiState.update { state ->
                when (val result = openDocument(DocumentId(documentId))) {
                    is Result.Success -> state.copy(
                        name = result.data.document.name,
                        content = when (result.data.document.type) {
                            DocumentType.IMAGE -> ViewerContent.Image(result.data.localPath)
                            DocumentType.PDF -> ViewerContent.Pdf(result.data.localPath)
                        },
                    )
                    is Result.Failure -> state.copy(content = ViewerContent.Error)
                }
            }
        }
    }

    override fun onCleared() {
        // A decrypted PDF exists only while the viewer is open.
        (_uiState.value.content as? ViewerContent.Pdf)?.let { releaseDocument(it.path) }
        super.onCleared()
    }

    private var shareLaunched = false

    fun onAction(action: DocumentViewerUiAction) {
        when (action) {
            DocumentViewerUiAction.OnContentTap -> _uiState.update { it.copy(areBarsVisible = !it.areBarsVisible) }
            // The error screen always shows its bar, so a hidden bar must not carry over.
            DocumentViewerUiAction.OnContentLoadFailed ->
                _uiState.update { it.copy(content = ViewerContent.Error, areBarsVisible = true) }
            is DocumentViewerUiAction.OnPdfOpened -> _uiState.update { state ->
                when {
                    state.content !is ViewerContent.Pdf -> state
                    action.pageCount <= 0 -> state.copy(content = ViewerContent.Error, areBarsVisible = true)
                    else -> state.copy(content = state.content.copy(pageCount = action.pageCount))
                }
            }
            is DocumentViewerUiAction.OnCurrentPageChanged -> _uiState.update { state ->
                if (state.content is ViewerContent.Pdf) state.copy(content = state.content.copy(currentPage = action.index)) else state
            }
            is DocumentViewerUiAction.OnPageZoomChanged -> _uiState.update { it.copy(areBarsVisible = !action.isZoomed) }
            DocumentViewerUiAction.OnShareClick -> askHowToShare()
            DocumentViewerUiAction.OnShareAsIsClick -> {
                _uiState.update { it.copy(isShareOptionsVisible = false) }
                share()
            }
            DocumentViewerUiAction.OnShareWithWatermarkClick -> {
                _uiState.update { it.copy(isShareOptionsVisible = false) }
                viewModelScope.launch { _effects.send(DocumentViewerUiEffect.NavigateToWatermark(documentId)) }
            }
            DocumentViewerUiAction.OnShareOptionsDismiss -> _uiState.update { it.copy(isShareOptionsVisible = false) }
            DocumentViewerUiAction.OnScreenResumed -> sweepAfterShare()
            DocumentViewerUiAction.OnShareLaunched -> shareLaunched = true
            DocumentViewerUiAction.OnBackClick ->
                if (!_uiState.value.isPreparingShare) viewModelScope.launch { _effects.send(DocumentViewerUiEffect.NavigateBack) }
        }
    }

    private fun askHowToShare() {
        if (_uiState.value.canShare()) _uiState.update { it.copy(isShareOptionsVisible = true) }
    }

    private fun DocumentViewerUiState.canShare() =
        (content is ViewerContent.Image || content is ViewerContent.Pdf) && !isPreparingShare

    private fun share() {
        if (!_uiState.value.canShare()) return
        _uiState.update { it.copy(isPreparingShare = true) }
        viewModelScope.launch {
            val result = prepareShare(setOf(DocumentId(documentId)))
            _uiState.update { it.copy(isPreparingShare = false) }
            when (result) {
                is Result.Success -> _effects.send(DocumentViewerUiEffect.LaunchShare(result.data))
                is Result.Failure ->
                    _effects.send(DocumentViewerUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_share_error)))
            }
        }
    }

    private fun sweepAfterShare() {
        if (!shareLaunched) return
        shareLaunched = false
        viewModelScope.launch { sweepShareFiles() }
    }
}

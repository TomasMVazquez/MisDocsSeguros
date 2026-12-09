package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.OpenDocumentUseCase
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

class DocumentViewerViewModel(
    documentId: String,
    private val openDocument: OpenDocumentUseCase,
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
                        content = ViewerContent.Image(result.data.localPath),
                    )
                    is Result.Failure -> state.copy(content = ViewerContent.Error)
                }
            }
        }
    }

    fun onAction(action: DocumentViewerUiAction) {
        when (action) {
            DocumentViewerUiAction.OnContentTap -> _uiState.update { it.copy(areBarsVisible = !it.areBarsVisible) }
            // The error screen always shows its bar, so a hidden bar must not carry over.
            DocumentViewerUiAction.OnContentLoadFailed ->
                _uiState.update { it.copy(content = ViewerContent.Error, areBarsVisible = true) }
            is DocumentViewerUiAction.OnPdfOpened -> TODO("TDD RED")
            is DocumentViewerUiAction.OnCurrentPageChanged -> TODO("TDD RED")
            is DocumentViewerUiAction.OnPageZoomChanged -> TODO("TDD RED")
            DocumentViewerUiAction.OnBackClick -> viewModelScope.launch { _effects.send(DocumentViewerUiEffect.NavigateBack) }
        }
    }
}

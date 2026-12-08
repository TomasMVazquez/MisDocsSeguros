package com.applications.toms.misdocsseguros.feature.library.presentation.viewer

import androidx.lifecycle.ViewModel
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.OpenDocumentUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow

class DocumentViewerViewModel(
    private val documentId: String,
    private val openDocument: OpenDocumentUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentViewerUiState())
    val uiState: StateFlow<DocumentViewerUiState> = _uiState.asStateFlow()

    private val _effects = Channel<DocumentViewerUiEffect>(Channel.BUFFERED)
    val effects: Flow<DocumentViewerUiEffect> = _effects.receiveAsFlow()

    fun onAction(action: DocumentViewerUiAction) {
        TODO("TDD RED")
    }
}

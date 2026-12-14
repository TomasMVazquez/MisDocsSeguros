package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.SelectionOrder
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ComposePdfFromDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.PdfSelectionUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.PdfSelectionUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.PdfSelectionUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.mappers.toSelectableImages
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class PdfSelectionViewModel(
    private val savedStateHandle: SavedStateHandle,
    observeDocuments: ObserveDocumentsUseCase,
    private val composePdf: ComposePdfFromDocumentsUseCase,
    resolveDocumentPath: ResolveDocumentPathUseCase,
) : ViewModel() {

    private val chosenIds = savedStateHandle.getStateFlow<List<String>>(KEY_CHOSEN, emptyList())
    private val isCreating = MutableStateFlow(false)

    private val _effects = Channel<PdfSelectionUiEffect>(Channel.BUFFERED)
    val effects: Flow<PdfSelectionUiEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<PdfSelectionUiState> = combine(observeDocuments(), chosenIds, isCreating) { documents, chosen, creating ->
        // A chosen image deleted elsewhere must not stay in the order.
        val imageIds = documents.filter { it.type == DocumentType.IMAGE }.map { it.id.value }.toSet()
        val order = chosen.filter { it in imageIds }
        PdfSelectionUiState(
            isLoading = false,
            images = documents.toSelectableImages(order, resolveDocumentPath::invoke),
            selectedCount = order.size,
            isCreating = creating,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PdfSelectionUiState(),
    )

    fun onAction(action: PdfSelectionUiAction) {
        if (isCreating.value) return
        when (action) {
            is PdfSelectionUiAction.OnImageClick -> savedStateHandle[KEY_CHOSEN] = ArrayList(SelectionOrder.toggle(chosenIds.value, action.id))
            PdfSelectionUiAction.OnCreateClick -> create()
            PdfSelectionUiAction.OnCancelClick -> send(PdfSelectionUiEffect.NavigateBack)
        }
    }

    private fun create() {
        val order = uiState.value.images.filter { it.position != null }.sortedBy { it.position }
        if (order.isEmpty()) return
        isCreating.value = true
        viewModelScope.launch {
            when (val result = composePdf(order.map { DocumentId(it.id) })) {
                // Left on until the screen is replaced, so a late tap can't make a second PDF.
                is Result.Success -> _effects.send(PdfSelectionUiEffect.NavigateToDetails(result.data))
                is Result.Failure -> {
                    isCreating.value = false
                    _effects.send(PdfSelectionUiEffect.ShowError(UiText.StringResource(CoreUiR.string.pdf_selection_error)))
                }
            }
        }
    }

    private fun send(effect: PdfSelectionUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        const val KEY_CHOSEN = "chosen"
    }
}

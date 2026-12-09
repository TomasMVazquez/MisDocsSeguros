package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.InspectImportSourceUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.model.label
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.mappers.toCardUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.mappers.toFilters
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.mappers.toUiText
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val savedStateHandle: SavedStateHandle,
    observeDocuments: ObserveDocumentsUseCase,
    observeCategories: ObserveCategoriesUseCase,
    private val inspectImportSource: InspectImportSourceUseCase,
    private val resolveDocumentPath: ResolveDocumentPathUseCase,
) : ViewModel() {

    private val localState = MutableStateFlow(LibraryUiState())
    private val selectedCategoryId = savedStateHandle.getStateFlow<Long?>(KEY_CATEGORY_ID, null)

    private val _effects = Channel<LibraryUiEffect>(Channel.BUFFERED)
    val effects: Flow<LibraryUiEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<LibraryUiState> = combine(
        observeDocuments(),
        observeCategories(),
        selectedCategoryId,
        localState,
    ) { documents, categories, selectedId, current ->
        val categoriesById = categories.associateBy { it.id.value }
        // A filter the user can no longer see (library emptied, category gone) falls back to «All»,
        // so it never reappears later or travels to «Datos del documento» unnoticed.
        if (selectedId != null && (documents.isEmpty() || selectedId !in categoriesById)) {
            savedStateHandle[KEY_CATEGORY_ID] = null
        }
        val visible = documents.filter { selectedId == null || it.categoryId.value == selectedId }
        current.copy(
            isLoading = false,
            documents = visible.mapNotNull { document ->
                categoriesById[document.categoryId.value]?.let { category ->
                    document.toCardUi(category, thumbnailPath = resolveDocumentPath(document.filePath))
                }
            },
            filters = if (documents.isEmpty()) emptyList() else categories.toFilters(selectedId),
            emptyCategoryLabel = if (documents.isNotEmpty() && visible.isEmpty()) {
                selectedId?.let(categoriesById::get)?.label()
            } else {
                null
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = LibraryUiState(),
    )

    fun onAction(action: LibraryUiAction) {
        when (action) {
            LibraryUiAction.OnAddClick -> localState.update { it.copy(isAddSheetVisible = true) }
            LibraryUiAction.OnAddSheetDismiss -> localState.update { it.copy(isAddSheetVisible = false) }
            LibraryUiAction.OnImportFromGalleryClick -> {
                localState.update { it.copy(isAddSheetVisible = false) }
                send(LibraryUiEffect.LaunchPhotoPicker)
            }
            is LibraryUiAction.OnPhotoPicked -> action.uri?.let { send(LibraryUiEffect.NavigateToDocumentDetails(it, null, selectedCategoryId.value)) }
            is LibraryUiAction.OnDocumentClick -> send(LibraryUiEffect.NavigateToDocumentViewer(action.id))
            LibraryUiAction.OnImportFromFilesClick -> {
                localState.update { it.copy(isAddSheetVisible = false) }
                send(LibraryUiEffect.LaunchFilePicker)
            }
            is LibraryUiAction.OnFilePicked -> action.uri?.let(::inspectPickedFile)
            is LibraryUiAction.OnCategoryFilterClick -> savedStateHandle[KEY_CATEGORY_ID] = action.categoryId
        }
    }

    private fun inspectPickedFile(uri: String) {
        viewModelScope.launch {
            when (val result = inspectImportSource(ImportSource(uri))) {
                is Result.Success -> _effects.send(LibraryUiEffect.NavigateToDocumentDetails(uri, result.data.suggestedName, selectedCategoryId.value))
                is Result.Failure -> _effects.send(LibraryUiEffect.ShowError(result.error.toUiText()))
            }
        }
    }

    private fun send(effect: LibraryUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val KEY_CATEGORY_ID = "categoryId"
    }
}

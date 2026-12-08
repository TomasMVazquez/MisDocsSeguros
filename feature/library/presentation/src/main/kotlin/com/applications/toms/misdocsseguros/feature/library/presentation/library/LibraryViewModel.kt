package com.applications.toms.misdocsseguros.feature.library.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.feature.library.presentation.model.label
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.InspectImportSourceUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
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
    observeDocuments: ObserveDocumentsUseCase,
    observeCategories: ObserveCategoriesUseCase,
    private val inspectImportSource: InspectImportSourceUseCase,
    private val resolveDocumentPath: ResolveDocumentPathUseCase,
) : ViewModel() {

    private val screenState = MutableStateFlow(LibraryUiState())

    private val _effects = Channel<LibraryUiEffect>(Channel.BUFFERED)
    val effects: Flow<LibraryUiEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<LibraryUiState> = combine(
        observeDocuments(),
        observeCategories(),
        screenState,
    ) { documents, categories, current ->
        val categoriesById = categories.associateBy { it.id }
        current.copy(
            isLoading = false,
            documents = documents.mapNotNull { it.toCardUi(categoriesById, resolveDocumentPath) },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = LibraryUiState(),
    )

    fun onAction(action: LibraryUiAction) {
        when (action) {
            LibraryUiAction.OnAddClick -> screenState.update { it.copy(isAddSheetVisible = true) }
            LibraryUiAction.OnAddSheetDismiss -> screenState.update { it.copy(isAddSheetVisible = false) }
            LibraryUiAction.OnImportFromGalleryClick -> {
                screenState.update { it.copy(isAddSheetVisible = false) }
                send(LibraryUiEffect.LaunchPhotoPicker)
            }
            is LibraryUiAction.OnPhotoPicked -> action.uri?.let { send(LibraryUiEffect.NavigateToDocumentDetails(it, null)) }
            is LibraryUiAction.OnDocumentClick -> send(LibraryUiEffect.NavigateToDocumentViewer(action.id))
            LibraryUiAction.OnImportFromFilesClick -> {
                screenState.update { it.copy(isAddSheetVisible = false) }
                send(LibraryUiEffect.LaunchFilePicker)
            }
            is LibraryUiAction.OnFilePicked -> action.uri?.let(::inspectPickedFile)
        }
    }

    private fun inspectPickedFile(uri: String) {
        viewModelScope.launch {
            when (val result = inspectImportSource(ImportSource(uri))) {
                is Result.Success -> _effects.send(LibraryUiEffect.NavigateToDocumentDetails(uri, result.data.suggestedName))
                is Result.Failure -> _effects.send(LibraryUiEffect.ShowError(result.error.toUiText()))
            }
        }
    }

    private fun send(effect: LibraryUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}

private fun Document.toCardUi(
    categoriesById: Map<CategoryId, Category>,
    resolveDocumentPath: ResolveDocumentPathUseCase,
): DocumentCardUi? =
    categoriesById[categoryId]?.let { category ->
        DocumentCardUi(
            id = id.value,
            name = name,
            categoryLabel = category.label(),
            createdAt = createdAt,
            thumbnailPath = resolveDocumentPath(filePath),
            isViewable = when (type) {
                DocumentType.IMAGE -> true
                DocumentType.PDF -> false
            },
        )
    }

private fun InspectSourceError.toUiText(): UiText = when (this) {
    InspectSourceError.UnreadablePdf -> UiText.StringResource(R.string.import_error_pdf)
    is InspectSourceError.Storage -> UiText.StringResource(R.string.import_error_unreadable_file)
}

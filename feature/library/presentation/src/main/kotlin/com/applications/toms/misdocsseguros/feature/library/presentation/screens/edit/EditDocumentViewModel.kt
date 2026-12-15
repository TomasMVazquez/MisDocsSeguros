package com.applications.toms.misdocsseguros.feature.library.presentation.screens.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.UpdateDocumentError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.UpdateDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.mappers.toChipUi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class EditDocumentViewModel(
    private val documentId: String,
    private val savedStateHandle: SavedStateHandle,
    private val observeDocuments: ObserveDocumentsUseCase,
    observeCategories: ObserveCategoriesUseCase,
    private val resolveDocumentPath: ResolveDocumentPathUseCase,
    private val updateDocument: UpdateDocumentUseCase,
) : ViewModel() {

    private val formState = MutableStateFlow(
        DocumentDetailsUiState(
            sourceUri = "",
            name = savedStateHandle.get<String>(KEY_NAME),
            nameError = savedStateHandle.get<String>(KEY_NAME)?.let(::nameErrorFor),
            selectedCategoryId = savedStateHandle.get<Long>(KEY_CATEGORY_ID),
            isEditing = true,
        ),
    )

    private val _effects = Channel<DocumentDetailsUiEffect>(Channel.BUFFERED)
    val effects: Flow<DocumentDetailsUiEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<DocumentDetailsUiState> = combine(observeCategories(), formState) { categories, form ->
        form.copy(categories = categories.map { it.toChipUi() })
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = formState.value,
    )

    init {
        loadDocument()
    }

    fun onAction(action: DocumentDetailsUiAction) {
        when (action) {
            is DocumentDetailsUiAction.OnNameChange -> updateName(action.name)
            is DocumentDetailsUiAction.OnCategoryClick -> selectCategory(action.categoryId)
            DocumentDetailsUiAction.OnSaveClick -> save()
            DocumentDetailsUiAction.OnCloseClick -> send(DocumentDetailsUiEffect.NavigateBack)
            is DocumentDetailsUiAction.OnNameSuggested, is DocumentDetailsUiAction.OnCategorySuggested -> Unit
        }
    }

    private fun loadDocument() {
        viewModelScope.launch {
            val document = observeDocuments().first().firstOrNull { it.id.value == documentId }
            if (document == null) {
                _effects.send(DocumentDetailsUiEffect.NavigateBack)
                return@launch
            }
            formState.update {
                it.copy(
                    sourceUri = document.previewUri(),
                    name = it.name ?: document.name,
                    selectedCategoryId = it.selectedCategoryId ?: document.categoryId.value,
                )
            }
        }
    }

    private fun Document.previewUri(): String = resolveDocumentPath(filePath)?.let { "file://$it" }.orEmpty()

    private fun selectCategory(categoryId: Long) {
        savedStateHandle[KEY_CATEGORY_ID] = categoryId
        formState.update { it.copy(selectedCategoryId = categoryId) }
    }

    private fun updateName(name: String) {
        savedStateHandle[KEY_NAME] = name
        formState.update { it.copy(name = name, nameError = nameErrorFor(name)) }
    }

    private fun nameErrorFor(name: String): UiText? =
        if (name.isBlank()) UiText.StringResource(CoreUiR.string.document_name_required) else null

    private fun save() {
        val form = formState.value
        val name = form.name
        val categoryId = form.selectedCategoryId
        if (!form.canSave || name == null || categoryId == null) return
        formState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            when (val result = updateDocument(DocumentId(documentId), name, CategoryId(categoryId))) {
                is Result.Success -> _effects.send(DocumentDetailsUiEffect.NavigateBack)
                is Result.Failure -> {
                    formState.update { it.copy(isSaving = false) }
                    when (val error = result.error) {
                        UpdateDocumentError.EmptyName -> formState.update { it.copy(nameError = nameErrorFor("")) }
                        is UpdateDocumentError.Storage -> _effects.send(storageEffect(error.error))
                    }
                }
            }
        }
    }

    // A retry could never succeed once the document is gone, so the screen just closes.
    private fun storageEffect(error: DataError.Local): DocumentDetailsUiEffect =
        if (error == DataError.Local.NOT_FOUND) {
            DocumentDetailsUiEffect.NavigateBack
        } else {
            DocumentDetailsUiEffect.ShowError(UiText.StringResource(CoreUiR.string.edit_document_error))
        }

    private fun send(effect: DocumentDetailsUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        const val KEY_NAME = "name"
        const val KEY_CATEGORY_ID = "categoryId"
    }
}

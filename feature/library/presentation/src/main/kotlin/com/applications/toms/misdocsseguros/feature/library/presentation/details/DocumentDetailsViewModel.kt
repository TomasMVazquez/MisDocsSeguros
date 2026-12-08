package com.applications.toms.misdocsseguros.feature.library.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.model.label
import com.applications.toms.misdocsseguros.feature.library.domain.error.ImportDocumentError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ImportDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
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

class DocumentDetailsViewModel(
    sourceUri: String,
    private val savedStateHandle: SavedStateHandle,
    observeCategories: ObserveCategoriesUseCase,
    private val importDocument: ImportDocumentUseCase,
) : ViewModel() {

    private val formState = MutableStateFlow(
        DocumentDetailsUiState(
            sourceUri = sourceUri,
            name = savedStateHandle.get<String>(KEY_NAME),
            selectedCategoryId = savedStateHandle.get<Long>(KEY_CATEGORY_ID),
        ),
    )

    private val _effects = Channel<DocumentDetailsUiEffect>(Channel.BUFFERED)
    val effects: Flow<DocumentDetailsUiEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<DocumentDetailsUiState> = combine(observeCategories(), formState) { categories, form ->
        form.copy(
            categories = categories.map { CategoryChipUi(id = it.id.value, label = it.label()) },
            selectedCategoryId = form.selectedCategoryId ?: categories.defaultCategoryId(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = formState.value,
    )

    fun onAction(action: DocumentDetailsUiAction) {
        when (action) {
            is DocumentDetailsUiAction.OnNameSuggested -> if (formState.value.name == null) updateName(action.name)
            is DocumentDetailsUiAction.OnNameChange -> updateName(action.name)
            is DocumentDetailsUiAction.OnCategoryClick -> {
                savedStateHandle[KEY_CATEGORY_ID] = action.categoryId
                formState.update { it.copy(selectedCategoryId = action.categoryId) }
            }
            DocumentDetailsUiAction.OnSaveClick -> save()
            DocumentDetailsUiAction.OnCloseClick -> send(DocumentDetailsUiEffect.NavigateBack)
        }
    }

    private fun updateName(name: String) {
        savedStateHandle[KEY_NAME] = name
        formState.update {
            it.copy(name = name, nameError = if (name.isBlank()) UiText.StringResource(R.string.document_name_required) else null)
        }
    }

    private fun save() {
        val state = uiState.value
        val name = state.name
        val categoryId = state.selectedCategoryId
        if (!state.canSave || name == null || categoryId == null) return
        formState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            when (val result = importDocument(ImportSource(state.sourceUri), name, CategoryId(categoryId))) {
                is Result.Success -> _effects.send(DocumentDetailsUiEffect.NavigateBack)
                is Result.Failure -> {
                    formState.update { it.copy(isSaving = false) }
                    when (val error = result.error) {
                        ImportDocumentError.EmptyName -> formState.update {
                            it.copy(nameError = UiText.StringResource(R.string.document_name_required))
                        }
                        is ImportDocumentError.Storage -> _effects.send(DocumentDetailsUiEffect.ShowError(error.error.toImportMessage()))
                    }
                }
            }
        }
    }

    private fun send(effect: DocumentDetailsUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        const val KEY_NAME = "name"
        const val KEY_CATEGORY_ID = "categoryId"
    }
}

private fun List<Category>.defaultCategoryId(): Long? =
    firstOrNull { it is Category.Predefined && it.type == PredefinedCategory.OTHER }?.id?.value

private fun DataError.Local.toImportMessage(): UiText = when (this) {
    DataError.Local.DISK_FULL -> UiText.StringResource(R.string.import_error_no_space)
    DataError.Local.NOT_FOUND,
    DataError.Local.PERMISSION_DENIED,
    DataError.Local.CORRUPTED,
    DataError.Local.UNKNOWN,
    -> UiText.StringResource(R.string.import_error_unreadable)
}

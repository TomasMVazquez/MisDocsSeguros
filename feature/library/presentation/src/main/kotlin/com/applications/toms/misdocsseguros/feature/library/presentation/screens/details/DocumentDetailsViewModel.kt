package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.ImportDocumentError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ImportDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.mappers.defaultCategoryId
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.mappers.toChipUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.mappers.toImportMessage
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
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class DocumentDetailsViewModel(
    sourceUri: String,
    private val savedStateHandle: SavedStateHandle,
    observeCategories: ObserveCategoriesUseCase,
    private val importDocument: ImportDocumentUseCase,
    private val discardCameraCapture: DiscardCameraCaptureUseCase,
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
            categories = categories.map { it.toChipUi() },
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
            is DocumentDetailsUiAction.OnCategoryClick -> selectCategory(action.categoryId)
            is DocumentDetailsUiAction.OnCategorySuggested -> if (formState.value.selectedCategoryId == null) selectCategory(action.categoryId)
            DocumentDetailsUiAction.OnSaveClick -> save()
            DocumentDetailsUiAction.OnCloseClick -> {
                discardCameraCapture(uiState.value.sourceUri)
                send(DocumentDetailsUiEffect.NavigateBack)
            }
        }
    }

    private fun selectCategory(categoryId: Long) {
        savedStateHandle[KEY_CATEGORY_ID] = categoryId
        formState.update { it.copy(selectedCategoryId = categoryId) }
    }

    private fun updateName(name: String) {
        savedStateHandle[KEY_NAME] = name
        formState.update {
            it.copy(name = name, nameError = if (name.isBlank()) UiText.StringResource(CoreUiR.string.document_name_required) else null)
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
                is Result.Success -> {
                    discardCameraCapture(state.sourceUri)
                    _effects.send(DocumentDetailsUiEffect.NavigateBack)
                }
                is Result.Failure -> {
                    formState.update { it.copy(isSaving = false) }
                    when (val error = result.error) {
                        ImportDocumentError.EmptyName -> formState.update {
                            it.copy(nameError = UiText.StringResource(CoreUiR.string.document_name_required))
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

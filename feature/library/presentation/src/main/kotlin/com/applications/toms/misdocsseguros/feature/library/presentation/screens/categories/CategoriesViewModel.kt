package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.CreateCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CreateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CreateCategoryDialogUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.mappers.toRowUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.mappers.toUiText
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

class CategoriesViewModel(
    observeCategories: ObserveCategoriesUseCase,
    private val createCategory: CreateCategoryUseCase,
) : ViewModel() {

    private val dialog = MutableStateFlow<CreateCategoryDialogUi?>(null)
    private var predefinedNames: List<String> = emptyList()

    private val _effects = Channel<CategoriesUiEffect>(Channel.BUFFERED)
    val effects: Flow<CategoriesUiEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<CategoriesUiState> = combine(observeCategories(), dialog) { categories, createDialog ->
        CategoriesUiState(
            predefined = categories.filterIsInstance<Category.Predefined>().map(Category::toRowUi),
            custom = categories.filterIsInstance<Category.Custom>().map(Category::toRowUi),
            createDialog = createDialog,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CategoriesUiState(),
    )

    fun onAction(action: CategoriesUiAction) {
        when (action) {
            CategoriesUiAction.OnBackClick -> send(CategoriesUiEffect.NavigateBack)
            CategoriesUiAction.OnCreateClick -> dialog.value = CreateCategoryDialogUi()
            CategoriesUiAction.OnCreateDismiss -> dialog.update { if (it?.isSaving == true) it else null }
            is CategoriesUiAction.OnNameChanged -> updateDialog { it.copy(name = action.value.take(MAX_NAME_LENGTH), error = null) }
            is CategoriesUiAction.OnIconSelected -> updateDialog { it.copy(icon = action.icon) }
            is CategoriesUiAction.OnPredefinedNamesResolved -> predefinedNames = action.names
            CategoriesUiAction.OnCreateConfirm -> create()
        }
    }

    private fun create() {
        val current = dialog.value ?: return
        if (current.isSaving) return
        updateDialog { it.copy(isSaving = true) }
        viewModelScope.launch {
            when (val result = createCategory(current.name, current.icon, predefinedNames)) {
                is Result.Success -> dialog.value = null
                is Result.Failure -> when (val error = result.error) {
                    is CreateCategoryError.Rejected -> updateDialog { it.copy(error = error.toUiText(), isSaving = false) }
                    is CreateCategoryError.Storage -> {
                        updateDialog { it.copy(isSaving = false) }
                        _effects.send(CategoriesUiEffect.ShowError(UiText.StringResource(R.string.category_create_error)))
                    }
                }
            }
        }
    }

    private fun updateDialog(transform: (CreateCategoryDialogUi) -> CreateCategoryDialogUi) {
        dialog.update { it?.let(transform) }
    }

    private fun send(effect: CategoriesUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MAX_NAME_LENGTH = 30
    }
}

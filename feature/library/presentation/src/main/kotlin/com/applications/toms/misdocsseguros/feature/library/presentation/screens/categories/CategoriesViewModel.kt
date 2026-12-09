package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.SaveCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CreateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DeleteCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.UpdateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryDialogUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.PendingCategoryDeletionUi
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
    observeDocuments: ObserveDocumentsUseCase,
    private val createCategory: CreateCategoryUseCase,
    private val updateCategory: UpdateCategoryUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
) : ViewModel() {

    private val dialog = MutableStateFlow<CategoryDialogUi?>(null)
    private val menuCategoryId = MutableStateFlow<Long?>(null)
    private val deletion = MutableStateFlow<DeletionRequest?>(null)
    private var predefinedNames: List<String> = emptyList()

    private val categories = observeCategories().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    private val documents = observeDocuments().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _effects = Channel<CategoriesUiEffect>(Channel.BUFFERED)
    val effects: Flow<CategoriesUiEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<CategoriesUiState> = combine(
        categories,
        documents,
        dialog,
        menuCategoryId,
        deletion,
    ) { categories, documents, currentDialog, menuId, request ->
        val custom = categories.filterIsInstance<Category.Custom>().associateBy { it.id.value }
        CategoriesUiState(
            predefined = categories.filterIsInstance<Category.Predefined>().map(Category::toRowUi),
            custom = custom.values.map(Category::toRowUi),
            dialog = currentDialog?.takeIf { it.editingId == null || it.editingId in custom },
            menuCategoryId = menuId?.takeIf { it in custom },
            pendingDeletion = request?.let { pending ->
                custom[pending.id]?.let { category ->
                    PendingCategoryDeletionUi(
                        id = pending.id,
                        name = category.name,
                        documentCount = pending.frozenCount ?: documents.count { it.categoryId.value == pending.id },
                        isDeleting = pending.isDeleting,
                    )
                }
            },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CategoriesUiState(),
    )

    fun onAction(action: CategoriesUiAction) {
        when (action) {
            CategoriesUiAction.OnBackClick -> send(CategoriesUiEffect.NavigateBack)
            CategoriesUiAction.OnCreateClick -> dialog.value = CategoryDialogUi()
            CategoriesUiAction.OnDialogDismiss -> dialog.update { if (it?.isSaving == true) it else null }
            is CategoriesUiAction.OnNameChanged -> updateDialog { it.copy(name = action.value.take(MAX_NAME_LENGTH), error = null) }
            is CategoriesUiAction.OnIconSelected -> updateDialog { it.copy(icon = action.icon) }
            is CategoriesUiAction.OnPredefinedNamesResolved -> predefinedNames = action.names
            CategoriesUiAction.OnSaveConfirm -> save()
            is CategoriesUiAction.OnCategoryMenuClick -> if (customCategory(action.id) != null) menuCategoryId.value = action.id
            CategoriesUiAction.OnCategoryMenuDismiss -> menuCategoryId.value = null
            is CategoriesUiAction.OnRenameClick -> startRename(action.id)
            is CategoriesUiAction.OnDeleteClick -> startDeletion(action.id)
            CategoriesUiAction.OnDeleteConfirm -> confirmDeletion()
            CategoriesUiAction.OnDeleteDismiss -> deletion.update { if (it?.isDeleting == true) it else null }
        }
    }

    private fun customCategory(id: Long): Category.Custom? =
        categories.value.filterIsInstance<Category.Custom>().firstOrNull { it.id.value == id }

    private fun startRename(id: Long) {
        val category = customCategory(id) ?: return
        menuCategoryId.value = null
        dialog.value = CategoryDialogUi(editingId = id, name = category.name, icon = category.icon)
    }

    private fun startDeletion(id: Long) {
        if (customCategory(id) == null) return
        menuCategoryId.value = null
        deletion.value = DeletionRequest(id)
    }

    private fun save() {
        val current = dialog.value ?: return
        if (current.isSaving) return
        updateDialog { it.copy(isSaving = true) }
        viewModelScope.launch {
            val editingId = current.editingId
            val result = if (editingId == null) {
                createCategory(current.name, current.icon, predefinedNames)
            } else {
                updateCategory(CategoryId(editingId), current.name, current.icon, predefinedNames)
            }
            when (result) {
                is Result.Success -> dialog.value = null
                is Result.Failure -> when (val error = result.error) {
                    is SaveCategoryError.Rejected -> updateDialog { it.copy(error = error.toUiText(), isSaving = false) }
                    SaveCategoryError.NotFound -> {
                        dialog.value = null
                        _effects.send(CategoriesUiEffect.ShowError(UiText.StringResource(R.string.category_rename_error)))
                    }
                    is SaveCategoryError.Storage -> {
                        updateDialog { it.copy(isSaving = false) }
                        val message = if (editingId == null) R.string.category_create_error else R.string.category_rename_error
                        _effects.send(CategoriesUiEffect.ShowError(UiText.StringResource(message)))
                    }
                }
            }
        }
    }

    private fun confirmDeletion() {
        val request = deletion.value ?: return
        if (request.isDeleting) return
        val count = documents.value.count { it.categoryId.value == request.id }
        deletion.value = request.copy(isDeleting = true, frozenCount = count)
        viewModelScope.launch {
            when (deleteCategory(CategoryId(request.id))) {
                is Result.Success -> deletion.value = null
                is Result.Failure -> {
                    deletion.update { it?.copy(isDeleting = false, frozenCount = null) }
                    _effects.send(CategoriesUiEffect.ShowError(UiText.StringResource(R.string.category_delete_error)))
                }
            }
        }
    }

    private fun updateDialog(transform: (CategoryDialogUi) -> CategoryDialogUi) {
        dialog.update { it?.let(transform) }
    }

    private fun send(effect: CategoriesUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private data class DeletionRequest(val id: Long, val isDeleting: Boolean = false, val frozenCount: Int? = null)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MAX_NAME_LENGTH = 30
    }
}

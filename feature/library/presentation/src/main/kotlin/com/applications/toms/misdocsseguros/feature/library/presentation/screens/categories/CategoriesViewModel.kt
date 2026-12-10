package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.error.SaveCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CreateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DeleteCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.MoveCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.UpdateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.model.label
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryDialogUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.PendingCategoryDeletionUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.mappers.isOther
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class CategoriesViewModel(
    observeCategories: ObserveCategoriesUseCase,
    observeDocuments: ObserveDocumentsUseCase,
    private val createCategory: CreateCategoryUseCase,
    private val updateCategory: UpdateCategoryUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
    private val moveCategory: MoveCategoryUseCase,
) : ViewModel() {

    private val dialog = MutableStateFlow<CategoryDialogUi?>(null)
    private val menuCategoryId = MutableStateFlow<Long?>(null)
    private val deletion = MutableStateFlow<DeletionRequest?>(null)
    private val shownOrder = MutableStateFlow<List<Long>?>(null)
    private val savingMoves = Mutex()
    private var movesInFlight = 0
    private var predefinedNames: Map<PredefinedCategory, String> = emptyMap()

    private val categories = observeCategories().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    private val documents = observeDocuments().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _effects = Channel<CategoriesUiEffect>(Channel.BUFFERED)
    val effects: Flow<CategoriesUiEffect> = _effects.receiveAsFlow()

    private val shownCategories = combine(categories, shownOrder) { stored, movedOrder -> stored.inOrder(movedOrder) }

    val uiState: StateFlow<CategoriesUiState> = combine(
        shownCategories,
        documents,
        dialog,
        menuCategoryId,
        deletion,
    ) { categories, documents, currentDialog, menuId, request ->
        val ids = categories.map { it.id.value }.toSet()
        CategoriesUiState(
            categories = categories.mapIndexed { index, category ->
                category.toRowUi(
                    deleteBlockedReason = deleteBlockedReason(category, categories, documents),
                    moveUpAvailable = index > 0,
                    moveDownAvailable = index < categories.lastIndex,
                )
            },
            canReorder = categories.size > 1,
            dialog = currentDialog?.takeIf { it.editingId == null || it.editingId in ids },
            menuCategoryId = menuId?.takeIf { it in ids },
            pendingDeletion = request?.let { pending ->
                categories.firstOrNull { it.id.value == pending.id }?.let { category ->
                    pendingDeletionUi(pending, category, categories, documents)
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
            is CategoriesUiAction.OnCategoryMoved -> move(action.id, action.toIndex)
            is CategoriesUiAction.OnNameChanged -> updateDialog { it.copy(name = action.value.take(MAX_NAME_LENGTH), error = null) }
            is CategoriesUiAction.OnIconSelected -> updateDialog { it.copy(icon = action.icon) }
            is CategoriesUiAction.OnPredefinedNamesResolved -> predefinedNames = action.names
            CategoriesUiAction.OnSaveConfirm -> save()
            is CategoriesUiAction.OnCategoryMenuClick -> if (category(action.id) != null) menuCategoryId.value = action.id
            CategoriesUiAction.OnCategoryMenuDismiss -> menuCategoryId.value = null
            is CategoriesUiAction.OnRenameClick -> startRename(action.id)
            is CategoriesUiAction.OnDeleteClick -> startDeletion(action.id)
            CategoriesUiAction.OnDeleteConfirm -> confirmDeletion()
            CategoriesUiAction.OnDeleteDismiss -> deletion.update { if (it?.isDeleting == true) it else null }
        }
    }

    private fun category(id: Long): Category? = categories.value.firstOrNull { it.id.value == id }

    private fun deleteBlockedReason(category: Category, all: List<Category>, documents: List<Document>): UiText? = when {
        all.size == 1 -> UiText.StringResource(R.string.category_delete_blocked_last)
        category.isOther() && documents.any { it.categoryId == category.id } ->
            UiText.StringResource(R.string.category_delete_blocked_other_with_documents)
        else -> null
    }

    private fun pendingDeletionUi(
        request: DeletionRequest,
        category: Category,
        all: List<Category>,
        documents: List<Document>,
    ): PendingCategoryDeletionUi {
        val other = all.firstOrNull { it.isOther() }
        val count = request.frozenCount ?: documents.count { it.categoryId.value == request.id }
        return PendingCategoryDeletionUi(
            id = request.id,
            name = category.label(),
            documentCount = count,
            destinationName = other?.label() ?: PredefinedCategory.OTHER.label(),
            recreatesDestination = request.frozenRecreates ?: (other == null && count > 0),
            isDeleting = request.isDeleting,
        )
    }

    private fun startRename(id: Long) {
        val category = category(id) ?: return
        menuCategoryId.value = null
        dialog.value = when (category) {
            is Category.Custom -> CategoryDialogUi(editingId = id, name = category.name, icon = category.icon)
            is Category.Predefined -> CategoryDialogUi(
                editingId = id,
                name = category.renamedTo ?: predefinedNames[category.type].orEmpty(),
                canPickIcon = false,
            )
        }
    }

    private fun startDeletion(id: Long) {
        val category = category(id) ?: return
        if (deleteBlockedReason(category, categories.value, documents.value) != null) return
        menuCategoryId.value = null
        deletion.value = DeletionRequest(category.id.value)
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
        val pending = pendingDeletionUi(request, category(request.id) ?: return, categories.value, documents.value)
        deletion.value = request.copy(isDeleting = true, frozenCount = pending.documentCount, frozenRecreates = pending.recreatesDestination)
        viewModelScope.launch {
            when (deleteCategory(CategoryId(request.id))) {
                is Result.Success -> deletion.value = null
                is Result.Failure -> {
                    deletion.update { it?.copy(isDeleting = false, frozenCount = null, frozenRecreates = null) }
                    _effects.send(CategoriesUiEffect.ShowError(UiText.StringResource(R.string.category_delete_error)))
                }
            }
        }
    }

    private fun move(id: Long, toIndex: Int) {
        val shown = shownOrder.value ?: categories.value.map { it.id.value }
        val fromIndex = shown.indexOf(id)
        if (fromIndex < 0) return
        val targetIndex = toIndex.coerceIn(0, shown.lastIndex)
        if (targetIndex == fromIndex) return

        shownOrder.value = shown.toMutableList().apply { add(targetIndex, removeAt(fromIndex)) }
        movesInFlight++
        viewModelScope.launch {
            val result = savingMoves.withLock { moveCategory(CategoryId(id), targetIndex) }
            movesInFlight--
            if (result is Result.Failure || movesInFlight == 0) shownOrder.value = null
            if (result is Result.Failure) _effects.send(CategoriesUiEffect.ShowError(UiText.StringResource(R.string.category_reorder_error)))
        }
    }

    private fun List<Category>.inOrder(order: List<Long>?): List<Category> {
        if (order == null) return this
        val byId = associateBy { it.id.value }
        val ordered = order.mapNotNull(byId::get)
        return ordered + filter { it.id.value !in order }
    }

    private fun updateDialog(transform: (CategoryDialogUi) -> CategoryDialogUi) {
        dialog.update { it?.let(transform) }
    }

    private fun send(effect: CategoriesUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private data class DeletionRequest(
        val id: Long,
        val isDeleting: Boolean = false,
        val frozenCount: Int? = null,
        val frozenRecreates: Boolean? = null,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MAX_NAME_LENGTH = 30
    }
}

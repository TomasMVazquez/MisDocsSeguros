package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareSelection
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ConfirmCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DeleteDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.DiscardCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.InspectImportSourceUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareCameraCaptureUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.PrepareShareUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SearchDocumentsByNameUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SweepCameraCapturesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.SweepShareFilesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.model.label
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.PendingDeletionUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.mappers.toCardUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.mappers.toFilters
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.mappers.toUiText
import kotlinx.coroutines.Job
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

class LibraryViewModel(
    private val savedStateHandle: SavedStateHandle,
    observeDocuments: ObserveDocumentsUseCase,
    observeCategories: ObserveCategoriesUseCase,
    private val searchDocumentsByName: SearchDocumentsByNameUseCase,
    private val inspectImportSource: InspectImportSourceUseCase,
    private val resolveDocumentPath: ResolveDocumentPathUseCase,
    private val deleteDocument: DeleteDocumentUseCase,
    private val prepareCameraCapture: PrepareCameraCaptureUseCase,
    private val confirmCameraCapture: ConfirmCameraCaptureUseCase,
    private val discardCameraCapture: DiscardCameraCaptureUseCase,
    sweepCameraCaptures: SweepCameraCapturesUseCase,
    private val prepareShare: PrepareShareUseCase,
    private val sweepShareFiles: SweepShareFilesUseCase,
) : ViewModel() {

    private val localState = MutableStateFlow(LibraryUiState())
    private val selectedCategoryId = savedStateHandle.getStateFlow<Long?>(KEY_CATEGORY_ID, null)
    private val searchQuery = savedStateHandle.getStateFlow<String?>(KEY_SEARCH_QUERY, null)

    private val _effects = Channel<LibraryUiEffect>(Channel.BUFFERED)
    val effects: Flow<LibraryUiEffect> = _effects.receiveAsFlow()

    val uiState: StateFlow<LibraryUiState> = combine(
        observeDocuments(),
        observeCategories(),
        selectedCategoryId,
        searchQuery,
        localState,
    ) { documents, categories, selectedId, savedQuery, current ->
        val categoriesById = categories.associateBy { it.id.value }
        // A filter the user can no longer see (library emptied, category gone) falls back to «All»,
        // so it never reappears later or travels to «Datos del documento» unnoticed.
        if (selectedId != null && (documents.isEmpty() || selectedId !in categoriesById)) {
            savedStateHandle[KEY_CATEGORY_ID] = null
        }
        // Same fallback for the search: with nothing left to search it must not reappear with the next import.
        if (savedQuery != null && documents.isEmpty()) {
            savedStateHandle[KEY_SEARCH_QUERY] = null
        }
        val query = savedQuery.takeIf { documents.isNotEmpty() }
        val inCategory = documents.filter { selectedId == null || it.categoryId.value == selectedId }
        val visible = searchDocumentsByName(inCategory, query.orEmpty())
        // Marked documents can be hidden by the filter or the search, but not gone from the library.
        val selection = current.selection?.intersect(documents.mapTo(HashSet()) { it.id.value })
        current.copy(
            isLoading = false,
            documents = visible.mapNotNull { document ->
                categoriesById[document.categoryId.value]?.let { category ->
                    document.toCardUi(
                        category,
                        thumbnailPath = resolveDocumentPath(document.filePath),
                        isSelected = selection?.contains(document.id.value),
                    )
                }
            },
            filters = if (documents.isEmpty()) emptyList() else categories.toFilters(selectedId),
            searchQuery = query,
            canSearch = documents.isNotEmpty(),
            hasImages = documents.any { it.type == DocumentType.IMAGE },
            noSearchResults = inCategory.isNotEmpty() && visible.isEmpty(),
            emptyCategoryLabel = if (documents.isNotEmpty() && inCategory.isEmpty()) {
                selectedId?.let(categoriesById::get)?.label()
            } else {
                null
            },
            // A confirmation for a document that is no longer listed would delete nothing the user can see.
            pendingDeletion = current.pendingDeletion?.takeIf { pending -> documents.any { it.id.value == pending.id } },
            selection = selection,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = LibraryUiState(),
    )

    init {
        viewModelScope.launch { sweepCameraCaptures(keepUri = pendingCapture) }
        viewModelScope.launch { sweepShareFiles() }
    }

    private var pendingCapture: String?
        get() = savedStateHandle.get<String>(KEY_PENDING_CAPTURE)
        set(value) {
            savedStateHandle[KEY_PENDING_CAPTURE] = value
        }

    private var shareLaunched = false
    private var shareJob: Job? = null

    private var captureIsForScan: Boolean
        get() = savedStateHandle.get<Boolean>(KEY_CAPTURE_IS_FOR_SCAN) ?: false
        set(value) {
            savedStateHandle[KEY_CAPTURE_IS_FOR_SCAN] = value
        }

    fun onAction(action: LibraryUiAction) {
        when (action) {
            LibraryUiAction.OnAddClick -> localState.update { it.copy(isAddSheetVisible = true) }
            LibraryUiAction.OnAddSheetDismiss -> localState.update { it.copy(isAddSheetVisible = false) }
            LibraryUiAction.OnImportFromGalleryClick -> {
                localState.update { it.copy(isAddSheetVisible = false) }
                send(LibraryUiEffect.LaunchPhotoPicker)
            }
            is LibraryUiAction.OnPhotoPicked -> action.uri?.let { send(LibraryUiEffect.NavigateToDocumentDetails(it, null, selectedCategoryId.value)) }
            LibraryUiAction.OnTakePhotoClick -> startCapture(forScan = false)
            LibraryUiAction.OnScanClick -> startCapture(forScan = true)
            is LibraryUiAction.OnCameraPermissionResult -> onCameraPermissionResult(action)
            is LibraryUiAction.OnPhotoTaken -> onPhotoTaken(action)
            LibraryUiAction.OnCameraLaunchFailed -> {
                discardPendingCapture()
                send(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_camera_unavailable)))
            }
            LibraryUiAction.OnOpenAppSettingsClick -> {
                localState.update { it.copy(isCameraSettingsDialogVisible = false) }
                send(LibraryUiEffect.OpenAppSettings)
            }
            LibraryUiAction.OnCameraSettingsDialogDismiss -> localState.update { it.copy(isCameraSettingsDialogVisible = false) }
            is LibraryUiAction.OnDocumentClick ->
                if (localState.value.selection != null) toggleSelection(action.id) else send(LibraryUiEffect.NavigateToDocumentViewer(action.id))
            LibraryUiAction.OnImportFromFilesClick -> {
                localState.update { it.copy(isAddSheetVisible = false) }
                send(LibraryUiEffect.LaunchFilePicker)
            }
            is LibraryUiAction.OnFilePicked -> action.uri?.let(::inspectPickedFile)
            is LibraryUiAction.OnCategoryFilterClick -> savedStateHandle[KEY_CATEGORY_ID] = action.categoryId
            LibraryUiAction.OnSearchOpen -> savedStateHandle[KEY_SEARCH_QUERY] = searchQuery.value ?: ""
            is LibraryUiAction.OnSearchQueryChange -> savedStateHandle[KEY_SEARCH_QUERY] = action.query
            LibraryUiAction.OnSearchClose -> savedStateHandle[KEY_SEARCH_QUERY] = null
            is LibraryUiAction.OnDocumentMenuClick -> localState.update { it.copy(menuDocumentId = action.id) }
            LibraryUiAction.OnDocumentMenuDismiss -> localState.update { it.copy(menuDocumentId = null) }
            is LibraryUiAction.OnEditDocumentClick -> {
                localState.update { it.copy(menuDocumentId = null) }
                send(LibraryUiEffect.NavigateToEditDocument(action.id))
            }
            is LibraryUiAction.OnDeleteDocumentClick -> askToDelete(action.id)
            LibraryUiAction.OnDeleteConfirm -> deletePendingDocument()
            LibraryUiAction.OnDeleteCancel -> localState.update { if (it.isDeleting) it else it.copy(pendingDeletion = null) }
            LibraryUiAction.OnTopMenuClick -> localState.update { it.copy(isTopMenuVisible = true) }
            LibraryUiAction.OnTopMenuDismiss -> localState.update { it.copy(isTopMenuVisible = false) }
            LibraryUiAction.OnCategoriesClick -> {
                localState.update { it.copy(isTopMenuVisible = false) }
                send(LibraryUiEffect.NavigateToCategories)
            }
            LibraryUiAction.OnCreatePdfClick -> {
                localState.update { it.copy(isTopMenuVisible = false) }
                send(LibraryUiEffect.NavigateToPdfSelection)
            }
            is LibraryUiAction.OnShareDocumentClick ->
                localState.update { it.copy(menuDocumentId = null, pendingShareIds = setOf(action.id)) }
            LibraryUiAction.OnShareManyClick -> localState.update { it.copy(isTopMenuVisible = false, selection = emptySet()) }
            LibraryUiAction.OnShareAsIsClick -> takePendingShare()?.let(::share)
            LibraryUiAction.OnShareWithWatermarkClick -> takePendingShare()?.let { send(LibraryUiEffect.NavigateToWatermark(it.toList())) }
            LibraryUiAction.OnShareOptionsDismiss -> localState.update { it.copy(pendingShareIds = null) }
            LibraryUiAction.OnSelectionClose -> closeSelection()
            LibraryUiAction.OnShareSelectedClick -> askHowToShare(uiState.value.selection.orEmpty())
            LibraryUiAction.OnScreenResumed -> sweepAfterShare()
            LibraryUiAction.OnShareLaunched -> shareLaunched = true
            LibraryUiAction.OnSettingsClick -> {
                localState.update { it.copy(isTopMenuVisible = false) }
                send(LibraryUiEffect.NavigateToSettings)
            }
        }
    }

    private fun toggleSelection(id: String) {
        localState.update { current ->
            current.selection?.let { current.copy(selection = ShareSelection.toggle(it, id)) } ?: current
        }
    }

    private fun askHowToShare(ids: Set<String>) {
        if (ids.isNotEmpty() && !localState.value.isPreparingShare) localState.update { it.copy(pendingShareIds = ids) }
    }

    private fun takePendingShare(): Set<String>? {
        val ids = localState.value.pendingShareIds
        localState.update { it.copy(pendingShareIds = null) }
        return ids
    }

    private fun share(ids: Set<String>) {
        if (ids.isEmpty() || localState.value.isPreparingShare) return
        localState.update { it.copy(isPreparingShare = true) }
        shareJob = viewModelScope.launch {
            when (val result = prepareShare(ids.mapTo(HashSet()) { DocumentId(it) })) {
                is Result.Success -> {
                    localState.update { it.copy(selection = null, isPreparingShare = false) }
                    _effects.send(LibraryUiEffect.LaunchShare(result.data))
                }
                is Result.Failure -> {
                    localState.update { it.copy(isPreparingShare = false) }
                    _effects.send(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_share_error)))
                }
            }
        }
    }

    private fun closeSelection() {
        val preparing = shareJob?.takeIf { it.isActive }
        preparing?.cancel()
        localState.update { it.copy(selection = null, isPreparingShare = false) }
        // Cancelling mid-copy can leave finished copies behind.
        if (preparing != null) viewModelScope.launch { sweepShareFiles() }
    }

    private fun sweepAfterShare() {
        if (!shareLaunched) return
        shareLaunched = false
        viewModelScope.launch { sweepShareFiles() }
    }

    private fun startCapture(forScan: Boolean) {
        captureIsForScan = forScan
        localState.update { it.copy(isAddSheetVisible = false) }
        send(LibraryUiEffect.RequestCameraPermission)
    }

    private fun onCameraPermissionResult(result: LibraryUiAction.OnCameraPermissionResult) {
        when {
            result.granted -> launchCamera()
            result.canAskAgain -> send(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.camera_permission_denied)))
            else -> localState.update { it.copy(isCameraSettingsDialogVisible = true) }
        }
    }

    private fun launchCamera() {
        viewModelScope.launch {
            when (val target = prepareCameraCapture()) {
                is Result.Success -> {
                    pendingCapture = target.data
                    _effects.send(LibraryUiEffect.LaunchCamera(target.data))
                }
                is Result.Failure -> _effects.send(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.library_camera_unavailable)))
            }
        }
    }

    private fun onPhotoTaken(result: LibraryUiAction.OnPhotoTaken) {
        val uri = pendingCapture ?: return
        viewModelScope.launch {
            when {
                !result.success -> discardPendingCapture()
                // Confirming already removed the empty file.
                !confirmCameraCapture(uri) -> pendingCapture = null
                else -> {
                    pendingCapture = null
                    val effect = if (captureIsForScan) {
                        LibraryUiEffect.NavigateToScan(uri, result.suggestedScanName, selectedCategoryId.value)
                    } else {
                        LibraryUiEffect.NavigateToCrop(uri, result.suggestedName, selectedCategoryId.value)
                    }
                    _effects.send(effect)
                }
            }
        }
    }

    private fun discardPendingCapture() {
        pendingCapture?.let { discardCameraCapture(it) }
        pendingCapture = null
    }

    private fun inspectPickedFile(uri: String) {
        viewModelScope.launch {
            when (val result = inspectImportSource(ImportSource(uri))) {
                is Result.Success -> _effects.send(LibraryUiEffect.NavigateToDocumentDetails(uri, result.data.suggestedName, selectedCategoryId.value))
                is Result.Failure -> _effects.send(LibraryUiEffect.ShowError(result.error.toUiText()))
            }
        }
    }

    private fun askToDelete(id: String) {
        val card = uiState.value.documents.firstOrNull { it.id == id }
        localState.update { it.copy(menuDocumentId = null, pendingDeletion = card?.let { PendingDeletionUi(it.id, it.name) }) }
    }

    private fun deletePendingDocument() {
        val current = localState.value
        val pending = current.pendingDeletion ?: return
        if (current.isDeleting) return
        localState.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            val result = deleteDocument(DocumentId(pending.id))
            localState.update { it.copy(pendingDeletion = null, isDeleting = false) }
            if (result is Result.Failure) {
                _effects.send(LibraryUiEffect.ShowError(UiText.StringResource(CoreUiR.string.delete_document_error)))
            }
        }
    }

    private fun send(effect: LibraryUiEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val KEY_CATEGORY_ID = "categoryId"
        const val KEY_SEARCH_QUERY = "searchQuery"
        const val KEY_PENDING_CAPTURE = "pendingCapture"
        const val KEY_CAPTURE_IS_FOR_SCAN = "captureIsForScan"
    }
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ResolveDocumentPathUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.UpdateDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.DocumentDetailsUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class EditDocumentViewModel(
    documentId: String,
    savedStateHandle: SavedStateHandle,
    observeDocuments: ObserveDocumentsUseCase,
    observeCategories: ObserveCategoriesUseCase,
    resolveDocumentPath: ResolveDocumentPathUseCase,
    updateDocument: UpdateDocumentUseCase,
) : ViewModel() {
    val effects: Flow<DocumentDetailsUiEffect> = TODO("TDD RED")
    val uiState: StateFlow<DocumentDetailsUiState> = TODO("TDD RED")

    fun onAction(action: DocumentDetailsUiAction): Unit = TODO("TDD RED")
}

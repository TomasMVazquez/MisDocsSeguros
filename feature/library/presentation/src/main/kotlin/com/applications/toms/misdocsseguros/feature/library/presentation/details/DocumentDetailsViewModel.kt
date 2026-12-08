package com.applications.toms.misdocsseguros.feature.library.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ImportDocumentUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class DocumentDetailsViewModel(
    sourceUri: String,
    savedStateHandle: SavedStateHandle,
    observeCategories: ObserveCategoriesUseCase,
    private val importDocument: ImportDocumentUseCase,
) : ViewModel() {

    val effects: Flow<DocumentDetailsUiEffect> = TODO("TDD RED")

    val uiState: StateFlow<DocumentDetailsUiState> = TODO("TDD RED")

    fun onAction(action: DocumentDetailsUiAction): Unit = TODO("TDD RED")
}

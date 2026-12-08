package com.applications.toms.misdocsseguros.feature.library.presentation.library

import androidx.lifecycle.ViewModel
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveDocumentsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class LibraryViewModel(
    observeDocuments: ObserveDocumentsUseCase,
    observeCategories: ObserveCategoriesUseCase,
) : ViewModel() {

    val effects: Flow<LibraryUiEffect> = TODO("TDD RED")

    val uiState: StateFlow<LibraryUiState> = TODO("TDD RED")

    fun onAction(action: LibraryUiAction): Unit = TODO("TDD RED")
}

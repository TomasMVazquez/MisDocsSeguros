package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import androidx.lifecycle.ViewModel
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.CreateCategoryUseCase
import com.applications.toms.misdocsseguros.feature.library.domain.usecase.ObserveCategoriesUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiEffect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow

class CategoriesViewModel(
    observeCategories: ObserveCategoriesUseCase,
    private val createCategory: CreateCategoryUseCase,
) : ViewModel() {
    val effects: Flow<CategoriesUiEffect> = emptyFlow()
    val uiState: StateFlow<CategoriesUiState> = MutableStateFlow(CategoriesUiState())

    fun onAction(action: CategoriesUiAction) {
        TODO("TDD RED")
    }
}

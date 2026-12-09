package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.DeleteCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.first

class DeleteCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(id: CategoryId): EmptyResult<DeleteCategoryError> {
        val isCustom = repository.observeCategories().first().any { it.id == id && it is Category.Custom }
        if (!isCustom) return Result.Failure(DeleteCategoryError.NotCustom)

        return when (val result = repository.deleteCategory(id)) {
            is Result.Success -> result
            is Result.Failure -> Result.Failure(DeleteCategoryError.Storage(result.error))
        }
    }
}

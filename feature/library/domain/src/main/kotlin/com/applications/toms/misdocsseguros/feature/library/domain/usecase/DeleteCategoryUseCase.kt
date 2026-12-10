package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.DeleteCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.first

class DeleteCategoryUseCase(
    private val categoryRepository: CategoryRepository,
    private val documentRepository: DocumentRepository,
) {
    suspend operator fun invoke(id: CategoryId): EmptyResult<DeleteCategoryError> {
        val categories = categoryRepository.observeCategories().first()
        val category = categories.firstOrNull { it.id == id } ?: return Result.Failure(DeleteCategoryError.NotFound)
        if (categories.size == 1) return Result.Failure(DeleteCategoryError.LastCategory)

        val isOtherWithDocuments = category is Category.Predefined &&
            category.type == PredefinedCategory.OTHER &&
            documentRepository.observeDocuments().first().any { it.categoryId == id }
        if (isOtherWithDocuments) return Result.Failure(DeleteCategoryError.OthersHasDocuments)

        return when (val result = categoryRepository.deleteCategory(id)) {
            is Result.Success -> result
            is Result.Failure -> Result.Failure(
                if (result.error == DataError.Local.NOT_FOUND) DeleteCategoryError.NotFound else DeleteCategoryError.Storage(result.error),
            )
        }
    }
}

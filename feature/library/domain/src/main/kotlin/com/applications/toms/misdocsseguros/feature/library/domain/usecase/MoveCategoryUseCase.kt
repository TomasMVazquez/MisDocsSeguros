package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ReorderCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.first

class MoveCategoryUseCase(private val categoryRepository: CategoryRepository) {
    suspend operator fun invoke(id: CategoryId, toIndex: Int): EmptyResult<ReorderCategoryError> {
        val currentOrder = categoryRepository.observeCategories().first().map { it.id }
        val fromIndex = currentOrder.indexOf(id)
        if (fromIndex < 0) return Result.Failure(ReorderCategoryError.NotFound)

        val targetIndex = toIndex.coerceIn(0, currentOrder.lastIndex)
        if (targetIndex == fromIndex) return Result.Success(Unit)

        val newOrder = currentOrder.toMutableList().apply { add(targetIndex, removeAt(fromIndex)) }
        return when (val result = categoryRepository.reorderCategories(newOrder)) {
            is Result.Success -> result
            is Result.Failure -> Result.Failure(
                if (result.error == DataError.Local.NOT_FOUND) ReorderCategoryError.NotFound else ReorderCategoryError.Storage(result.error),
            )
        }
    }
}

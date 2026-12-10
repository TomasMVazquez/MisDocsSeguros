package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.feature.library.domain.error.ReorderCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository

class MoveCategoryUseCase(private val categoryRepository: CategoryRepository) {
    suspend operator fun invoke(id: CategoryId, toIndex: Int): EmptyResult<ReorderCategoryError> = TODO("TDD RED")
}

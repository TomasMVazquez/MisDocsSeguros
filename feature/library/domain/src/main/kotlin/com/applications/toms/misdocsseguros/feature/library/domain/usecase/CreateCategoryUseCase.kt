package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.CreateCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository

class CreateCategoryUseCase(private val repository: CategoryRepository) {
    suspend operator fun invoke(
        name: String,
        icon: CategoryIcon,
        reservedNames: List<String>,
    ): Result<Category.Custom, CreateCategoryError> = TODO("TDD RED")
}

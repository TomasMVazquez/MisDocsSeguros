package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.CreateCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.categoryNameKey
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.first

class CreateCategoryUseCase(private val repository: CategoryRepository) {
    /** [reservedNames] are the predefined names in the current language, which the domain cannot know. */
    suspend operator fun invoke(
        name: String,
        icon: CategoryIcon,
        reservedNames: List<String>,
    ): Result<Category.Custom, CreateCategoryError> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.Failure(CreateCategoryError.Blank)

        val takenKeys = (reservedNames + repository.observeCategories().first().filterIsInstance<Category.Custom>().map { it.name })
            .map(::categoryNameKey)
        if (categoryNameKey(trimmed) in takenKeys) return Result.Failure(CreateCategoryError.Duplicate)

        return when (val result = repository.createCategory(trimmed, icon)) {
            is Result.Success -> result
            is Result.Failure -> Result.Failure(CreateCategoryError.Storage(result.error))
        }
    }
}

package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.SaveCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.first

class CreateCategoryUseCase(private val repository: CategoryRepository) {
    /** [reservedNames] are the predefined names in the current language, which the domain cannot know. */
    suspend operator fun invoke(
        name: String,
        icon: CategoryIcon,
        reservedNames: List<String>,
    ): Result<Category.Custom, SaveCategoryError> {
        val trimmed = name.trim()
        val customNames = repository.observeCategories().first().filterIsInstance<Category.Custom>().map { it.name }
        validateCategoryName(trimmed, reservedNames + customNames)?.let { return Result.Failure(it) }

        return when (val result = repository.createCategory(trimmed, icon)) {
            is Result.Success -> result
            is Result.Failure -> Result.Failure(SaveCategoryError.Storage(result.error))
        }
    }
}

package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.SaveCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.first

class CreateCategoryUseCase(private val repository: CategoryRepository) {
    /** [predefinedNames] are the predefined names in the current language, which the domain cannot know. */
    suspend operator fun invoke(
        name: String,
        icon: CategoryIcon,
        predefinedNames: Map<PredefinedCategory, String>,
    ): Result<Category.Custom, SaveCategoryError> {
        val trimmed = name.trim()
        val takenNames = repository.observeCategories().first().visibleNames(predefinedNames)
        validateCategoryName(trimmed, takenNames)?.let { return Result.Failure(it) }

        return when (val result = repository.createCategory(trimmed, icon)) {
            is Result.Success -> result
            is Result.Failure -> Result.Failure(SaveCategoryError.Storage(result.error))
        }
    }
}

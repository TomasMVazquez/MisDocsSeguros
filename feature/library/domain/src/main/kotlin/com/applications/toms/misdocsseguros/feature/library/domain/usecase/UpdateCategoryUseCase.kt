package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.SaveCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.first

class UpdateCategoryUseCase(private val repository: CategoryRepository) {
    /** [predefinedNames] are the predefined names in the current language, which the domain cannot know. */
    suspend operator fun invoke(
        id: CategoryId,
        name: String,
        icon: CategoryIcon,
        predefinedNames: Map<PredefinedCategory, String>,
    ): Result<Category, SaveCategoryError> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.Failure(SaveCategoryError.Blank)

        val categories = repository.observeCategories().first()
        if (categories.none { it.id == id }) return Result.Failure(SaveCategoryError.NotFound)

        val takenNames = categories.visibleNames(predefinedNames, excluding = id)
        validateCategoryName(trimmed, takenNames)?.let { return Result.Failure(it) }

        return when (val result = repository.updateCategory(id, trimmed, icon)) {
            is Result.Success -> result
            is Result.Failure -> Result.Failure(
                if (result.error == DataError.Local.NOT_FOUND) SaveCategoryError.NotFound else SaveCategoryError.Storage(result.error),
            )
        }
    }
}

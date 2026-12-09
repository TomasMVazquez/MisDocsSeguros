package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.SaveCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.first

class UpdateCategoryUseCase(private val repository: CategoryRepository) {
    /** [reservedNames] are the predefined names in the current language, which the domain cannot know. */
    suspend operator fun invoke(
        id: CategoryId,
        name: String,
        icon: CategoryIcon,
        reservedNames: List<String>,
    ): Result<Category.Custom, SaveCategoryError> {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return Result.Failure(SaveCategoryError.Blank)

        val custom = repository.observeCategories().first().filterIsInstance<Category.Custom>()
        if (custom.none { it.id == id }) return Result.Failure(SaveCategoryError.NotFound)

        val otherNames = custom.filterNot { it.id == id }.map { it.name }
        validateCategoryName(trimmed, reservedNames + otherNames)?.let { return Result.Failure(it) }

        return when (val result = repository.updateCategory(id, trimmed, icon)) {
            is Result.Success -> result
            is Result.Failure -> Result.Failure(
                if (result.error == DataError.Local.NOT_FOUND) SaveCategoryError.NotFound else SaveCategoryError.Storage(result.error),
            )
        }
    }
}

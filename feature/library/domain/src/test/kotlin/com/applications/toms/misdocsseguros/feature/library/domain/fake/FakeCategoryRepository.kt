package com.applications.toms.misdocsseguros.feature.library.domain.fake

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeCategoryRepository : CategoryRepository {
    val categories = MutableStateFlow<List<Category>>(
        PredefinedCategory.entries.mapIndexed { index, type ->
            Category.Predefined(CategoryId(index + 1L), type)
        },
    )
    var createFailure: DataError.Local? = null
    val createCalls = mutableListOf<Pair<String, CategoryIcon>>()

    override fun observeCategories(): Flow<List<Category>> = categories

    override suspend fun createCategory(name: String, icon: CategoryIcon): Result<Category.Custom, DataError.Local> {
        createCalls += name to icon
        createFailure?.let { return Result.Failure(it) }
        val created = Category.Custom(CategoryId(categories.value.size + 1L), name, icon)
        categories.value = categories.value + created
        return Result.Success(created)
    }
}

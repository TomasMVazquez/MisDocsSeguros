package com.applications.toms.misdocsseguros.feature.library.domain.fake

import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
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

    override fun observeCategories(): Flow<List<Category>> = categories
}

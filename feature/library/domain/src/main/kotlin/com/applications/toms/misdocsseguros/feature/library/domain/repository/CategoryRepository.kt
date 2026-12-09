package com.applications.toms.misdocsseguros.feature.library.domain.repository

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>

    /** Appends the category after every existing one. */
    suspend fun createCategory(name: String, icon: CategoryIcon): Result<Category.Custom, DataError.Local>

    /** Only own categories change; NOT_FOUND for a missing or predefined one. */
    suspend fun updateCategory(id: CategoryId, name: String, icon: CategoryIcon): Result<Category.Custom, DataError.Local>

    /** Moves its documents to «Otros» and then removes it; NOT_FOUND for a missing or predefined one. Safe to retry. */
    suspend fun deleteCategory(id: CategoryId): EmptyResult<DataError.Local>
}

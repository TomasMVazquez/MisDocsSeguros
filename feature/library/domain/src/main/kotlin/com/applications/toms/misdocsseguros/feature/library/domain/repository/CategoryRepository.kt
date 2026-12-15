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

    /** Renames any category; [icon] only applies to own ones. NOT_FOUND for a missing one. */
    suspend fun updateCategory(id: CategoryId, name: String, icon: CategoryIcon): Result<Category, DataError.Local>

    /** Recreates «Otros» if its documents need it, moves them there and removes the category; NOT_FOUND for a missing one. Safe to retry. */
    suspend fun deleteCategory(id: CategoryId): EmptyResult<DataError.Local>

    /** Stores [orderedIds] as the new order of every category; NOT_FOUND unless it lists exactly the stored ones. */
    suspend fun reorderCategories(orderedIds: List<CategoryId>): EmptyResult<DataError.Local>
}

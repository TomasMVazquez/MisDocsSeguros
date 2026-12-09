package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.CategoryDao
import com.applications.toms.misdocsseguros.feature.library.data.mapper.toDomainOrNull
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomCategoryRepository(
    private val categoryDao: CategoryDao,
    private val dispatchers: AppDispatchers,
    private val errorReporter: ErrorReporter,
) : CategoryRepository {
    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { rows -> rows.mapNotNull { it.toDomainOrNull() } }

    override suspend fun createCategory(name: String, icon: CategoryIcon): Result<Category.Custom, DataError.Local> =
        TODO("TDD RED")
}

package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.safeLocalCall
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.CategoryDao
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.DocumentDao
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import com.applications.toms.misdocsseguros.feature.library.data.mapper.toDomainOrNull
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RoomCategoryRepository(
    private val categoryDao: CategoryDao,
    private val documentDao: DocumentDao,
    private val dispatchers: AppDispatchers,
    private val errorReporter: ErrorReporter,
) : CategoryRepository {
    override fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAll().map { rows -> rows.mapNotNull { it.toDomainOrNull() } }

    override suspend fun createCategory(name: String, icon: CategoryIcon): Result<Category.Custom, DataError.Local> =
        withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                val position = categoryDao.lastPosition() + 1
                val entity = CategoryEntity(predefinedKey = null, name = name, position = position, iconKey = icon.name)
                Category.Custom(CategoryId(categoryDao.insert(entity)), name, icon)
            }
        }

    override suspend fun updateCategory(
        id: CategoryId,
        name: String,
        icon: CategoryIcon,
    ): Result<Category.Custom, DataError.Local> {
        val updatedRows = withContext(dispatchers.io) {
            safeLocalCall(errorReporter) { categoryDao.updateCustom(id.value, name, icon.name) }
        }
        return when (updatedRows) {
            is Result.Failure -> Result.Failure(updatedRows.error)
            is Result.Success ->
                if (updatedRows.data == 0) Result.Failure(DataError.Local.NOT_FOUND) else Result.Success(Category.Custom(id, name, icon))
        }
    }

    override suspend fun deleteCategory(id: CategoryId): EmptyResult<DataError.Local> {
        val deleted = withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                val isCustom = categoryDao.findById(id.value)?.let { it.predefinedKey == null } == true
                val otherId = categoryDao.findPredefinedId(PredefinedCategory.OTHER.name)
                if (!isCustom || otherId == null) {
                    false
                } else {
                    documentDao.moveToCategory(fromId = id.value, toId = otherId)
                    categoryDao.deleteCustom(id.value) > 0
                }
            }
        }
        return when (deleted) {
            is Result.Failure -> Result.Failure(deleted.error)
            is Result.Success -> if (deleted.data) Result.Success(Unit) else Result.Failure(DataError.Local.NOT_FOUND)
        }
    }
}

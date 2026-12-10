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
    ): Result<Category, DataError.Local> {
        val renamed = withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                val current = categoryDao.findById(id.value) ?: return@safeLocalCall null
                if (current.predefinedKey != null) {
                    categoryDao.updateName(id.value, name)
                    current.copy(name = name)
                } else {
                    categoryDao.updateNameAndIcon(id.value, name, icon.name)
                    current.copy(name = name, iconKey = icon.name)
                }
            }
        }
        return when (renamed) {
            is Result.Failure -> Result.Failure(renamed.error)
            is Result.Success -> renamed.data?.toDomainOrNull()?.let { Result.Success(it) } ?: Result.Failure(DataError.Local.NOT_FOUND)
        }
    }

    override suspend fun deleteCategory(id: CategoryId): EmptyResult<DataError.Local> {
        val deleted = withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                if (categoryDao.findById(id.value) == null) {
                    false
                } else {
                    moveDocumentsToOther(id.value)
                    categoryDao.deleteById(id.value) > 0
                }
            }
        }
        return when (deleted) {
            is Result.Failure -> Result.Failure(deleted.error)
            is Result.Success -> if (deleted.data) Result.Success(Unit) else Result.Failure(DataError.Local.NOT_FOUND)
        }
    }

    override suspend fun reorderCategories(orderedIds: List<CategoryId>): EmptyResult<DataError.Local> {
        val reordered = withContext(dispatchers.io) {
            safeLocalCall(errorReporter) {
                val stored = categoryDao.findAll()
                val requested = orderedIds.map { it.value }
                if (requested.size != stored.size || requested.toSet() != stored.map { it.id }.toSet()) {
                    false
                } else {
                    val byId = stored.associateBy { it.id }
                    categoryDao.updateAll(requested.mapIndexed { index, id -> byId.getValue(id).copy(position = index) })
                    true
                }
            }
        }
        return when (reordered) {
            is Result.Failure -> Result.Failure(reordered.error)
            is Result.Success -> if (reordered.data) Result.Success(Unit) else Result.Failure(DataError.Local.NOT_FOUND)
        }
    }

    private suspend fun moveDocumentsToOther(fromId: Long) {
        if (documentDao.countInCategory(fromId) == 0) return
        val otherId = categoryDao.findPredefinedId(PredefinedCategory.OTHER.name) ?: recreateOther()
        if (otherId != fromId) documentDao.moveToCategory(fromId = fromId, toId = otherId)
    }

    private suspend fun recreateOther(): Long {
        val entity = CategoryEntity(predefinedKey = PredefinedCategory.OTHER.name, name = null, position = categoryDao.lastPosition() + 1)
        return categoryDao.insert(entity)
    }
}

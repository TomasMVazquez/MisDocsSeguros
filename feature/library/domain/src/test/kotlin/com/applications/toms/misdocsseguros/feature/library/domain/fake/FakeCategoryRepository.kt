package com.applications.toms.misdocsseguros.feature.library.domain.fake

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.EmptyResult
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
    var updateFailure: DataError.Local? = null
    val updateCalls = mutableListOf<Triple<CategoryId, String, CategoryIcon>>()
    var deleteFailure: DataError.Local? = null
    var reorderFailure: DataError.Local? = null
    val reorderCalls = mutableListOf<List<CategoryId>>()
    val deleteCalls = mutableListOf<CategoryId>()

    override fun observeCategories(): Flow<List<Category>> = categories

    override suspend fun createCategory(name: String, icon: CategoryIcon): Result<Category.Custom, DataError.Local> {
        createCalls += name to icon
        createFailure?.let { return Result.Failure(it) }
        val created = Category.Custom(CategoryId(categories.value.size + 1L), name, icon)
        categories.value = categories.value + created
        return Result.Success(created)
    }

    override suspend fun updateCategory(id: CategoryId, name: String, icon: CategoryIcon): Result<Category, DataError.Local> {
        updateCalls += Triple(id, name, icon)
        updateFailure?.let { return Result.Failure(it) }
        val current = categories.value.firstOrNull { it.id == id } ?: return Result.Failure(DataError.Local.NOT_FOUND)
        val updated = when (current) {
            is Category.Predefined -> current.copy(renamedTo = name)
            is Category.Custom -> Category.Custom(id, name, icon)
        }
        categories.value = categories.value.map { if (it.id == id) updated else it }
        return Result.Success(updated)
    }

    override suspend fun deleteCategory(id: CategoryId): EmptyResult<DataError.Local> {
        deleteCalls += id
        deleteFailure?.let { return Result.Failure(it) }
        if (categories.value.none { it.id == id }) return Result.Failure(DataError.Local.NOT_FOUND)
        categories.value = categories.value.filterNot { it.id == id }
        return Result.Success(Unit)
    }

    override suspend fun reorderCategories(orderedIds: List<CategoryId>): EmptyResult<DataError.Local> {
        reorderCalls += orderedIds
        reorderFailure?.let { return Result.Failure(it) }
        val stored = categories.value
        if (orderedIds.size != stored.size || orderedIds.toSet() != stored.map { it.id }.toSet()) {
            return Result.Failure(DataError.Local.NOT_FOUND)
        }
        categories.value = orderedIds.map { id -> stored.first { it.id == id } }
        return Result.Success(Unit)
    }
}

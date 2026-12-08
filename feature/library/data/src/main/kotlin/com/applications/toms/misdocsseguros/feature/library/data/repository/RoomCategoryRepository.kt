package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.feature.library.data.local.dao.CategoryDao
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow

class RoomCategoryRepository(private val categoryDao: CategoryDao) : CategoryRepository {
    override fun observeCategories(): Flow<List<Category>> = TODO("TDD RED")
}

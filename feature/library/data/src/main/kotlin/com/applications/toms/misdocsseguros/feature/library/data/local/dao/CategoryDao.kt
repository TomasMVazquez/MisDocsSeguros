package com.applications.toms.misdocsseguros.feature.library.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY position ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Query("SELECT COALESCE(MAX(position), -1) FROM categories")
    suspend fun lastPosition(): Int
}

package com.applications.toms.misdocsseguros.feature.library.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY position ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY position ASC")
    suspend fun findAll(): List<CategoryEntity>

    @Update
    suspend fun updateAll(categories: List<CategoryEntity>)

    @Insert
    suspend fun insert(category: CategoryEntity): Long

    @Query("SELECT COALESCE(MAX(position), -1) FROM categories")
    suspend fun lastPosition(): Int

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun findById(id: Long): CategoryEntity?

    @Query("SELECT id FROM categories WHERE predefined_key = :key")
    suspend fun findPredefinedId(key: String): Long?

    @Query("UPDATE categories SET name = :name WHERE id = :id")
    suspend fun updateName(id: Long, name: String): Int

    @Query("UPDATE categories SET name = :name, icon_key = :iconKey WHERE id = :id")
    suspend fun updateNameAndIcon(id: Long, name: String, iconKey: String): Int

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long): Int
}

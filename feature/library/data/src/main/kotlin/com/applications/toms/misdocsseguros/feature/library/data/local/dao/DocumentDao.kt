package com.applications.toms.misdocsseguros.feature.library.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.DocumentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY created_at DESC")
    fun observeAll(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun findById(id: String): DocumentEntity?

    @Insert
    suspend fun insert(document: DocumentEntity)

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("UPDATE documents SET name = :name, category_id = :categoryId WHERE id = :id")
    suspend fun updateNameAndCategory(id: String, name: String, categoryId: Long): Int

    @Query("SELECT COUNT(*) FROM documents WHERE category_id = :categoryId")
    suspend fun countInCategory(categoryId: Long): Int

    @Query("UPDATE documents SET category_id = :toId WHERE category_id = :fromId")
    suspend fun moveToCategory(fromId: Long, toId: Long): Int
}

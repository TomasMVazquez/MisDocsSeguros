package com.applications.toms.misdocsseguros.feature.library.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.CategoryDao
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.DocumentDao
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.DocumentEntity
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory

// Not encrypted yet: SQLCipher arrives with INI-2 (Toms, 2026-12-08), which decides how to move existing data.
@Database(entities = [CategoryEntity::class, DocumentEntity::class], version = 3, exportSchema = true)
abstract class LibraryDatabase : RoomDatabase() {
    abstract fun documentDao(): DocumentDao

    abstract fun categoryDao(): CategoryDao

    companion object {
        private const val NAME = "library.db"

        fun build(context: Context): LibraryDatabase =
            Room.databaseBuilder(context, LibraryDatabase::class.java, NAME)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .addCallback(SeedPredefinedCategories)
                .build()
    }
}

private object SeedPredefinedCategories : RoomDatabase.Callback() {
    override fun onCreate(db: SupportSQLiteDatabase) {
        PredefinedCategory.entries.forEachIndexed { position, category ->
            db.execSQL(
                "INSERT INTO categories (predefined_key, name, position) VALUES (?, NULL, ?)",
                arrayOf<Any>(category.name, position),
            )
        }
    }
}

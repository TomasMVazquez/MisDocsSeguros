package com.applications.toms.misdocsseguros.feature.library.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.CategoryDao
import com.applications.toms.misdocsseguros.feature.library.data.local.dao.DocumentDao
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.DocumentEntity
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory

@Database(entities = [CategoryEntity::class, DocumentEntity::class], version = 3, exportSchema = true)
abstract class LibraryDatabase : RoomDatabase() {
    abstract fun documentDao(): DocumentDao

    abstract fun categoryDao(): CategoryDao

    companion object {
        const val FILE_NAME = "library.db"

        fun build(context: Context, passphrase: ByteArray): LibraryDatabase =
            Room.databaseBuilder(context, LibraryDatabase::class.java, FILE_NAME)
                .openHelperFactory(SupportOpenHelperFactory(passphrase))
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

package com.applications.toms.misdocsseguros.feature.library.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Own categories (HU-16) store their icon; the seeded predefined ones keep it null. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE categories ADD COLUMN icon_key TEXT")
    }
}

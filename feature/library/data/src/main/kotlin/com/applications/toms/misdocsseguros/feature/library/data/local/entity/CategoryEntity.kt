package com.applications.toms.misdocsseguros.feature.library.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** [predefinedKey] is set for the seeded categories; [name] is reserved for the user's own ones (HU-16). */
@Entity(
    tableName = "categories",
    indices = [Index(value = ["predefined_key"], unique = true)],
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "predefined_key") val predefinedKey: String?,
    val name: String?,
    val position: Int,
)

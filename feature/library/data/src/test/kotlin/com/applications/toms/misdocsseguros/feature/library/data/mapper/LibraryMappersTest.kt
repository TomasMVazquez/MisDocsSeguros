package com.applications.toms.misdocsseguros.feature.library.data.mapper

import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryMappersTest {

    @Test
    fun `given a seeded row, when mapping it, then it becomes a predefined category`() {
        // Given
        val entity = CategoryEntity(id = 3, predefinedKey = "VEHICLE", name = null, position = 2)

        // When
        val category = entity.toDomainOrNull()

        // Then
        assertEquals(Category.Predefined(CategoryId(3), PredefinedCategory.VEHICLE), category)
    }

    @Test
    fun `given a seeded row with a name, when mapping it, then it becomes a predefined category renamed to that name`() {
        // Given
        val entity = CategoryEntity(id = 3, predefinedKey = "VEHICLE", name = "Coche", position = 2)

        // When
        val category = entity.toDomainOrNull()

        // Then
        assertEquals(Category.Predefined(CategoryId(3), PredefinedCategory.VEHICLE, renamedTo = "Coche"), category)
    }

    @Test
    fun `given an own row with name and icon, when mapping it, then it becomes a custom category`() {
        // Given
        val entity = CategoryEntity(id = 9, predefinedKey = null, name = "Mascotas", position = 5, iconKey = "PETS")

        // When
        val category = entity.toDomainOrNull()

        // Then
        assertEquals(Category.Custom(CategoryId(9), "Mascotas", CategoryIcon.PETS), category)
    }

    @Test
    fun `given own rows without a name or with an unknown icon, when mapping them, then they are skipped`() {
        // Given
        val withoutName = CategoryEntity(id = 9, predefinedKey = null, name = null, position = 5, iconKey = "PETS")
        val unknownIcon = CategoryEntity(id = 10, predefinedKey = null, name = "Casa", position = 6, iconKey = "ROCKET")
        val withoutIcon = CategoryEntity(id = 11, predefinedKey = null, name = "Casa", position = 7, iconKey = null)

        // When
        val categories = listOf(withoutName, unknownIcon, withoutIcon).map { it.toDomainOrNull() }

        // Then
        assertEquals(listOf(null, null, null), categories)
    }

    @Test
    fun `given common image MIME types, when choosing the extension, then the usual one is used`() {
        // Given
        val mimeTypes = listOf("image/jpeg", "image/png", "image/webp", "image/heic", "image/heif", "image/gif", "application/pdf", "image/bmp", null)

        // When
        val extensions = mimeTypes.map { extensionForMimeType(it) }

        // Then
        assertEquals(listOf("jpg", "png", "webp", "heic", "heif", "gif", "pdf", "img", "img"), extensions)
    }

    @Test
    fun `given MIME types, when choosing the document type, then only PDF is a PDF and the rest are images`() {
        // Given
        val mimeTypes = listOf("application/pdf", "image/jpeg", "image/png", null)

        // When
        val types = mimeTypes.map { documentTypeForMimeType(it) }

        // Then
        assertEquals(listOf(DocumentType.PDF, DocumentType.IMAGE, DocumentType.IMAGE, DocumentType.IMAGE), types)
    }
}

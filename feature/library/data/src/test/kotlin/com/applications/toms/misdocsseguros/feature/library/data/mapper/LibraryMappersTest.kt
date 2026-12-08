package com.applications.toms.misdocsseguros.feature.library.data.mapper

import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeCategoryDao
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import com.applications.toms.misdocsseguros.feature.library.data.repository.RoomCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
    fun `given a row without predefined key, when mapping it, then it is skipped until HU-16`() {
        // Given
        val entity = CategoryEntity(id = 9, predefinedKey = null, name = "Mascotas", position = 5)

        // When
        val category = entity.toDomainOrNull()

        // Then
        assertNull(category)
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

    @Test
    fun `given the category rows, when observing categories, then only predefined ones come in position order`() = runTest {
        // Given
        val dao = FakeCategoryDao(
            listOf(
                CategoryEntity(1, "IDENTITY", null, 0),
                CategoryEntity(2, "WORK", null, 1),
                CategoryEntity(9, null, "Mascotas", 5),
            ),
        )

        // When
        val categories = RoomCategoryRepository(dao).observeCategories().first()

        // Then
        assertEquals(
            listOf(
                Category.Predefined(CategoryId(1), PredefinedCategory.IDENTITY),
                Category.Predefined(CategoryId(2), PredefinedCategory.WORK),
            ),
            categories,
        )
    }
}

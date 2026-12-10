package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.DeleteCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteCategoryUseCaseTest {

    private val categories = FakeCategoryRepository()
    private val documents = FakeDocumentRepository()
    private val deleteCategory = DeleteCategoryUseCase(categories, documents)

    private fun predefinedId(type: PredefinedCategory): CategoryId =
        categories.categories.value.filterIsInstance<Category.Predefined>().first { it.type == type }.id

    private suspend fun createOwn(name: String): CategoryId =
        (categories.createCategory(name, CategoryIcon.HOME) as Result.Success).data.id

    private fun addDocument(categoryId: CategoryId) {
        documents.documents.value += Document(
            id = DocumentId("doc-${documents.documents.value.size}"),
            name = "Documento",
            categoryId = categoryId,
            type = DocumentType.IMAGE,
            filePath = "documents/doc.jpg",
            createdAt = Instant.fromEpochMilliseconds(0),
        )
    }

    private fun keepOnly(vararg ids: CategoryId) {
        categories.categories.value = categories.categories.value.filter { it.id in ids }
    }

    @Test
    fun `given an own category, when deleting it, then the repository removes it`() = runTest {
        // Given
        val id = createOwn("Hogar")

        // When
        val result = deleteCategory(id)

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf(id), categories.deleteCalls)
        assertTrue(categories.categories.value.none { it.id == id })
    }

    @Test
    fun `given a predefined category, when deleting it, then the repository removes it`() = runTest {
        // Given
        val work = predefinedId(PredefinedCategory.WORK)

        // When
        val result = deleteCategory(work)

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf(work), categories.deleteCalls)
    }

    @Test
    fun `given a category with documents, when deleting it, then the repository is called so they move to «Otros»`() = runTest {
        // Given
        val id = createOwn("Hogar")
        addDocument(id)

        // When
        val result = deleteCategory(id)

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf(id), categories.deleteCalls)
    }

    @Test
    fun `given a missing category, when deleting, then it fails as not found without touching the repository`() = runTest {
        // Given / When
        val result = deleteCategory(CategoryId(999))

        // Then
        assertEquals(Result.Failure(DeleteCategoryError.NotFound), result)
        assertTrue(categories.deleteCalls.isEmpty())
    }

    @Test
    fun `given only one category left, when deleting it, then it fails as last category and stays`() = runTest {
        // Given
        val only = createOwn("Hogar")
        keepOnly(only)

        // When
        val result = deleteCategory(only)

        // Then
        assertEquals(Result.Failure(DeleteCategoryError.LastCategory), result)
        assertTrue(categories.deleteCalls.isEmpty())
    }

    @Test
    fun `given «Otros» with documents, when deleting it, then it fails as having documents and stays`() = runTest {
        // Given
        val other = predefinedId(PredefinedCategory.OTHER)
        addDocument(other)

        // When
        val result = deleteCategory(other)

        // Then
        assertEquals(Result.Failure(DeleteCategoryError.OthersHasDocuments), result)
        assertTrue(categories.deleteCalls.isEmpty())
    }

    @Test
    fun `given «Otros» renamed with documents, when deleting it, then it still fails as having documents`() = runTest {
        // Given
        val other = predefinedId(PredefinedCategory.OTHER)
        categories.updateCategory(other, "Papeles", CategoryIcon.HOME)
        addDocument(other)

        // When
        val result = deleteCategory(other)

        // Then
        assertEquals(Result.Failure(DeleteCategoryError.OthersHasDocuments), result)
    }

    @Test
    fun `given an empty «Otros», when deleting it, then the repository removes it`() = runTest {
        // Given
        val other = predefinedId(PredefinedCategory.OTHER)

        // When
        val result = deleteCategory(other)

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf(other), categories.deleteCalls)
    }

    @Test
    fun `given the storage fails, when deleting, then the storage error comes back and the category stays`() = runTest {
        // Given
        val id = createOwn("Hogar")
        categories.deleteFailure = DataError.Local.UNKNOWN

        // When
        val result = deleteCategory(id)

        // Then
        assertEquals(Result.Failure(DeleteCategoryError.Storage(DataError.Local.UNKNOWN)), result)
        assertTrue(categories.categories.value.any { it.id == id })
    }
}

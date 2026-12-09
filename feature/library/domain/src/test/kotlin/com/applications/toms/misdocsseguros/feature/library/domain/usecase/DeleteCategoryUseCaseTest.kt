package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.DeleteCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteCategoryUseCaseTest {

    private val repository = FakeCategoryRepository()
    private val createCategory = CreateCategoryUseCase(repository)
    private val deleteCategory = DeleteCategoryUseCase(repository)

    private suspend fun createOwn(name: String): CategoryId =
        (createCategory(name, CategoryIcon.HOME, emptyList()) as Result.Success).data.id

    @Test
    fun `given an own category, when deleting it, then the repository removes it`() = runTest {
        // Given
        val id = createOwn("Hogar")

        // When
        val result = deleteCategory(id)

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf(id), repository.deleteCalls)
        assertTrue(repository.categories.value.none { it.id == id })
    }

    @Test
    fun `given a predefined category or a missing one, when deleting, then it fails as not custom without touching the repository`() = runTest {
        // Given
        val predefined = repository.categories.value.first().id

        // When
        val onPredefined = deleteCategory(predefined)
        val onMissing = deleteCategory(CategoryId(999))

        // Then
        assertEquals(Result.Failure(DeleteCategoryError.NotCustom), onPredefined)
        assertEquals(Result.Failure(DeleteCategoryError.NotCustom), onMissing)
        assertTrue(repository.deleteCalls.isEmpty())
    }

    @Test
    fun `given the storage fails, when deleting, then the storage error comes back and the category stays`() = runTest {
        // Given
        val id = createOwn("Hogar")
        repository.deleteFailure = DataError.Local.UNKNOWN

        // When
        val result = deleteCategory(id)

        // Then
        assertEquals(Result.Failure(DeleteCategoryError.Storage(DataError.Local.UNKNOWN)), result)
        assertTrue(repository.categories.value.any { it.id == id })
    }
}

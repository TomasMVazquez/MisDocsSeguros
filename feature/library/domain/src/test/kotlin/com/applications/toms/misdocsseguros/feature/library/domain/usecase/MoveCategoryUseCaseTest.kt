package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ReorderCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoveCategoryUseCaseTest {

    private val categories = FakeCategoryRepository()
    private val moveCategory = MoveCategoryUseCase(categories)

    private fun ids(vararg values: Long) = values.map(::CategoryId)

    private suspend fun order(): List<CategoryId> = categories.observeCategories().first().map { it.id }

    @Test
    fun `given five categories, when moving the third one up, then it swaps with the second`() = runTest {
        // Given
        val third = CategoryId(3)

        // When
        val result = moveCategory(third, toIndex = 1)

        // Then
        assertTrue(result is Result.Success)
        assertEquals(ids(1, 3, 2, 4, 5), order())
    }

    @Test
    fun `given five categories, when moving the third one down, then it swaps with the fourth`() = runTest {
        // Given
        val third = CategoryId(3)

        // When
        moveCategory(third, toIndex = 3)

        // Then
        assertEquals(ids(1, 2, 4, 3, 5), order())
    }

    @Test
    fun `given five categories, when moving the last one to the top, then it goes first and the rest keep their order`() = runTest {
        // Given
        val last = CategoryId(5)

        // When
        moveCategory(last, toIndex = 0)

        // Then
        assertEquals(ids(5, 1, 2, 3, 4), order())
    }

    @Test
    fun `given five categories, when moving the first one to the bottom, then it goes last and the rest keep their order`() = runTest {
        // Given
        val first = CategoryId(1)

        // When
        moveCategory(first, toIndex = 4)

        // Then
        assertEquals(ids(2, 3, 4, 5, 1), order())
    }

    @Test
    fun `given an index past the end, when moving a category, then it goes last`() = runTest {
        // Given
        val first = CategoryId(1)

        // When
        moveCategory(first, toIndex = 99)

        // Then
        assertEquals(ids(2, 3, 4, 5, 1), order())
    }

    @Test
    fun `given a negative index, when moving a category, then it goes first`() = runTest {
        // Given
        val last = CategoryId(5)

        // When
        moveCategory(last, toIndex = -3)

        // Then
        assertEquals(ids(5, 1, 2, 3, 4), order())
    }

    @Test
    fun `given a category already at the target index, when moving it there, then nothing is stored and it succeeds`() = runTest {
        // Given
        val second = CategoryId(2)

        // When
        val result = moveCategory(second, toIndex = 1)

        // Then
        assertTrue(result is Result.Success)
        assertTrue(categories.reorderCalls.isEmpty())
    }

    @Test
    fun `given a category that does not exist, when moving it, then it fails with not found and nothing is stored`() = runTest {
        // Given
        val missing = CategoryId(42)

        // When
        val result = moveCategory(missing, toIndex = 0)

        // Then
        assertEquals(Result.Failure(ReorderCategoryError.NotFound), result)
        assertTrue(categories.reorderCalls.isEmpty())
    }

    @Test
    fun `given the repository reports not found, when moving a category, then it fails with not found`() = runTest {
        // Given
        categories.reorderFailure = DataError.Local.NOT_FOUND

        // When
        val result = moveCategory(CategoryId(1), toIndex = 2)

        // Then
        assertEquals(Result.Failure(ReorderCategoryError.NotFound), result)
    }

    @Test
    fun `given the storage fails, when moving a category, then it fails with a storage error and the order is unchanged`() = runTest {
        // Given
        categories.reorderFailure = DataError.Local.DISK_FULL

        // When
        val result = moveCategory(CategoryId(1), toIndex = 2)

        // Then
        assertEquals(Result.Failure(ReorderCategoryError.Storage(DataError.Local.DISK_FULL)), result)
        assertEquals(ids(1, 2, 3, 4, 5), order())
    }
}

package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeCategoryDao
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeErrorReporter
import com.applications.toms.misdocsseguros.feature.library.data.fake.TestAppDispatchers
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomCategoryRepositoryTest {

    private val seeded = listOf(
        CategoryEntity(1, "IDENTITY", null, 0),
        CategoryEntity(2, "WORK", null, 1),
    )
    private val dao = FakeCategoryDao(seeded)

    private fun TestScope.repository() = RoomCategoryRepository(
        categoryDao = dao,
        dispatchers = TestAppDispatchers(StandardTestDispatcher(testScheduler)),
        errorReporter = FakeErrorReporter(),
    )

    @Test
    fun `given predefined and own rows, when observing categories, then predefined and own ones are both listed`() = runTest {
        // Given
        val rows = listOf(
            CategoryEntity(1, "IDENTITY", null, 0),
            CategoryEntity(2, "WORK", null, 1),
            CategoryEntity(9, null, "Mascotas", 5, iconKey = "PETS"),
        )
        val repository = RoomCategoryRepository(FakeCategoryDao(rows), TestAppDispatchers(StandardTestDispatcher(testScheduler)), FakeErrorReporter())

        // When
        val categories = repository.observeCategories().first()

        // Then
        assertEquals(
            listOf(
                Category.Predefined(CategoryId(1), PredefinedCategory.IDENTITY),
                Category.Predefined(CategoryId(2), PredefinedCategory.WORK),
                Category.Custom(CategoryId(9), "Mascotas", CategoryIcon.PETS),
            ),
            categories,
        )
    }

    @Test
    fun `given the seeded categories, when creating one, then it is stored after them with its icon and returned`() = runTest {
        // Given
        val repository = repository()

        // When
        val result = repository.createCategory("Hogar", CategoryIcon.HOME)

        // Then
        val created = (result as Result.Success).data
        assertEquals(Category.Custom(CategoryId(3), "Hogar", CategoryIcon.HOME), created)
        assertEquals(CategoryEntity(3, null, "Hogar", 2, "HOME"), dao.observeAll().first().last())
    }

    @Test
    fun `given an own category already stored, when creating another, then it goes after the last position`() = runTest {
        // Given
        val repository = repository()
        repository.createCategory("Hogar", CategoryIcon.HOME)

        // When
        repository.createCategory("Mascotas", CategoryIcon.PETS)

        // Then
        assertEquals(listOf(0, 1, 2, 3), dao.observeAll().first().map { it.position })
    }

    @Test
    fun `given the insert fails, when creating a category, then a local error comes back and nothing is stored`() = runTest {
        // Given
        dao.insertFailure = IOException("disk")
        val repository = repository()

        // When
        val result = repository.createCategory("Hogar", CategoryIcon.HOME)

        // Then
        assertTrue(result is Result.Failure)
        assertEquals(seeded, dao.observeAll().first())
    }

    @Test
    fun `given reading the last position fails, when creating a category, then a local error comes back`() = runTest {
        // Given
        dao.lastPositionFailure = IOException("disk")
        val repository = repository()

        // When
        val result = repository.createCategory("Hogar", CategoryIcon.HOME)

        // Then
        assertTrue(result is Result.Failure)
    }
}

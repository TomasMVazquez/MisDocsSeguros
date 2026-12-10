package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeCategoryDao
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeDocumentDao
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeErrorReporter
import com.applications.toms.misdocsseguros.feature.library.data.fake.TestAppDispatchers
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.CategoryEntity
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.DocumentEntity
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
        CategoryEntity(3, "OTHER", null, 2),
    )
    private val dao = FakeCategoryDao(seeded)
    private val documentDao = FakeDocumentDao()

    private fun TestScope.repository() = RoomCategoryRepository(
        categoryDao = dao,
        documentDao = documentDao,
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
        val repository = RoomCategoryRepository(FakeCategoryDao(rows), FakeDocumentDao(), TestAppDispatchers(StandardTestDispatcher(testScheduler)), FakeErrorReporter())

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
        assertEquals(Category.Custom(CategoryId(4), "Hogar", CategoryIcon.HOME), created)
        assertEquals(CategoryEntity(4, null, "Hogar", 3, "HOME"), dao.observeAll().first().last())
    }

    @Test
    fun `given an own category already stored, when creating another, then it goes after the last position`() = runTest {
        // Given
        val repository = repository()
        repository.createCategory("Hogar", CategoryIcon.HOME)

        // When
        repository.createCategory("Mascotas", CategoryIcon.PETS)

        // Then
        assertEquals(listOf(0, 1, 2, 3, 4), dao.observeAll().first().map { it.position })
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

    private suspend fun TestScope.storeOwnCategoryWithDocuments(): Long {
        val id = repository().createCategory("Hogar", CategoryIcon.HOME).let { (it as Result.Success).data.id.value }
        documentDao.rows.value = listOf(document("a", id), document("b", id), document("c", 2))
        return id
    }

    private fun document(id: String, categoryId: Long) =
        DocumentEntity(id, "Doc $id", categoryId, "IMAGE", "documents/$id.jpg", 1L)

    @Test
    fun `given an own category, when renaming it, then name and icon change, its position stays and the updated category comes back`() = runTest {
        // Given
        val id = storeOwnCategoryWithDocuments()

        // When
        val result = repository().updateCategory(CategoryId(id), "Casa", CategoryIcon.KEY)

        // Then
        assertEquals(Category.Custom(CategoryId(id), "Casa", CategoryIcon.KEY), (result as Result.Success).data)
        assertEquals(CategoryEntity(id, null, "Casa", 3, "KEY"), dao.observeAll().first().last())
    }

    @Test
    fun `given a predefined category, when renaming it, then only its name changes and it comes back renamed`() = runTest {
        // Given
        val repository = repository()

        // When
        val result = repository.updateCategory(CategoryId(2), "Empleo", CategoryIcon.KEY)

        // Then
        assertEquals(Category.Predefined(CategoryId(2), PredefinedCategory.WORK, renamedTo = "Empleo"), (result as Result.Success).data)
        assertEquals(CategoryEntity(2, "WORK", "Empleo", 1, iconKey = null), dao.observeAll().first()[1])
    }

    @Test
    fun `given a missing category, when renaming, then it fails as not found and nothing changes`() = runTest {
        // Given / When
        val result = repository().updateCategory(CategoryId(99), "Mío", CategoryIcon.HOME)

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
        assertEquals(seeded, dao.observeAll().first())
    }

    @Test
    fun `given the update fails, when renaming, then a local error comes back and the name stays`() = runTest {
        // Given
        val id = storeOwnCategoryWithDocuments()
        dao.updateFailure = IOException("disk")

        // When
        val result = repository().updateCategory(CategoryId(id), "Casa", CategoryIcon.KEY)

        // Then
        assertTrue(result is Result.Failure)
        assertEquals("Hogar", dao.observeAll().first().last().name)
    }

    @Test
    fun `given an own category with two documents, when deleting it, then its documents move to Otros and it disappears`() = runTest {
        // Given
        val id = storeOwnCategoryWithDocuments()

        // When
        val result = repository().deleteCategory(CategoryId(id))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(seeded, dao.observeAll().first())
        assertEquals(mapOf("a" to 3L, "b" to 3L, "c" to 2L), documentDao.rows.value.associate { it.id to it.categoryId })
    }

    @Test
    fun `given a predefined category with documents, when deleting it, then its documents move to Otros and it disappears`() = runTest {
        // Given
        documentDao.rows.value = listOf(document("a", 2))

        // When
        val result = repository().deleteCategory(CategoryId(2))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(seeded.filterNot { it.id == 2L }, dao.observeAll().first())
        assertEquals(3L, documentDao.rows.value.single().categoryId)
    }

    @Test
    fun `given Otros renamed, when deleting another category with documents, then they move to the renamed Otros`() = runTest {
        // Given
        repository().updateCategory(CategoryId(3), "Papeles", CategoryIcon.HOME)
        documentDao.rows.value = listOf(document("a", 2))

        // When
        repository().deleteCategory(CategoryId(2))

        // Then
        assertEquals(3L, documentDao.rows.value.single().categoryId)
        assertEquals(listOf(1L, 3L), dao.observeAll().first().map { it.id })
    }

    @Test
    fun `given Otros no longer exists, when deleting a category with documents, then Otros is recreated at the end and receives them`() = runTest {
        // Given
        dao.setRows(seeded.filterNot { it.id == 3L })
        documentDao.rows.value = listOf(document("a", 2), document("b", 2))

        // When
        val result = repository().deleteCategory(CategoryId(2))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(
            listOf(CategoryEntity(1, "IDENTITY", null, 0), CategoryEntity(3, "OTHER", null, 2)),
            dao.observeAll().first(),
        )
        assertEquals(listOf(3L, 3L), documentDao.rows.value.map { it.categoryId })
    }

    @Test
    fun `given Otros no longer exists, when deleting a category without documents, then Otros is not recreated`() = runTest {
        // Given
        dao.setRows(seeded.filterNot { it.id == 3L })

        // When
        repository().deleteCategory(CategoryId(2))

        // Then
        assertEquals(listOf(CategoryEntity(1, "IDENTITY", null, 0)), dao.observeAll().first())
    }

    @Test
    fun `given an empty Otros, when deleting it, then it disappears`() = runTest {
        // Given / When
        val result = repository().deleteCategory(CategoryId(3))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(seeded.filterNot { it.id == 3L }, dao.observeAll().first())
    }

    @Test
    fun `given a missing category, when deleting it, then it fails as not found`() = runTest {
        // Given / When
        val result = repository().deleteCategory(CategoryId(99))

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
    }

    @Test
    fun `given moving the documents fails, when deleting, then a local error comes back and category and documents stay`() = runTest {
        // Given
        val id = storeOwnCategoryWithDocuments()
        documentDao.moveFailure = IOException("disk")

        // When
        val result = repository().deleteCategory(CategoryId(id))

        // Then
        assertTrue(result is Result.Failure)
        assertTrue(dao.observeAll().first().any { it.id == id })
        assertEquals(listOf(id, id, 2L), documentDao.rows.value.map { it.categoryId })
    }

    @Test
    fun `given the delete fails after moving, when retrying, then the documents are already in Otros and the retry finishes`() = runTest {
        // Given
        val id = storeOwnCategoryWithDocuments()
        val repository = repository()
        dao.deleteFailure = IOException("disk")

        // When
        val first = repository.deleteCategory(CategoryId(id))
        dao.deleteFailure = null
        val retry = repository.deleteCategory(CategoryId(id))

        // Then
        assertTrue(first is Result.Failure)
        assertEquals(Result.Success(Unit), retry)
        assertEquals(seeded, dao.observeAll().first())
        assertEquals(listOf(3L, 3L, 2L), documentDao.rows.value.map { it.categoryId })
    }

    @Test
    fun `given Otros was recreated but the move failed, when retrying, then Otros is reused and not duplicated`() = runTest {
        // Given
        dao.setRows(seeded.filterNot { it.id == 3L })
        documentDao.rows.value = listOf(document("a", 2))
        val repository = repository()
        documentDao.moveFailure = IOException("disk")

        // When
        val first = repository.deleteCategory(CategoryId(2))
        documentDao.moveFailure = null
        val retry = repository.deleteCategory(CategoryId(2))

        // Then
        assertTrue(first is Result.Failure)
        assertEquals(Result.Success(Unit), retry)
        assertEquals(listOf("IDENTITY", "OTHER"), dao.observeAll().first().map { it.predefinedKey })
        assertEquals(3L, documentDao.rows.value.single().categoryId)
    }

    @Test
    fun `given three categories, when reordering them, then they are observed in the new order with positions 0 to n minus 1`() = runTest {
        // Given
        val repository = repository()

        // When
        val result = repository.reorderCategories(listOf(CategoryId(3), CategoryId(1), CategoryId(2)))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf(3L, 1L, 2L), dao.observeAll().first().map { it.id })
        assertEquals(listOf(0, 1, 2), dao.observeAll().first().map { it.position })
    }

    @Test
    fun `given positions with gaps from deleted categories, when reordering, then the positions are compacted`() = runTest {
        // Given
        dao.setRows(listOf(CategoryEntity(1, "IDENTITY", null, 0), CategoryEntity(2, "WORK", null, 4), CategoryEntity(3, "OTHER", null, 9)))
        val repository = repository()

        // When
        repository.reorderCategories(listOf(CategoryId(2), CategoryId(1), CategoryId(3)))

        // Then
        assertEquals(listOf(0, 1, 2), dao.observeAll().first().map { it.position })
        assertEquals(listOf(2L, 1L, 3L), dao.observeAll().first().map { it.id })
    }

    @Test
    fun `given renamed and own categories, when reordering, then their name, icon and key are unchanged`() = runTest {
        // Given
        val rows = listOf(
            CategoryEntity(1, "IDENTITY", "Papeles", 0),
            CategoryEntity(2, null, "Mascotas", 1, iconKey = "PETS"),
            CategoryEntity(3, "OTHER", null, 2),
        )
        dao.setRows(rows)
        val repository = repository()

        // When
        repository.reorderCategories(listOf(CategoryId(3), CategoryId(2), CategoryId(1)))

        // Then
        val stored = dao.observeAll().first()
        assertEquals(rows.reversed().mapIndexed { index, row -> row.copy(position = index) }, stored)
    }

    @Test
    fun `given a reorder was stored, when observing categories again, then the new order is what the database holds`() = runTest {
        // Given
        val repository = repository()
        repository.reorderCategories(listOf(CategoryId(2), CategoryId(3), CategoryId(1)))

        // When
        val categories = repository.observeCategories().first()

        // Then
        assertEquals(listOf(CategoryId(2), CategoryId(3), CategoryId(1)), categories.map { it.id })
    }

    @Test
    fun `given an id list with one category missing, when reordering, then it fails with not found and nothing changes`() = runTest {
        // Given
        val repository = repository()

        // When
        val result = repository.reorderCategories(listOf(CategoryId(2), CategoryId(1)))

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
        assertEquals(seeded, dao.observeAll().first())
    }

    @Test
    fun `given an id list with an unknown category, when reordering, then it fails with not found and nothing changes`() = runTest {
        // Given
        val repository = repository()

        // When
        val result = repository.reorderCategories(listOf(CategoryId(1), CategoryId(2), CategoryId(7)))

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
        assertEquals(seeded, dao.observeAll().first())
    }

    @Test
    fun `given an id list with a repeated category, when reordering, then it fails with not found and nothing changes`() = runTest {
        // Given
        val repository = repository()

        // When
        val result = repository.reorderCategories(listOf(CategoryId(1), CategoryId(1), CategoryId(2)))

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
        assertEquals(seeded, dao.observeAll().first())
    }

    @Test
    fun `given the storage fails, when reordering, then it fails and the order is unchanged`() = runTest {
        // Given
        dao.updateFailure = IOException("disk")
        val repository = repository()

        // When
        val result = repository.reorderCategories(listOf(CategoryId(3), CategoryId(2), CategoryId(1)))

        // Then
        assertTrue(result is Result.Failure)
        assertEquals(seeded, dao.observeAll().first())
    }
}

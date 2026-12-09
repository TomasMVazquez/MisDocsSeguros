package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.SaveCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCategoryUseCaseTest {

    private val repository = FakeCategoryRepository()
    private val createCategory = CreateCategoryUseCase(repository)
    private val updateCategory = UpdateCategoryUseCase(repository)
    private val predefinedNames = listOf("Identidad", "Trabajo", "Vehículo", "Salud", "Otros")

    private suspend fun createOwn(name: String, icon: CategoryIcon = CategoryIcon.HOME): CategoryId =
        (createCategory(name, icon, predefinedNames) as Result.Success).data.id

    @Test
    fun `given an own category, when renaming it with a free name, then the new name and icon are saved`() = runTest {
        // Given
        val id = createOwn("Hogar")

        // When
        val result = updateCategory(id, "Casa", CategoryIcon.KEY, predefinedNames)

        // Then
        assertEquals(Category.Custom(id, "Casa", CategoryIcon.KEY), (result as Result.Success).data)
        assertEquals(listOf(Triple(id, "Casa", CategoryIcon.KEY)), repository.updateCalls)
    }

    @Test
    fun `given a name with surrounding spaces, when renaming, then it is saved trimmed`() = runTest {
        // Given
        val id = createOwn("Hogar")

        // When
        updateCategory(id, "  Casa  ", CategoryIcon.HOME, predefinedNames)

        // Then
        assertEquals("Casa", repository.updateCalls.single().second)
    }

    @Test
    fun `given an empty or blank name, when renaming, then it fails as blank and nothing is saved`() = runTest {
        // Given
        val id = createOwn("Hogar")

        // When
        val empty = updateCategory(id, "", CategoryIcon.HOME, predefinedNames)
        val blank = updateCategory(id, "   ", CategoryIcon.HOME, predefinedNames)

        // Then
        assertEquals(Result.Failure(SaveCategoryError.Blank), empty)
        assertEquals(Result.Failure(SaveCategoryError.Blank), blank)
        assertTrue(repository.updateCalls.isEmpty())
    }

    @Test
    fun `given another own category, when renaming to its name without case or accents, then it fails as duplicate`() = runTest {
        // Given
        createOwn("Educación", CategoryIcon.EDUCATION)
        val id = createOwn("Hogar")

        // When
        val result = updateCategory(id, "EDUCACION", CategoryIcon.HOME, predefinedNames)

        // Then
        assertEquals(Result.Failure(SaveCategoryError.Duplicate), result)
        assertTrue(repository.updateCalls.isEmpty())
    }

    @Test
    fun `given the predefined names in the current language, when renaming to «SALÚD», then it fails as duplicate`() = runTest {
        // Given
        val id = createOwn("Hogar")

        // When
        val result = updateCategory(id, "SALÚD", CategoryIcon.HOME, predefinedNames)

        // Then
        assertEquals(Result.Failure(SaveCategoryError.Duplicate), result)
    }

    @Test
    fun `given an own category, when renaming it to its own name in another case or unchanged, then it is saved`() = runTest {
        // Given
        val id = createOwn("hogar")

        // When
        val recased = updateCategory(id, "Hogar", CategoryIcon.HOME, predefinedNames)
        val unchanged = updateCategory(id, "Hogar", CategoryIcon.PETS, predefinedNames)

        // Then
        assertTrue(recased is Result.Success)
        assertTrue(unchanged is Result.Success)
    }

    @Test
    fun `given «Año» exists, when renaming another category to «Ano», then it is free because «ñ» is its own letter`() = runTest {
        // Given
        createOwn("Año")
        val id = createOwn("Hogar")

        // When
        val result = updateCategory(id, "Ano", CategoryIcon.HOME, predefinedNames)

        // Then
        assertTrue(result is Result.Success)
    }

    @Test
    fun `given a predefined category or a missing one, when renaming, then it fails as not found and nothing is saved`() = runTest {
        // Given
        val predefined = repository.categories.value.first().id

        // When
        val onPredefined = updateCategory(predefined, "Mío", CategoryIcon.HOME, predefinedNames)
        val onMissing = updateCategory(CategoryId(999), "Mío", CategoryIcon.HOME, predefinedNames)

        // Then
        assertEquals(Result.Failure(SaveCategoryError.NotFound), onPredefined)
        assertEquals(Result.Failure(SaveCategoryError.NotFound), onMissing)
        assertTrue(repository.updateCalls.isEmpty())
    }

    @Test
    fun `given the storage fails, when renaming, then the storage error comes back`() = runTest {
        // Given
        val id = createOwn("Hogar")
        repository.updateFailure = DataError.Local.DISK_FULL

        // When
        val result = updateCategory(id, "Casa", CategoryIcon.HOME, predefinedNames)

        // Then
        assertEquals(Result.Failure(SaveCategoryError.Storage(DataError.Local.DISK_FULL)), result)
    }
}

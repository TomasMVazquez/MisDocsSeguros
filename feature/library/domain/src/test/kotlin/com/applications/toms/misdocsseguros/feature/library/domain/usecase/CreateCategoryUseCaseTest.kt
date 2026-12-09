package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.CreateCategoryError
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateCategoryUseCaseTest {

    private val repository = FakeCategoryRepository()
    private val createCategory = CreateCategoryUseCase(repository)
    private val predefinedNames = listOf("Identidad", "Trabajo", "Vehículo", "Salud", "Otros")

    @Test
    fun `given a free name and an icon, when creating, then the category is saved with that icon and comes back`() = runTest {
        // Given / When
        val result = createCategory("Hogar", CategoryIcon.HOME, predefinedNames)

        // Then
        val created = (result as Result.Success).data
        assertEquals("Hogar", created.name)
        assertEquals(CategoryIcon.HOME, created.icon)
        assertEquals(listOf("Hogar" to CategoryIcon.HOME), repository.createCalls)
    }

    @Test
    fun `given a name with surrounding spaces, when creating, then it is saved trimmed`() = runTest {
        // Given / When
        createCategory("  Mascotas  ", CategoryIcon.PETS, predefinedNames)

        // Then
        assertEquals(listOf("Mascotas" to CategoryIcon.PETS), repository.createCalls)
    }

    @Test
    fun `given an empty or blank name, when creating, then it fails as blank and nothing is saved`() = runTest {
        // Given / When
        val empty = createCategory("", CategoryIcon.HOME, predefinedNames)
        val blank = createCategory("   ", CategoryIcon.HOME, predefinedNames)

        // Then
        assertEquals(Result.Failure(CreateCategoryError.Blank), empty)
        assertEquals(Result.Failure(CreateCategoryError.Blank), blank)
        assertTrue(repository.createCalls.isEmpty())
    }

    @Test
    fun `given an existing own category, when creating one that differs only in case and accents, then it fails as duplicate`() = runTest {
        // Given
        createCategory("Educación", CategoryIcon.EDUCATION, predefinedNames)

        // When
        val result = createCategory("EDUCACION", CategoryIcon.BANK, predefinedNames)

        // Then
        assertEquals(Result.Failure(CreateCategoryError.Duplicate), result)
        assertEquals(1, repository.createCalls.size)
    }

    @Test
    fun `given the predefined names in the current language, when creating «SALÚD», then it fails as duplicate`() = runTest {
        // Given / When
        val result = createCategory("SALÚD", CategoryIcon.CLINIC, predefinedNames)

        // Then
        assertEquals(Result.Failure(CreateCategoryError.Duplicate), result)
        assertTrue(repository.createCalls.isEmpty())
    }

    @Test
    fun `given the predefined names in English, when creating «health», then it fails as duplicate but «Salud» is free`() = runTest {
        // Given
        val english = listOf("Identity", "Work", "Vehicle", "Health", "Other")

        // When
        val duplicate = createCategory("health", CategoryIcon.CLINIC, english)
        val free = createCategory("Salud", CategoryIcon.CLINIC, english)

        // Then
        assertEquals(Result.Failure(CreateCategoryError.Duplicate), duplicate)
        assertTrue(free is Result.Success)
    }

    @Test
    fun `given the storage fails, when creating, then the storage error comes back`() = runTest {
        // Given
        repository.createFailure = DataError.Local.DISK_FULL

        // When
        val result = createCategory("Hogar", CategoryIcon.HOME, predefinedNames)

        // Then
        assertEquals(Result.Failure(CreateCategoryError.Storage(DataError.Local.DISK_FULL)), result)
    }

    @Test
    fun `given a created category, when observing categories, then it is listed after the predefined ones`() = runTest {
        // Given / When
        createCategory("Hogar", CategoryIcon.HOME, predefinedNames)

        // Then
        assertTrue(repository.categories.value.last() is Category.Custom)
    }
}

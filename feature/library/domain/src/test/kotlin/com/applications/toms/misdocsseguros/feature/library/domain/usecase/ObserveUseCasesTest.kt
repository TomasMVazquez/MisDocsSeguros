package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeCategoryRepository
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveUseCasesTest {

    @Test
    fun `given the repository has documents, when observing documents, then they come unchanged and in the same order`() = runTest {
        // Given
        val repository = FakeDocumentRepository()
        repository.importDocument(ImportSource("content://a"), "First", CategoryId(1))
        repository.importDocument(ImportSource("content://b"), "Second", CategoryId(1))

        // When
        val documents = ObserveDocumentsUseCase(repository)().first()

        // Then
        assertEquals(repository.documents.value, documents)
    }

    @Test
    fun `given the predefined categories, when observing categories, then they come in the predefined order`() = runTest {
        // Given
        val repository = FakeCategoryRepository()

        // When
        val categories = ObserveCategoriesUseCase(repository)().first()

        // Then
        assertEquals(
            PredefinedCategory.entries.toList(),
            categories.map { (it as Category.Predefined).type },
        )
    }
}

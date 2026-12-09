package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import kotlin.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchDocumentsByNameUseCaseTest {

    private val search = SearchDocumentsByNameUseCase()

    private fun document(name: String) = Document(
        id = DocumentId(name),
        name = name,
        categoryId = CategoryId(1),
        type = DocumentType.IMAGE,
        filePath = "documents/$name.jpg",
        createdAt = Instant.fromEpochMilliseconds(0),
    )

    private val library = listOf(
        document("DNI"),
        document("Nómina noviembre"),
        document("Carnet de conducir"),
        document("Nómina octubre"),
        document("Año nuevo"),
    )

    private fun namesFor(query: String) = search(library, query).map { it.name }

    @Test
    fun `given a name in capitals, when searching in lowercase, then it is found`() {
        // Given
        val query = "dni"

        // When
        val names = namesFor(query)

        // Then
        assertEquals(listOf("DNI"), names)
    }

    @Test
    fun `given a name with an accent, when searching without it, then it is found`() {
        // Given
        val query = "nomina"

        // When
        val names = namesFor(query)

        // Then
        assertEquals(listOf("Nómina noviembre", "Nómina octubre"), names)
    }

    @Test
    fun `given a name without accent, when searching with it and in capitals, then it is found`() {
        // Given
        val documents = listOf(document("nomina julio"))

        // When
        val names = search(documents, "NÓMINA").map { it.name }

        // Then
        assertEquals(listOf("nomina julio"), names)
    }

    @Test
    fun `given part of a name, when searching, then any document containing it is found`() {
        // Given
        val query = "nov"

        // When
        val names = namesFor(query)

        // Then
        assertEquals(listOf("Nómina noviembre"), names)
    }

    @Test
    fun `given a name with the letter ñ, when searching with n, then it is not found`() {
        // Given
        val query = "ano"

        // When
        val names = namesFor(query)

        // Then
        assertEquals(emptyList<String>(), names)
    }

    @Test
    fun `given a name with the letter ñ, when searching with ñ in capitals, then it is found`() {
        // Given
        val query = "AÑO"

        // When
        val names = namesFor(query)

        // Then
        assertEquals(listOf("Año nuevo"), names)
    }

    @Test
    fun `given an empty query, when searching, then every document is returned in the same order`() {
        // Given
        val query = ""

        // When
        val result = search(library, query)

        // Then
        assertEquals(library, result)
    }

    @Test
    fun `given a query of only spaces, when searching, then every document is returned`() {
        // Given
        val query = "   "

        // When
        val result = search(library, query)

        // Then
        assertEquals(library, result)
    }

    @Test
    fun `given spaces around the text, when searching, then they are ignored`() {
        // Given
        val query = "  dni "

        // When
        val names = namesFor(query)

        // Then
        assertEquals(listOf("DNI"), names)
    }

    @Test
    fun `given text no name contains, when searching, then nothing is returned`() {
        // Given
        val query = "pasaporte"

        // When
        val names = namesFor(query)

        // Then
        assertEquals(emptyList<String>(), names)
    }
}

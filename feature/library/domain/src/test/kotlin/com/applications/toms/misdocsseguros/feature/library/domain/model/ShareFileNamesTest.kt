package com.applications.toms.misdocsseguros.feature.library.domain.model

import kotlin.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class ShareFileNamesTest {
    private fun document(name: String, filePath: String, type: DocumentType = DocumentType.IMAGE) = Document(
        id = DocumentId(filePath),
        name = name,
        categoryId = CategoryId(1),
        type = type,
        filePath = filePath,
        createdAt = Instant.fromEpochMilliseconds(0),
    )

    @Test
    fun `given an encrypted jpg, when naming it, then the name keeps the real extension without the enc suffix`() {
        // Given
        val documents = listOf(document("DNI", "documents/a.jpg.enc"))

        // When
        val names = ShareFileNames.of(documents)

        // Then
        assertEquals(listOf("DNI.jpg"), names)
    }

    @Test
    fun `given a name that already ends with the extension, when naming it, then the extension is not repeated`() {
        // Given
        val documents = listOf(document("Contrato.PDF", "documents/a.pdf.enc", DocumentType.PDF))

        // When
        val names = ShareFileNames.of(documents)

        // Then
        assertEquals(listOf("Contrato.PDF"), names)
    }

    @Test
    fun `given characters files cannot have, when naming it, then they become underscores`() {
        // Given
        val documents = listOf(document("a/b\\c:d*e?f\"g<h>i|j", "documents/a.png.enc"))

        // When
        val names = ShareFileNames.of(documents)

        // Then
        assertEquals(listOf("a_b_c_d_e_f_g_h_i_j.png"), names)
    }

    @Test
    fun `given a blank name, when naming it, then a generic name is used`() {
        // Given
        val documents = listOf(document("   ", "documents/a.pdf.enc", DocumentType.PDF))

        // When
        val names = ShareFileNames.of(documents)

        // Then
        assertEquals(listOf("documento.pdf"), names)
    }

    @Test
    fun `given two documents with the same name, when naming them, then the second gets a numeric suffix`() {
        // Given
        val documents = listOf(
            document("DNI", "documents/a.jpg.enc"),
            document("dni", "documents/b.jpg.enc"),
            document("DNI", "documents/c.pdf.enc", DocumentType.PDF),
        )

        // When
        val names = ShareFileNames.of(documents)

        // Then
        assertEquals(listOf("DNI.jpg", "dni (2).jpg", "DNI.pdf"), names)
    }

    @Test
    fun `given a stored path without extension, when naming it, then the type decides the extension`() {
        // Given
        val documents = listOf(document("Foto", "documents/a.enc"), document("Doc", "documents/b", DocumentType.PDF))

        // When
        val names = ShareFileNames.of(documents)

        // Then
        assertEquals(listOf("Foto.jpg", "Doc.pdf"), names)
    }

    @Test
    fun `given each stored format, when asking its mime type, then it is the matching one`() {
        // Given
        val cases = mapOf(
            document("a", "x.jpg.enc") to "image/jpeg",
            document("a", "x.jpeg") to "image/jpeg",
            document("a", "x.png.enc") to "image/png",
            document("a", "x.webp.enc") to "image/webp",
            document("a", "x.heic.enc") to "image/*",
            document("a", "x.pdf.enc", DocumentType.PDF) to "application/pdf",
        )

        // When / Then
        cases.forEach { (document, expected) -> assertEquals(expected, ShareFileNames.mimeTypeOf(document)) }
    }
}

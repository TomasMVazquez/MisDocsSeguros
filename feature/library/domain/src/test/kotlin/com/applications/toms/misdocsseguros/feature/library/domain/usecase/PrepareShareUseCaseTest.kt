package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeDocumentRepository
import com.applications.toms.misdocsseguros.feature.library.domain.fake.FakeShareFileStore
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.ShareFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkColor
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrepareShareUseCaseTest {
    private val repository = FakeDocumentRepository()
    private val store = FakeShareFileStore()
    private val prepareShare = PrepareShareUseCase(repository, store)

    private fun document(id: String, name: String, ext: String, type: DocumentType = DocumentType.IMAGE) = Document(
        id = DocumentId(id),
        name = name,
        categoryId = CategoryId(1),
        type = type,
        filePath = "documents/$id.$ext.enc",
        createdAt = Instant.fromEpochMilliseconds(0),
    )

    @Test
    fun `given two documents, when preparing both, then each comes back with its name and mime type in library order`() = runTest {
        // Given
        repository.documents.value = listOf(
            document("b", "Contrato", "pdf", DocumentType.PDF),
            document("a", "DNI", "jpg"),
        )

        // When
        val result = prepareShare(setOf(DocumentId("a"), DocumentId("b")))

        // Then
        assertEquals(
            Result.Success(
                listOf(
                    ShareFile("content://share/Contrato.pdf", "Contrato.pdf", "application/pdf"),
                    ShareFile("content://share/DNI.jpg", "DNI.jpg", "image/jpeg"),
                ),
            ),
            result,
        )
    }

    @Test
    fun `given the second document fails, when preparing both, then the error is returned and the first copy is removed`() = runTest {
        // Given
        repository.documents.value = listOf(document("a", "DNI", "jpg"), document("b", "Contrato", "pdf", DocumentType.PDF))
        store.failOn = "b"

        // When
        val result = prepareShare(setOf(DocumentId("a"), DocumentId("b")))

        // Then
        assertEquals(Result.Failure(DataError.Local.DISK_FULL), result)
        assertEquals(1, store.clearCalls)
        assertTrue(store.prepared.isEmpty())
    }

    @Test
    fun `given an id that is not in the library, when preparing it, then it is not found and nothing is copied`() = runTest {
        // Given
        repository.documents.value = listOf(document("a", "DNI", "jpg"))

        // When
        val result = prepareShare(setOf(DocumentId("a"), DocumentId("gone")))

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
        assertTrue(store.prepared.isEmpty())
    }

    private val watermark = Watermark("Solo alquiler", 0.3f, 0.7f, 0.05f)

    @Test
    fun `given a watermark, when preparing two documents, then both copies carry it and keep their file names`() = runTest {
        // Given
        repository.documents.value = listOf(document("a", "Foto.png", "png"), document("b", "Contrato", "pdf", DocumentType.PDF))

        // When
        val result = prepareShare(setOf(DocumentId("a"), DocumentId("b")), watermark)

        // Then
        assertEquals(
            Result.Success(
                listOf(
                    ShareFile("content://share/marked/Foto.jpg", "Foto.jpg", "image/jpeg"),
                    ShareFile("content://share/marked/Contrato.pdf", "Contrato.pdf", "application/pdf"),
                ),
            ),
            result,
        )
        assertEquals(listOf(watermark, watermark), store.watermarked.map { it.third })
        assertTrue(store.prepared.isEmpty())
    }

    @Test
    fun `given a styled watermark with a security layer, when preparing two documents, then both copies receive the same style and layer`() = runTest {
        // Given
        repository.documents.value = listOf(document("a", "DNI", "jpg"), document("b", "Contrato", "pdf", DocumentType.PDF))
        val styled = Watermark("Solo alquiler", 0.3f, 0.7f, 0.05f, rotation = 15f, color = WatermarkColor.RED, textOpacity = 0.6f, securityLayer = 0.25f)

        // When
        prepareShare(setOf(DocumentId("a"), DocumentId("b")), styled)

        // Then
        assertEquals(listOf(styled, styled), store.watermarked.map { it.third })
    }

    @Test
    fun `given the second watermarked copy fails, when preparing both, then the error is returned and the first copy is removed`() = runTest {
        // Given
        repository.documents.value = listOf(document("a", "DNI", "jpg"), document("b", "Contrato", "pdf", DocumentType.PDF))
        store.failOn = "b"

        // When
        val result = prepareShare(setOf(DocumentId("a"), DocumentId("b")), watermark)

        // Then
        assertEquals(Result.Failure(DataError.Local.DISK_FULL), result)
        assertEquals(1, store.clearCalls)
        assertTrue(store.watermarked.isEmpty())
    }

    @Test
    fun `given the sweep, when it runs, then every shared copy is cleared`() = runTest {
        // Given
        val sweep = SweepShareFilesUseCase(store)

        // When
        sweep()

        // Then
        assertEquals(1, store.clearCalls)
    }
}

package com.applications.toms.misdocsseguros.feature.library.data.image

import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeDocumentDao
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeErrorReporter
import com.applications.toms.misdocsseguros.feature.library.data.fake.TestAppDispatchers
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.DocumentEntity
import com.applications.toms.misdocsseguros.feature.library.domain.error.ComposePdfError
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPage
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.OutputStream
import javax.crypto.KeyGenerator
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PdfDocumentComposerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val dao = FakeDocumentDao()
    private val platform = FakePdfPlatform()
    private val store = RecordingCaptureStore()
    private val cipher = FileCipher(KeyGenerator.getInstance("AES").apply { init(256) }.generateKey())

    private fun TestScope.composer(): PdfDocumentComposer {
        val dispatchers = TestAppDispatchers(StandardTestDispatcher(testScheduler))
        return PdfDocumentComposer(
            documentDao = dao,
            fileStorage = FileStorage(tempFolder.root, dispatchers, FakeErrorReporter(), cipher, tempFolder.newFolder("tmp")),
            platform = platform,
            store = store,
            dispatchers = dispatchers,
            errorReporter = FakeErrorReporter(),
        )
    }

    private suspend fun TestScope.storeImage(id: String, bytes: ByteArray, type: String = "IMAGE") {
        val path = "documents/$id.jpg.enc"
        dao.rows.value = dao.rows.value + DocumentEntity(id, id, 1, type, path, 0)
        val dispatchers = TestAppDispatchers(StandardTestDispatcher(testScheduler))
        FileStorage(tempFolder.root, dispatchers, FakeErrorReporter(), cipher, tempFolder.newFolder("tmp_$id")).write(path, bytes)
    }

    @Test
    fun `given no pages, when composing, then there are no pages and no target is created`() = runTest {
        // When
        val result = composer().compose(emptyList())

        // Then
        assertEquals(Result.Failure(ComposePdfError.NoPages), result)
        assertEquals(0, store.created)
    }

    @Test
    fun `given the scratch folder is full, when composing, then the storage error comes back and nothing is built`() = runTest {
        // Given
        store.createResult = Result.Failure(DataError.Local.DISK_FULL)

        // When
        val result = composer().compose(listOf(PdfPage.File("content://scan/1")))

        // Then
        assertEquals(Result.Failure(ComposePdfError.Storage(DataError.Local.DISK_FULL)), result)
        assertTrue(platform.builders.isEmpty())
    }

    @Test
    fun `given library images, when composing, then pages are added in order and the pdf is written to the target`() = runTest {
        // Given
        storeImage("a", byteArrayOf(1, 1))
        storeImage("b", byteArrayOf(2, 2, 2))

        // When
        val result = composer().compose(listOf(PdfPage.LibraryImage(DocumentId("b")), PdfPage.LibraryImage(DocumentId("a"))))

        // Then
        assertEquals(Result.Success(store.targetUri), result)
        val builder = platform.builders.single()
        assertArrayEquals(byteArrayOf(2, 2, 2), builder.pages[0])
        assertArrayEquals(byteArrayOf(1, 1), builder.pages[1])
        assertEquals(store.targetUri, platform.openedOutputs.single())
        assertTrue(platform.output.size() > 0)
        assertTrue(builder.closed)
        assertTrue(store.discarded.isEmpty())
    }

    @Test
    fun `given an image outside the library, when composing, then its bytes are read from the platform`() = runTest {
        // Given
        platform.external["content://scan/1"] = byteArrayOf(9)

        // When
        val result = composer().compose(listOf(PdfPage.File("content://scan/1")))

        // Then
        assertEquals(Result.Success(store.targetUri), result)
        assertArrayEquals(byteArrayOf(9), platform.builders.single().pages.single())
    }

    @Test
    fun `given an image that is gone, when composing, then the page is unreadable and the target is discarded`() = runTest {
        // When
        val result = composer().compose(listOf(PdfPage.File("content://scan/missing")))

        // Then
        assertEquals(Result.Failure(ComposePdfError.Unreadable), result)
        assertEquals(listOf(store.targetUri), store.discarded)
        assertTrue(platform.builders.single().closed)
    }

    @Test
    fun `given an id that is not in the library, when composing, then the page is unreadable`() = runTest {
        // When
        val result = composer().compose(listOf(PdfPage.LibraryImage(DocumentId("nope"))))

        // Then
        assertEquals(Result.Failure(ComposePdfError.Unreadable), result)
    }

    @Test
    fun `given a stored pdf, when composing, then it is not accepted as a page`() = runTest {
        // Given
        storeImage("doc", byteArrayOf(1), type = "PDF")

        // When
        val result = composer().compose(listOf(PdfPage.LibraryImage(DocumentId("doc"))))

        // Then
        assertEquals(Result.Failure(ComposePdfError.Unreadable), result)
        assertEquals(listOf(store.targetUri), store.discarded)
    }

    @Test
    fun `given a row whose file is missing on disk, when composing, then the error is not found and the target is discarded`() = runTest {
        // Given
        dao.rows.value = listOf(DocumentEntity("ghost", "ghost", 1, "IMAGE", "documents/ghost.jpg.enc", 0))

        // When
        val result = composer().compose(listOf(PdfPage.LibraryImage(DocumentId("ghost"))))

        // Then
        assertEquals(Result.Failure(ComposePdfError.Storage(DataError.Local.NOT_FOUND)), result)
        assertEquals(listOf(store.targetUri), store.discarded)
    }

    @Test
    fun `given the database fails, when composing, then the storage error comes back`() = runTest {
        // Given
        val failing = object : com.applications.toms.misdocsseguros.feature.library.data.local.dao.DocumentDao by dao {
            override suspend fun findById(id: String): DocumentEntity? = throw IOException("disk")
        }
        val dispatchers = TestAppDispatchers(StandardTestDispatcher(testScheduler))
        val composer = PdfDocumentComposer(
            failing,
            FileStorage(tempFolder.root, dispatchers, FakeErrorReporter(), cipher, tempFolder.newFolder("tmp")),
            platform,
            store,
            dispatchers,
            FakeErrorReporter(),
        )

        // When
        val result = composer.compose(listOf(PdfPage.LibraryImage(DocumentId("a"))))

        // Then
        assertEquals(Result.Failure(ComposePdfError.Storage(DataError.Local.UNKNOWN)), result)
    }

    @Test
    fun `given bytes that are not an image, when composing, then the page is unreadable and the target is discarded`() = runTest {
        // Given
        platform.external["content://scan/1"] = byteArrayOf(0)
        platform.acceptPages = false

        // When
        val result = composer().compose(listOf(PdfPage.File("content://scan/1")))

        // Then
        assertEquals(Result.Failure(ComposePdfError.Unreadable), result)
        assertEquals(listOf(store.targetUri), store.discarded)
    }

    @Test
    fun `given the phone runs out of memory on a page, when composing, then it reports it and discards the target`() = runTest {
        // Given
        platform.external["content://scan/1"] = byteArrayOf(1)
        platform.pageFailure = OutOfMemoryError()

        // When
        val result = composer().compose(listOf(PdfPage.File("content://scan/1")))

        // Then
        assertEquals(Result.Failure(ComposePdfError.OutOfMemory), result)
        assertEquals(listOf(store.targetUri), store.discarded)
        assertTrue(platform.builders.single().closed)
    }

    @Test
    fun `given the target can't be opened, when composing, then a storage error comes back and the target is discarded`() = runTest {
        // Given
        platform.external["content://scan/1"] = byteArrayOf(1)
        platform.canOpenOutput = false

        // When
        val result = composer().compose(listOf(PdfPage.File("content://scan/1")))

        // Then
        assertEquals(Result.Failure(ComposePdfError.Storage(DataError.Local.UNKNOWN)), result)
        assertEquals(listOf(store.targetUri), store.discarded)
    }
}

private class FakePdfPlatform : PdfPlatform {
    val external = mutableMapOf<String, ByteArray>()
    val builders = mutableListOf<FakeBuilder>()
    val openedOutputs = mutableListOf<String>()
    val output = ByteArrayOutputStream()
    var acceptPages = true
    var pageFailure: Throwable? = null
    var canOpenOutput = true

    override fun newBuilder(): PdfPageBuilder = FakeBuilder().also { builders += it }

    override fun readExternalImage(uri: String): ByteArray? = external[uri]

    override fun openOutput(uri: String): OutputStream? {
        openedOutputs += uri
        return if (canOpenOutput) output else null
    }

    inner class FakeBuilder : PdfPageBuilder {
        val pages = mutableListOf<ByteArray>()
        var closed = false

        override fun addPage(imageBytes: ByteArray): Boolean {
            pageFailure?.let { throw it }
            if (acceptPages) pages += imageBytes
            return acceptPages
        }

        override fun writeTo(output: OutputStream) {
            output.write(PDF_MAGIC)
        }

        override fun close() {
            closed = true
        }
    }

    private companion object {
        val PDF_MAGIC = "%PDF".toByteArray()
    }
}

private class RecordingCaptureStore : CameraCaptureStore {
    val targetUri = "content://captures/camera/pdf_1.pdf"
    var createResult: Result<String, DataError.Local> = Result.Success(targetUri)
    var created = 0
    val discarded = mutableListOf<String>()

    override suspend fun createTarget(suffix: String): Result<String, DataError.Local> {
        created++
        return createResult
    }

    override suspend fun hasContent(uri: String): Boolean = true

    override fun discard(uri: String) {
        discarded += uri
    }

    override suspend fun discardAllExcept(keepUri: String?) = Unit
}

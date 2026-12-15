package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import javax.crypto.KeyGenerator
import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeDocumentDao
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeErrorReporter
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakePdfInspector
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeSourceReader
import com.applications.toms.misdocsseguros.feature.library.data.fake.TestAppDispatchers
import com.applications.toms.misdocsseguros.feature.library.data.local.entity.DocumentEntity
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentFile
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.error.InspectSourceError
import com.applications.toms.misdocsseguros.feature.library.domain.model.ImportSource
import com.applications.toms.misdocsseguros.feature.library.domain.model.SourceInfo
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RoomDocumentRepositoryTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val now = Instant.fromEpochMilliseconds(1_765_180_800_000)
    private val source = ImportSource("content://media/picker/0/42")
    private val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private val dao = FakeDocumentDao()
    private val reader = FakeSourceReader()
    private val pdfInspector = FakePdfInspector()

    private fun TestScope.repository(usableSpace: Long = Long.MAX_VALUE): RoomDocumentRepository {
        val dispatchers = TestAppDispatchers(StandardTestDispatcher(testScheduler))
        return RoomDocumentRepository(
            documentDao = dao,
            fileStorage = FileStorage(tempFolder.root, dispatchers, FakeErrorReporter(), FileCipher(key), tempFolder.newFolder("tmp")) { usableSpace },
            sourceReader = reader,
            pdfInspector = pdfInspector,
            idGenerator = { "abc" },
            clock = object : Clock {
                override fun now(): Instant = now
            },
            dispatchers = dispatchers,
            errorReporter = FakeErrorReporter(),
        )
    }

    private fun decrypted(file: File): ByteArray =
        ByteArrayOutputStream().also { out -> file.inputStream().use { FileCipher(key).decrypt(it, out) } }.toByteArray()

    private fun storedFiles(): List<String> =
        tempFolder.root.walkTopDown().filter { it.isFile }.map { it.relativeTo(tempFolder.root).path }.toList()

    @Test
    fun `given enough space, when importing a photo, then the file is copied and the row is saved`() = runTest {
        // Given
        val repository = repository()

        // When
        val result = repository.importDocument(source, "DNI", CategoryId(1))

        // Then
        val expected = Document(DocumentId("abc"), "DNI", CategoryId(1), DocumentType.IMAGE, "documents/abc.jpg.enc", now)
        assertEquals(Result.Success(expected), result)
        assertEquals(listOf("documents" + File.separator + "abc.jpg.enc"), storedFiles())
        assertArrayEquals(reader.bytes, decrypted(File(tempFolder.root, "documents/abc.jpg.enc")))
        assertEquals(
            DocumentEntity("abc", "DNI", 1, "IMAGE", "documents/abc.jpg.enc", now.toEpochMilliseconds()),
            dao.rows.value.single(),
        )
    }

    @Test
    fun `given less free space than the photo plus margin, when importing, then DISK_FULL and nothing is written`() = runTest {
        // Given
        val repository = repository(usableSpace = 1_050)

        // When
        val result = repository.importDocument(source, "DNI", CategoryId(1))

        // Then
        assertEquals(Result.Failure(DataError.Local.DISK_FULL), result)
        assertTrue(storedFiles().isEmpty())
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `given the photo can no longer be read, when importing, then NOT_FOUND and nothing is left behind`() = runTest {
        // Given
        reader.openFailure = FileNotFoundException()
        val repository = repository()

        // When
        val result = repository.importDocument(source, "DNI", CategoryId(1))

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
        assertTrue(storedFiles().isEmpty())
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `given saving the row fails, when importing, then the copied file is removed`() = runTest {
        // Given
        dao.insertFailure = IllegalStateException("db closed")
        val repository = repository()

        // When
        val result = repository.importDocument(source, "DNI", CategoryId(1))

        // Then
        assertEquals(Result.Failure(DataError.Local.UNKNOWN), result)
        assertTrue(storedFiles().isEmpty())
    }

    @Test
    fun `given an unknown size, when importing, then the space check is skipped and the photo is saved`() = runTest {
        // Given
        reader.size = null
        val repository = repository(usableSpace = 0)

        // When
        val result = repository.importDocument(source, "DNI", CategoryId(1))

        // Then
        assertTrue(result is Result.Success)
    }

    @Test
    fun `given an unknown MIME type, when importing, then the file gets the generic extension`() = runTest {
        // Given
        reader.mimeType = null
        val repository = repository()

        // When
        val result = repository.importDocument(source, "DNI", CategoryId(1))

        // Then
        assertEquals("documents/abc.img.enc", (result as Result.Success).data.filePath)
    }

    @Test
    fun `given saved rows, when observing documents, then they are mapped in the DAO order`() = runTest {
        // Given
        dao.rows.value = listOf(
            DocumentEntity("b", "Second", 2, "IMAGE", "documents/b.png", 2_000),
            DocumentEntity("a", "First", 1, "IMAGE", "documents/a.jpg", 1_000),
        )

        // When
        val documents = repository().observeDocuments().first()

        // Then
        assertEquals(listOf(DocumentId("b"), DocumentId("a")), documents.map { it.id })
        assertEquals(Instant.fromEpochMilliseconds(2_000), documents.first().createdAt)
    }

    @Test
    fun `given the import is cancelled while the photo is copied, when it stops, then no file is left behind`() = runTest {
        // Given
        val repository = repository()
        lateinit var job: Job
        reader.onOpen = { job.cancel() }

        // When
        job = launch { repository.importDocument(source, "DNI", CategoryId(1)) }
        job.join()

        // Then
        assertEquals(emptyList<String>(), storedFiles())
        assertTrue(dao.rows.value.isEmpty())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `given the import is cancelled while the row is saved, when it stops, then no file is left behind`() = runTest {
        // Given
        dao.suspendInsertForever = true
        val repository = repository()
        val job = launch { repository.importDocument(source, "DNI", CategoryId(1)) }
        advanceUntilIdle()

        // When
        job.cancelAndJoin()

        // Then
        assertEquals(emptyList<String>(), storedFiles())
    }

    @Test
    fun `given the photo permission was revoked, when importing, then PERMISSION_DENIED and nothing is written`() = runTest {
        // Given
        reader.openFailure = SecurityException("Permission revoked")
        val repository = repository()

        // When
        val result = repository.importDocument(source, "DNI", CategoryId(1))

        // Then
        assertEquals(Result.Failure(DataError.Local.PERMISSION_DENIED), result)
        assertEquals(emptyList<String>(), storedFiles())
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `given no saved document with that id, when opening it, then NOT_FOUND is returned`() = runTest {
        // Given
        val repository = repository()

        // When
        val result = repository.openDocument(DocumentId("missing"))

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
    }

    @Test
    fun `given a saved row whose file is gone, when opening it, then NOT_FOUND is returned`() = runTest {
        // Given
        val repository = repository()
        dao.rows.value = listOf(DocumentEntity("abc", "DNI", 1, "IMAGE", "documents/abc.jpg.enc", now.toEpochMilliseconds()))

        // When
        val result = repository.openDocument(DocumentId("abc"))

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
    }

    @Test
    fun `given an imported photo, when opening it, then the document comes back with the absolute path of its file`() = runTest {
        // Given
        val repository = repository()
        val imported = (repository.importDocument(source, "DNI", CategoryId(1)) as Result.Success).data

        // When
        val result = repository.openDocument(DocumentId("abc"))

        // Then
        val expectedPath = File(tempFolder.root.canonicalFile, "documents/abc.jpg.enc").path
        assertEquals(Result.Success(DocumentFile(imported, expectedPath)), result)
    }

    @Test
    fun `given a PDF, when importing it, then it is saved as a PDF with its extension`() = runTest {
        // Given
        reader.mimeType = "application/pdf"
        val repository = repository()

        // When
        val result = repository.importDocument(source, "Contrato", CategoryId(5))

        // Then
        val document = (result as Result.Success).data
        assertEquals(DocumentType.PDF, document.type)
        assertEquals("documents/abc.pdf.enc", document.filePath)
        assertEquals("PDF", dao.rows.value.single().type)
    }

    @Test
    fun `given a readable PDF, when inspecting it, then it is a PDF with its file name`() = runTest {
        // Given
        reader.mimeType = "application/pdf"
        reader.displayName = "Contrato alquiler.pdf"
        val repository = repository()

        // When
        val result = repository.inspectSource(source)

        // Then
        assertEquals(Result.Success(SourceInfo(DocumentType.PDF, "Contrato alquiler.pdf")), result)
        assertEquals(listOf(source.uri), pdfInspector.checkedUris)
    }

    @Test
    fun `given a protected or damaged PDF, when inspecting it, then UnreadablePdf`() = runTest {
        // Given
        reader.mimeType = "application/pdf"
        pdfInspector.readable = false
        val repository = repository()

        // When
        val result = repository.inspectSource(source)

        // Then
        assertEquals(Result.Failure(InspectSourceError.UnreadablePdf), result)
    }

    @Test
    fun `given an image, when inspecting it, then it is an image and the PDF check is skipped`() = runTest {
        // Given
        reader.mimeType = "image/png"
        reader.displayName = "DNI.png"
        val repository = repository()

        // When
        val result = repository.inspectSource(source)

        // Then
        assertEquals(Result.Success(SourceInfo(DocumentType.IMAGE, "DNI.png")), result)
        assertTrue(pdfInspector.checkedUris.isEmpty())
    }

    @Test
    fun `given the permission to the file was lost, when inspecting it, then a PERMISSION_DENIED storage error`() = runTest {
        // Given
        reader.metadataFailure = SecurityException("Permission revoked")
        val repository = repository()

        // When
        val result = repository.inspectSource(source)

        // Then
        assertEquals(Result.Failure(InspectSourceError.Storage(DataError.Local.PERMISSION_DENIED)), result)
    }

    @Test
    fun `given the PDF can no longer be found, when inspecting it, then a NOT_FOUND storage error`() = runTest {
        // Given
        reader.mimeType = "application/pdf"
        pdfInspector.failure = FileNotFoundException()
        val repository = repository()

        // When
        val result = repository.inspectSource(source)

        // Then
        assertEquals(Result.Failure(InspectSourceError.Storage(DataError.Local.NOT_FOUND)), result)
    }

    private fun savedRow(filePath: String = "documents/abc.jpg.enc") =
        DocumentEntity("abc", "DNI", 1, "IMAGE", filePath, now.toEpochMilliseconds())

    @Test
    fun `given a saved document with its file, when deleting it, then the file and the row are removed`() = runTest {
        // Given
        val repository = repository()
        repository.importDocument(source, "DNI", CategoryId(1))

        // When
        val result = repository.deleteDocument(DocumentId("abc"))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertTrue(storedFiles().isEmpty())
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `given no saved document with that id, when deleting it, then success and nothing else is touched`() = runTest {
        // Given
        val repository = repository()
        repository.importDocument(source, "DNI", CategoryId(1))

        // When
        val result = repository.deleteDocument(DocumentId("missing"))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(listOf("documents" + File.separator + "abc.jpg.enc"), storedFiles())
        assertEquals(1, dao.rows.value.size)
    }

    @Test
    fun `given the file path escapes the storage, when deleting, then PERMISSION_DENIED and the row stays`() = runTest {
        // Given
        dao.rows.value = listOf(savedRow(filePath = "../outside.jpg"))
        val repository = repository()

        // When
        val result = repository.deleteDocument(DocumentId("abc"))

        // Then
        assertEquals(Result.Failure(DataError.Local.PERMISSION_DENIED), result)
        assertEquals(listOf(savedRow(filePath = "../outside.jpg")), dao.rows.value)
    }

    @Test
    fun `given the file can't be removed, when deleting, then the error comes back and the row stays`() = runTest {
        // Given
        dao.rows.value = listOf(savedRow())
        File(tempFolder.root, "documents/abc.jpg.enc").mkdirs()
        File(tempFolder.root, "documents/abc.jpg.enc/inside").writeBytes(byteArrayOf(1))
        val repository = repository()

        // When
        val result = repository.deleteDocument(DocumentId("abc"))

        // Then
        assertEquals(Result.Failure(DataError.Local.UNKNOWN), result)
        assertEquals(listOf(savedRow()), dao.rows.value)
    }

    @Test
    fun `given a saved row whose file is already gone, when deleting it, then success and the row is removed`() = runTest {
        // Given
        dao.rows.value = listOf(savedRow())
        val repository = repository()

        // When
        val result = repository.deleteDocument(DocumentId("abc"))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `given removing the row fails, when deleting, then the error comes back and a retry finishes the deletion`() = runTest {
        // Given
        val repository = repository()
        repository.importDocument(source, "DNI", CategoryId(1))
        dao.deleteFailure = IllegalStateException("db closed")

        // When
        val failed = repository.deleteDocument(DocumentId("abc"))
        dao.deleteFailure = null
        val retried = repository.deleteDocument(DocumentId("abc"))

        // Then
        assertEquals(Result.Failure(DataError.Local.UNKNOWN), failed)
        assertEquals(Result.Success(Unit), retried)
        assertTrue(storedFiles().isEmpty())
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun `given a partial copy left by an interrupted import, when deleting the document, then it is removed too`() = runTest {
        // Given
        dao.rows.value = listOf(savedRow())
        File(tempFolder.root, "documents").mkdirs()
        File(tempFolder.root, "documents/abc.jpg.enc").writeBytes(byteArrayOf(1))
        File(tempFolder.root, "documents/abc.jpg.enc.part").writeBytes(byteArrayOf(1))
        val repository = repository()

        // When
        val result = repository.deleteDocument(DocumentId("abc"))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertTrue(storedFiles().isEmpty())
    }

    @Test
    fun `given a saved document, when updating its name and category, then only those change and the file stays`() = runTest {
        // Given
        val repository = repository()
        repository.importDocument(source, "DNI", CategoryId(1))
        val fileBefore = storedFiles()

        // When
        val result = repository.updateDocument(DocumentId("abc"), "Pasaporte", CategoryId(2))

        // Then
        assertEquals(Result.Success(Unit), result)
        assertEquals(DocumentEntity("abc", "Pasaporte", 2, "IMAGE", "documents/abc.jpg.enc", now.toEpochMilliseconds()), dao.rows.value.single())
        assertEquals(fileBefore, storedFiles())
    }

    @Test
    fun `given no saved document with that id, when updating it, then NOT_FOUND comes back`() = runTest {
        // Given
        val repository = repository()

        // When
        val result = repository.updateDocument(DocumentId("missing"), "Pasaporte", CategoryId(2))

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
    }

    @Test
    fun `given the update fails, when updating the document, then the error comes back and the row is unchanged`() = runTest {
        // Given
        val repository = repository()
        repository.importDocument(source, "DNI", CategoryId(1))
        dao.updateFailure = IllegalStateException("db closed")

        // When
        val result = repository.updateDocument(DocumentId("abc"), "Pasaporte", CategoryId(2))

        // Then
        assertEquals(Result.Failure(DataError.Local.UNKNOWN), result)
        assertEquals("DNI", dao.rows.value.single().name)
    }
}

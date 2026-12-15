package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.Document
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentId
import com.applications.toms.misdocsseguros.feature.library.data.image.WatermarkRenderer
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeErrorReporter
import com.applications.toms.misdocsseguros.feature.library.data.fake.TestAppDispatchers
import java.io.File
import javax.crypto.KeyGenerator
import kotlin.time.Instant
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileProviderShareFileStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val bytes = ByteArray(3_000) { it.toByte() }

    private class FakeWatermarkRenderer : WatermarkRenderer {
        var failWith: DataError.Local? = null
        val sources = mutableListOf<ByteArray>()
        val calls = mutableListOf<Pair<DocumentType, Watermark>>()

        override fun render(type: DocumentType, source: File, watermark: Watermark, target: File): Result<Unit, DataError.Local> {
            calls += type to watermark
            sources += source.readBytes()
            failWith?.let { return Result.Failure(it) }
            target.writeText("marked")
            return Result.Success(Unit)
        }
    }

    private val renderer = FakeWatermarkRenderer()
    private val watermark = Watermark("Solo alquiler", 0.4f, 0.6f, 0.05f)

    private data class Setup(val storage: FileStorage, val store: FileProviderShareFileStore)

    private fun TestScope.setup(): Setup {
        val dispatchers = TestAppDispatchers(StandardTestDispatcher(testScheduler))
        val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        val storage = FileStorage(
            rootDir = tempFolder.newFolder("files"),
            dispatchers = dispatchers,
            errorReporter = FakeErrorReporter(),
            cipher = FileCipher(key),
            tempDir = tempFolder.newFolder("viewer"),
        )
        val store = FileProviderShareFileStore(
            cacheDir = tempFolder.newFolder("cache"),
            fileStorage = storage,
            dispatchers = dispatchers,
            renderer = renderer,
            uriFor = { file -> "content://test.camerafiles/share/${file.parentFile!!.name}/${file.name}" },
        )
        return Setup(storage, store)
    }

    private fun document(filePath: String) = Document(
        id = DocumentId("a"),
        name = "DNI",
        categoryId = CategoryId(1),
        type = DocumentType.IMAGE,
        filePath = filePath,
        createdAt = Instant.fromEpochMilliseconds(0),
    )

    private fun shareDir() = File(tempFolder.root, "cache/share")

    @Test
    fun `given an encrypted document, when preparing it, then a plain copy with the given name is in the share folder`() = runTest {
        // Given
        val (storage, store) = setup()
        storage.write("documents/a.jpg.enc", bytes)

        // When
        val result = store.prepare(document("documents/a.jpg.enc"), "DNI.jpg")

        // Then
        val uri = (result as Result.Success).data
        assertTrue(uri.startsWith("content://test.camerafiles/share/"))
        assertTrue(uri.endsWith("/DNI.jpg"))
        val copy = shareDir().walkTopDown().single { it.isFile }
        assertEquals("DNI.jpg", copy.name)
        assertArrayEquals(bytes, copy.readBytes())
        assertArrayEquals(bytes, (storage.read("documents/a.jpg.enc") as Result.Success).data)
    }

    @Test
    fun `given the same name prepared twice, when preparing both, then each lands in its own folder`() = runTest {
        // Given
        val (storage, store) = setup()
        storage.write("documents/a.jpg.enc", bytes)

        // When
        val first = store.prepare(document("documents/a.jpg.enc"), "DNI.jpg")
        val second = store.prepare(document("documents/a.jpg.enc"), "DNI.jpg")

        // Then
        assertTrue((first as Result.Success).data != (second as Result.Success).data)
        assertEquals(2, shareDir().walkTopDown().count { it.isFile })
    }

    @Test
    fun `given a missing file, when preparing it, then NOT_FOUND comes back and no copy is left`() = runTest {
        // Given
        val store = setup().store

        // When
        val result = store.prepare(document("documents/missing.jpg.enc"), "DNI.jpg")

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
        assertEquals(0, shareDir().walkTopDown().count { it.isFile })
    }

    @Test
    fun `given prepared copies, when clearing all, then the share folder is empty`() = runTest {
        // Given
        val (storage, store) = setup()
        storage.write("documents/a.jpg.enc", bytes)
        store.prepare(document("documents/a.jpg.enc"), "DNI.jpg")
        store.prepare(document("documents/a.jpg.enc"), "DNI.jpg")

        // When
        store.clearAll()

        // Then
        assertFalse(shareDir().exists() && shareDir().walkTopDown().any { it.isFile })
    }

    @Test
    fun `given nothing was ever shared, when clearing all, then it does nothing`() = runTest {
        // When
        setup().store.clearAll()

        // Then
        assertFalse(shareDir().exists())
    }

    private fun workDir() = File(tempFolder.root, "cache/share-work")

    @Test
    fun `given an encrypted document, when preparing it with a watermark, then the renderer gets the plain bytes and its output is the shared copy`() = runTest {
        // Given
        val (storage, store) = setup()
        storage.write("documents/a.jpg.enc", bytes)

        // When
        val result = store.prepareWatermarked(document("documents/a.jpg.enc"), "DNI.jpg", watermark)

        // Then
        val uri = (result as Result.Success).data
        assertTrue(uri.startsWith("content://test.camerafiles/share/"))
        assertTrue(uri.endsWith("/DNI.jpg"))
        assertArrayEquals(bytes, renderer.sources.single())
        assertEquals(listOf(DocumentType.IMAGE to watermark), renderer.calls)
        val copy = shareDir().walkTopDown().single { it.isFile }
        assertEquals("marked", copy.readText())
    }

    @Test
    fun `given a watermarked copy, when it is ready, then no plain copy of the document stays shared or in the work folder`() = runTest {
        // Given
        val (storage, store) = setup()
        storage.write("documents/a.jpg.enc", bytes)

        // When
        store.prepareWatermarked(document("documents/a.jpg.enc"), "DNI.jpg", watermark)

        // Then
        assertEquals(1, shareDir().walkTopDown().count { it.isFile })
        assertEquals(0, workDir().walkTopDown().count { it.isFile })
        assertArrayEquals(bytes, (storage.read("documents/a.jpg.enc") as Result.Success).data)
    }

    @Test
    fun `given the renderer fails, when preparing with a watermark, then the error comes back and nothing is left behind`() = runTest {
        // Given
        val (storage, store) = setup()
        storage.write("documents/a.jpg.enc", bytes)
        renderer.failWith = DataError.Local.DISK_FULL

        // When
        val result = store.prepareWatermarked(document("documents/a.jpg.enc"), "DNI.jpg", watermark)

        // Then
        assertEquals(Result.Failure(DataError.Local.DISK_FULL), result)
        assertEquals(0, shareDir().walkTopDown().count { it.isFile })
        assertEquals(0, workDir().walkTopDown().count { it.isFile })
    }

    @Test
    fun `given a missing file, when preparing it with a watermark, then NOT_FOUND comes back and the renderer is not called`() = runTest {
        // Given
        val store = setup().store

        // When
        val result = store.prepareWatermarked(document("documents/missing.jpg.enc"), "DNI.jpg", watermark)

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
        assertTrue(renderer.calls.isEmpty())
    }

    @Test
    fun `given watermarked copies, when clearing all, then the share folder is empty`() = runTest {
        // Given
        val (storage, store) = setup()
        storage.write("documents/a.jpg.enc", bytes)
        store.prepareWatermarked(document("documents/a.jpg.enc"), "DNI.jpg", watermark)

        // When
        store.clearAll()

        // Then
        assertFalse(shareDir().exists() && shareDir().walkTopDown().any { it.isFile })
    }
}

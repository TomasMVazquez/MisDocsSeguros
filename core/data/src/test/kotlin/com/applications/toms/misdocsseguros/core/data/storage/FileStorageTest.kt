package com.applications.toms.misdocsseguros.core.data.storage

import com.applications.toms.misdocsseguros.core.data.error.FakeErrorReporter
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import javax.crypto.KeyGenerator
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStream
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileStorageTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun TestScope.storage(usableSpace: Long = Long.MAX_VALUE): FileStorage {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val dispatchers = object : AppDispatchers {
            override val io: CoroutineDispatcher = dispatcher
            override val default: CoroutineDispatcher = dispatcher
            override val main: CoroutineDispatcher = dispatcher
        }
        val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        return FileStorage(tempFolder.root, dispatchers, FakeErrorReporter(), FileCipher(key), tempFolder.newFolder("tmp")) { usableSpace }
    }

    @Test
    fun `writes and reads back bytes in nested folders`() = runTest {
        val storage = storage()
        val bytes = byteArrayOf(1, 2, 3)
        assertEquals(Result.Success(Unit), storage.write("docs/a.bin", bytes))
        val read = storage.read("docs/a.bin")
        assertArrayEquals(bytes, (read as Result.Success).data)
    }

    @Test
    fun `reading a missing file returns NOT_FOUND`() = runTest {
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), storage().read("missing.bin"))
    }

    @Test
    fun `delete removes the file`() = runTest {
        val storage = storage()
        storage.write("a.bin", byteArrayOf(1))
        storage.delete("a.bin")
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), storage.read("a.bin"))
    }

    @Test
    fun `paths escaping the root are rejected`() = runTest {
        assertEquals(
            Result.Failure(DataError.Local.PERMISSION_DENIED),
            storage().write("../outside.bin", byteArrayOf(1)),
        )
    }

    @Test
    fun `given an input stream, when copying it, then the file is written in nested folders`() = runTest {
        // Given
        val storage = storage()
        val bytes = ByteArray(10_000) { it.toByte() }

        // When
        val result = storage.copyFrom("documents/a.jpg") { ByteArrayInputStream(bytes) }

        // Then
        assertEquals(Result.Success(Unit), result)
        assertArrayEquals(bytes, (storage.read("documents/a.jpg") as Result.Success).data)
    }

    @Test
    fun `given a stream that fails midway, when copying it, then no partial file is left`() = runTest {
        // Given
        val storage = storage()
        val failing = object : InputStream() {
            private var count = 0
            override fun read(): Int = if (count++ < 100) 1 else throw IOException("broken")
        }

        // When
        val result = storage.copyFrom("documents/a.jpg") { failing }

        // Then
        assertEquals(Result.Failure(DataError.Local.UNKNOWN), result)
        assertFalse(storage.exists("documents/a.jpg"))
    }

    @Test
    fun `given a source that cannot be opened, when copying it, then NOT_FOUND is returned`() = runTest {
        // Given
        val storage = storage()

        // When
        val result = storage.copyFrom("documents/a.jpg") { throw java.io.FileNotFoundException() }

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
        assertFalse(storage.exists("documents/a.jpg"))
    }

    @Test
    fun `given a file, when moving it, then it only exists at the new path`() = runTest {
        // Given
        val storage = storage()
        storage.write("documents/a.jpg.part", byteArrayOf(7))

        // When
        val result = storage.move("documents/a.jpg.part", "documents/a.jpg")

        // Then
        assertEquals(Result.Success(Unit), result)
        assertFalse(storage.exists("documents/a.jpg.part"))
        assertTrue(storage.exists("documents/a.jpg"))
    }

    @Test
    fun `given 100 free bytes, when asking for space, then only up to 100 bytes fit`() = runTest {
        // Given
        val storage = storage(usableSpace = 100)

        // When
        val fitsExactly = storage.hasSpaceFor(100)
        val fitsOneMore = storage.hasSpaceFor(101)

        // Then
        assertTrue(fitsExactly)
        assertFalse(fitsOneMore)
    }

    @Test
    fun `given a source whose permission was revoked, when copying it, then PERMISSION_DENIED and no file`() = runTest {
        // Given
        val storage = storage()

        // When
        val result = storage.copyFrom("documents/a.jpg") { throw SecurityException("Permission revoked") }

        // Then
        assertEquals(Result.Failure(DataError.Local.PERMISSION_DENIED), result)
        assertFalse(storage.exists("documents/a.jpg"))
    }

    @Test
    fun `given a path outside the root, when copying to it, then PERMISSION_DENIED and nothing is written`() = runTest {
        // Given
        val storage = storage()

        // When
        val result = storage.copyFrom("../escape.jpg") { ByteArrayInputStream(byteArrayOf(1)) }

        // Then
        assertEquals(Result.Failure(DataError.Local.PERMISSION_DENIED), result)
        assertFalse(java.io.File(tempFolder.root.parentFile, "escape.jpg").exists())
    }

    @Test
    fun `given a relative path, when asking for its path, then it is the absolute path under the root`() = runTest {
        // Given
        val storage = storage()

        // When
        val path = storage.pathOf("documents/a.jpg")

        // Then
        assertEquals(java.io.File(tempFolder.root.absoluteFile, "documents/a.jpg").path, path)
    }

    @Test
    fun `given a path escaping the root, when asking for its path, then there is none`() = runTest {
        // Given
        val storage = storage()

        // When
        val parent = storage.pathOf("../outside.jpg")
        val absolute = storage.pathOf("/etc/passwd")
        val root = storage.pathOf("documents/..")

        // Then
        assertEquals(null, parent)
        assertEquals(null, absolute)
        assertEquals(null, root)
    }

    @Test
    fun `given a stored file, when asking for its readable path, then a plain copy comes back and the stored bytes stay encrypted`() = runTest {
        // Given
        val storage = storage()
        storage.write("documents/a.jpg", byteArrayOf(1, 2, 3))

        // When
        val path = (storage.readablePath("documents/a.jpg") as Result.Success).data

        // Then
        assertArrayEquals(byteArrayOf(1, 2, 3), java.io.File(path).readBytes())
        assertFalse(java.io.File(tempFolder.root, "documents/a.jpg").readBytes().contentEquals(byteArrayOf(1, 2, 3)))
    }

    @Test
    fun `given a plain copy from readable path, when discarding it, then the copy is removed and the stored file stays`() = runTest {
        // Given
        val storage = storage()
        storage.write("documents/a.jpg", byteArrayOf(1))
        val copy = (storage.readablePath("documents/a.jpg") as Result.Success).data

        // When
        storage.discardTemporary(copy)
        storage.discardTemporary(java.io.File(tempFolder.root, "documents/a.jpg").path)

        // Then
        assertFalse(java.io.File(copy).exists())
        assertTrue(storage.exists("documents/a.jpg"))
    }

    @Test
    fun `given a missing file or a folder, when asking for its readable path, then NOT_FOUND is returned`() = runTest {
        // Given
        val storage = storage()
        storage.write("documents/a.jpg", byteArrayOf(1))

        // When
        val missing = storage.readablePath("documents/missing.jpg")
        val folder = storage.readablePath("documents")

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), missing)
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), folder)
    }

    @Test
    fun `given a path escaping the root, when asking for its readable path, then PERMISSION_DENIED is returned`() = runTest {
        // Given
        val storage = storage()

        // When
        val result = storage.readablePath("../outside.jpg")

        // Then
        assertEquals(Result.Failure(DataError.Local.PERMISSION_DENIED), result)
    }

    @Test
    fun `given a path the file system cannot represent, when asking for its path, then there is none instead of a crash`() = runTest {
        // Given
        val storage = storage()

        // When
        val path = storage.pathOf("documents/a\u0000.jpg")

        // Then
        assertEquals(null, path)
    }

    @Test
    fun `given a path that can't be removed, when deleting it, then UNKNOWN and it stays`() = runTest {
        // Given
        val folder = java.io.File(tempFolder.root, "documents/abc.jpg").apply { mkdirs() }
        java.io.File(folder, "inside").writeBytes(byteArrayOf(1))

        // When
        val result = storage().delete("documents/abc.jpg")

        // Then
        assertEquals(Result.Failure(DataError.Local.UNKNOWN), result)
        assertTrue(folder.exists())
    }

    @Test
    fun `given a file that does not exist, when deleting it, then success`() = runTest {
        // When
        val result = storage().delete("documents/missing.jpg")

        // Then
        assertEquals(Result.Success(Unit), result)
    }

    @Test
    fun `given an encrypted file, when decrypting it to a target, then the target holds the plain bytes`() = runTest {
        // Given
        val storage = storage()
        val bytes = ByteArray(5_000) { it.toByte() }
        storage.write("documents/a.jpg.enc", bytes)
        val target = tempFolder.newFolder("out").resolve("a.jpg")

        // When
        val result = storage.decryptTo("documents/a.jpg.enc", target)

        // Then
        assertEquals(Result.Success(Unit), result)
        assertArrayEquals(bytes, target.readBytes())
    }

    @Test
    fun `given a missing file, when decrypting it to a target, then NOT_FOUND is returned and no target is left`() = runTest {
        // Given
        val storage = storage()
        val target = tempFolder.newFolder("out").resolve("a.jpg")

        // When
        val result = storage.decryptTo("documents/missing.enc", target)

        // Then
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
        assertFalse(target.exists())
    }

    @Test
    fun `given a path outside the root, when decrypting it to a target, then it is rejected`() = runTest {
        // Given
        val target = tempFolder.newFolder("out").resolve("a.jpg")

        // When
        val result = storage().decryptTo("../outside.enc", target)

        // Then
        assertEquals(Result.Failure(DataError.Local.PERMISSION_DENIED), result)
    }
}

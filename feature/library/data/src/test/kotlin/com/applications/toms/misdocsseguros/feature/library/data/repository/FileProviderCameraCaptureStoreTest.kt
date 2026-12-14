package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeErrorReporter
import com.applications.toms.misdocsseguros.feature.library.data.fake.TestAppDispatchers
import java.io.File
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileProviderCameraCaptureStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val authority = "test.camerafiles"

    private fun TestScope.store() = FileProviderCameraCaptureStore(
        cacheDir = tempFolder.root,
        authority = authority,
        dispatchers = TestAppDispatchers(StandardTestDispatcher(testScheduler)),
        errorReporter = FakeErrorReporter(),
        uriFor = { file -> "content://$authority/camera/${file.name}" },
    )

    private fun cameraDir() = File(tempFolder.root, "camera")

    private suspend fun FileProviderCameraCaptureStore.newTarget(): String =
        (createTarget() as Result.Success).data

    private fun fileOf(uri: String) = File(cameraDir(), uri.substringAfterLast('/'))

    @Test
    fun `given an empty cache, when creating a target, then an empty jpg exists in the camera folder and its uri comes back`() = runTest {
        // Given
        val store = store()

        // When
        val uri = store.newTarget()

        // Then
        assertTrue(uri.startsWith("content://$authority/camera/photo_"))
        assertTrue(uri.endsWith(".jpg"))
        assertEquals(0L, fileOf(uri).length())
        assertTrue(fileOf(uri).isFile)
    }

    @Test
    fun `given a pdf suffix, when creating a target, then the file in the camera folder ends in pdf`() = runTest {
        // When
        val uri = (store().createTarget(".pdf") as Result.Success).data

        // Then
        assertTrue(uri.endsWith(".pdf"))
        assertTrue(fileOf(uri).isFile)
    }

    @Test
    fun `given a target the camera has not written, when asking for content, then there is none`() = runTest {
        // Given
        val store = store()
        val uri = store.newTarget()

        // When / Then
        assertFalse(store.hasContent(uri))
    }

    @Test
    fun `given a target the camera wrote, when asking for content, then there is some`() = runTest {
        // Given
        val store = store()
        val uri = store.newTarget()
        fileOf(uri).writeBytes(byteArrayOf(1, 2, 3))

        // When / Then
        assertTrue(store.hasContent(uri))
    }

    @Test
    fun `given a uri from another provider, when asking for content, then there is none even if a file has that name`() = runTest {
        // Given
        val store = store()
        val own = store.newTarget()
        fileOf(own).writeBytes(byteArrayOf(1))

        // When / Then
        assertFalse(store.hasContent("content://other.provider/camera/${own.substringAfterLast('/')}"))
    }

    @Test
    fun `given a captured file, when discarding its uri, then the file is gone`() = runTest {
        // Given
        val store = store()
        val uri = store.newTarget()

        // When
        store.discard(uri)

        // Then
        assertFalse(fileOf(uri).exists())
    }

    @Test
    fun `given a uri that is not ours, when discarding it, then nothing in the cache is touched`() = runTest {
        // Given
        val store = store()
        val uri = store.newTarget()

        // When
        store.discard("content://com.android.providers.media/external/images/${uri.substringAfterLast('/')}")

        // Then
        assertTrue(fileOf(uri).exists())
    }

    @Test
    fun `given several leftovers and one capture in progress, when sweeping, then only the one in progress stays`() = runTest {
        // Given
        val store = store()
        val keep = store.newTarget()
        val leftover1 = store.newTarget()
        val leftover2 = store.newTarget()

        // When
        store.discardAllExcept(keep)

        // Then
        assertTrue(fileOf(keep).exists())
        assertFalse(fileOf(leftover1).exists())
        assertFalse(fileOf(leftover2).exists())
    }

    @Test
    fun `given leftovers and no capture in progress, when sweeping, then the folder is empty`() = runTest {
        // Given
        val store = store()
        store.newTarget()
        store.newTarget()

        // When
        store.discardAllExcept(null)

        // Then
        assertEquals(0, cameraDir().listFiles()?.size ?: 0)
    }

    @Test
    fun `given no camera folder yet, when sweeping, then it finishes without error`() = runTest {
        // When
        store().discardAllExcept(null)

        // Then
        assertFalse(cameraDir().exists())
    }
}

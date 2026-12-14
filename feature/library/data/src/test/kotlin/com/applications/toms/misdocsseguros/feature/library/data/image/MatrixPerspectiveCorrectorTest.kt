package com.applications.toms.misdocsseguros.feature.library.data.image

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeErrorReporter
import com.applications.toms.misdocsseguros.feature.library.data.fake.TestAppDispatchers
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.model.Corner
import com.applications.toms.misdocsseguros.feature.library.domain.model.PixelSize
import com.applications.toms.misdocsseguros.feature.library.domain.model.Quad
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadMath
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanPage
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class MatrixPerspectiveCorrectorTest {

    private val platform = FakeScanPlatform()
    private val store = ScanCaptureStore()
    private val page = ScanPage("content://captures/camera/photo_1.jpg", QuadMath.default())

    private fun TestScope.corrector() = MatrixPerspectiveCorrector(
        platform = platform,
        store = store,
        dispatchers = TestAppDispatchers(StandardTestDispatcher(testScheduler)),
        errorReporter = FakeErrorReporter(),
    )

    @Test
    fun `given a readable photo, when correcting, then the quad is written as a rectangle and the new capture comes back`() = runTest {
        // Given
        platform.photo = FakePhoto(width = 1000, height = 2000)

        // When
        val result = corrector().correct(page)

        // Then
        assertEquals(Result.Success(store.targetUri), result)
        val photo = platform.photo!!
        assertArrayEquals(ScanGeometry.sourcePoints(page.quad, 1000, 2000), photo.source, 0.01f)
        assertEquals(QuadMath.outputSize(page.quad, 1000, 2000), photo.size)
        assertArrayEquals(ScanGeometry.destinationPoints(photo.size!!), photo.destination, 0f)
        assertEquals(store.targetUri, photo.targetUri)
        assertTrue(photo.closed)
        assertTrue(store.discarded.isEmpty())
    }

    @Test
    fun `given a quad whose rectangle would exceed the limit, when correcting, then the output is capped to 3508 px`() = runTest {
        // Given
        platform.photo = FakePhoto(width = 3000, height = 6000)

        // When
        corrector().correct(ScanPage(page.imageUri, Quad(Corner(0f, 0f), Corner(1f, 0f), Corner(1f, 1f), Corner(0f, 1f))))

        // Then
        assertEquals(PixelSize(1754, 3508), platform.photo!!.size)
    }

    @Test
    fun `given the photo can't be decoded, when correcting, then it is unreadable and the target is removed`() = runTest {
        // Given
        platform.photo = null

        // When
        val result = corrector().correct(page)

        // Then
        assertEquals(Result.Failure(ScanError.Unreadable), result)
        assertEquals(listOf(store.targetUri), store.discarded)
    }

    @Test
    fun `given the corners can't be mapped, when correcting, then it is unreadable, the photo is closed and the target removed`() = runTest {
        // Given
        platform.photo = FakePhoto(width = 1000, height = 1000).apply { mappable = false }

        // When
        val result = corrector().correct(page)

        // Then
        assertEquals(Result.Failure(ScanError.Unreadable), result)
        assertTrue(platform.photo!!.closed)
        assertEquals(listOf(store.targetUri), store.discarded)
    }

    @Test
    fun `given writing fails, when correcting, then the storage error is returned and the target removed`() = runTest {
        // Given
        platform.photo = FakePhoto(width = 1000, height = 1000).apply { failure = IOException("full") }

        // When
        val result = corrector().correct(page)

        // Then
        assertEquals(Result.Failure(ScanError.Storage(DataError.Local.UNKNOWN)), result)
        assertTrue(platform.photo!!.closed)
        assertEquals(listOf(store.targetUri), store.discarded)
    }

    @Test
    fun `given memory runs out, when correcting, then it reports out of memory and removes the target`() = runTest {
        // Given
        platform.photo = FakePhoto(width = 1000, height = 1000).apply { error = OutOfMemoryError() }

        // When
        val result = corrector().correct(page)

        // Then
        assertEquals(Result.Failure(ScanError.OutOfMemory), result)
        assertEquals(listOf(store.targetUri), store.discarded)
    }

    @Test
    fun `given the work is cancelled, when correcting, then the target is removed and the cancellation goes on`() = runTest {
        // Given
        platform.photo = FakePhoto(width = 1000, height = 1000).apply { failure = CancellationException("cancelled") }

        // When
        try {
            corrector().correct(page)
            fail("expected a cancellation")
        } catch (e: CancellationException) {
            // Then
            assertEquals(listOf(store.targetUri), store.discarded)
        }
    }

    @Test
    fun `given no room for a new capture, when correcting, then the storage error is returned and nothing is decoded`() = runTest {
        // Given
        store.createResult = Result.Failure(DataError.Local.DISK_FULL)

        // When
        val result = corrector().correct(page)

        // Then
        assertEquals(Result.Failure(ScanError.Storage(DataError.Local.DISK_FULL)), result)
        assertEquals(0, platform.decodes)
    }

    private class FakeScanPlatform : ScanPlatform {
        var photo: FakePhoto? = null
        var decodes = 0

        override fun decodeUpright(uri: String, maxLongSide: Int): UprightPhoto? {
            decodes++
            return photo
        }
    }

    private class FakePhoto(override val width: Int, override val height: Int) : UprightPhoto {
        var mappable = true
        var failure: Exception? = null
        var error: Error? = null
        var source: FloatArray? = null
        var destination: FloatArray? = null
        var size: PixelSize? = null
        var targetUri: String? = null
        var closed = false

        override fun writeStraightened(source: FloatArray, destination: FloatArray, size: PixelSize, targetUri: String): Boolean {
            failure?.let { throw it }
            error?.let { throw it }
            this.source = source
            this.destination = destination
            this.size = size
            this.targetUri = targetUri
            return mappable
        }

        override fun close() {
            closed = true
        }
    }

    private class ScanCaptureStore : CameraCaptureStore {
        val targetUri = "content://captures/camera/photo_2.jpg"
        var createResult: Result<String, DataError.Local> = Result.Success(targetUri)
        val discarded = mutableListOf<String>()

        override suspend fun createTarget(suffix: String): Result<String, DataError.Local> = createResult

        override suspend fun hasContent(uri: String): Boolean = true

        override fun discard(uri: String) {
            discarded += uri
        }

        override suspend fun discardAllExcept(keepUri: String?) = Unit
    }
}

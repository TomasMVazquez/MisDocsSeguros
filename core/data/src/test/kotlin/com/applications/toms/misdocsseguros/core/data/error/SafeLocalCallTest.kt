package com.applications.toms.misdocsseguros.core.data.error

import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import java.io.FileNotFoundException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeLocalCallTest {

    private val reporter = FakeErrorReporter()

    @Test
    fun `returns success with the action value`() = runTest {
        assertEquals(Result.Success(42), safeLocalCall(reporter) { 42 })
        assertTrue(reporter.tags.isEmpty())
    }

    @Test
    fun `maps IOException to UNKNOWN and reports it`() = runTest {
        val result = safeLocalCall(reporter) { throw IOException("secret.pdf") }
        assertEquals(Result.Failure(DataError.Local.UNKNOWN), result)
        assertEquals(listOf("local_io"), reporter.tags)
    }

    @Test
    fun `maps FileNotFoundException to NOT_FOUND`() = runTest {
        val result = safeLocalCall(reporter) { throw FileNotFoundException() }
        assertEquals(Result.Failure(DataError.Local.NOT_FOUND), result)
    }

    @Test
    fun `maps SecurityException to PERMISSION_DENIED`() = runTest {
        val result = safeLocalCall(reporter) { throw SecurityException() }
        assertEquals(Result.Failure(DataError.Local.PERMISSION_DENIED), result)
    }

    @Test
    fun `maps unexpected exceptions to UNKNOWN and reports them`() = runTest {
        val result = safeLocalCall(reporter) { throw IllegalStateException() }
        assertEquals(Result.Failure(DataError.Local.UNKNOWN), result)
        assertEquals(listOf("local_unknown"), reporter.tags)
    }

    @Test(expected = CancellationException::class)
    fun `rethrows CancellationException`() = runTest {
        safeLocalCall(reporter) { throw CancellationException() }
    }
}

class FakeErrorReporter : ErrorReporter {
    val tags = mutableListOf<String>()
    override fun recordNonFatal(throwable: Throwable, tag: String) {
        tags += tag
    }
}

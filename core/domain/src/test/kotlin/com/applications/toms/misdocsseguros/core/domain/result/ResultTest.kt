package com.applications.toms.misdocsseguros.core.domain.result

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultTest {

    private val success: Result<Int, DataError.Local> = Result.Success(2)
    private val failure: Result<Int, DataError.Local> = Result.Failure(DataError.Local.DISK_FULL)

    @Test
    fun `map transforms success data`() {
        assertEquals(Result.Success(4), success.map { it * 2 })
    }

    @Test
    fun `map keeps failure untouched`() {
        assertEquals(failure, failure.map { it * 2 })
    }

    @Test
    fun `mapError transforms failure error`() {
        val mapped = failure.mapError { TestError(it.name) }
        assertEquals(Result.Failure(TestError("DISK_FULL")), mapped)
    }

    @Test
    fun `mapError keeps success untouched`() {
        assertEquals(Result.Success(2), success.mapError { TestError(it.name) })
    }

    @Test
    fun `onSuccess runs only for success`() {
        var calls = 0
        success.onSuccess { calls++ }
        failure.onSuccess { calls++ }
        assertEquals(1, calls)
    }

    @Test
    fun `onFailure runs only for failure`() {
        var received: DataError.Local? = null
        success.onFailure { received = it }
        assertEquals(null, received)
        failure.onFailure { received = it }
        assertEquals(DataError.Local.DISK_FULL, received)
    }

    @Test
    fun `asEmptyResult drops data and keeps error`() {
        assertTrue(success.asEmptyResult() == Result.Success(Unit))
        assertFalse(failure.asEmptyResult() is Result.Success)
        assertEquals(Result.Failure(DataError.Local.DISK_FULL), failure.asEmptyResult())
    }

    private data class TestError(val code: String) : Error
}

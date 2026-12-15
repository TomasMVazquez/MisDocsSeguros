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
    fun `mapError transforms failure error`() {
        val mapped = failure.mapError { TestError(it.name) }
        assertEquals(Result.Failure(TestError("DISK_FULL")), mapped)
    }

    @Test
    fun `map and mapError leave the other branch untouched`() {
        assertEquals(failure, failure.map { it * 2 })
        assertEquals(success, success.mapError { TestError(it.name) })
    }

    @Test
    fun `onSuccess and onFailure run only for their own branch`() {
        var successes = 0
        var failures = 0

        listOf(success, failure).forEach { result ->
            result.onSuccess { successes++ }.onFailure { failures++ }
        }

        assertEquals(1, successes)
        assertEquals(1, failures)
    }

    @Test
    fun `asEmptyResult drops data and keeps error`() {
        assertTrue(success.asEmptyResult() == Result.Success(Unit))
        assertFalse(failure.asEmptyResult() is Result.Success)
        assertEquals(Result.Failure(DataError.Local.DISK_FULL), failure.asEmptyResult())
    }

    private data class TestError(val code: String) : Error
}

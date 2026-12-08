package com.applications.toms.misdocsseguros.core.data.dispatchers

import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertSame
import org.junit.Test

class DefaultAppDispatchersTest {

    @Test
    fun `given default app dispatchers, when they are read, then they are the platform dispatchers`() {
        // Given
        val dispatchers = DefaultAppDispatchers()

        // When
        val io = dispatchers.io
        val default = dispatchers.default
        val main = dispatchers.main

        // Then
        assertSame(Dispatchers.IO, io)
        assertSame(Dispatchers.Default, default)
        assertSame(Dispatchers.Main, main)
    }
}

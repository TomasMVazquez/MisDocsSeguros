package com.applications.toms.misdocsseguros.core.data.storage

import com.applications.toms.misdocsseguros.core.data.error.FakeErrorReporter
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileStorageTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun TestScope.storage(): FileStorage {
        val dispatcher = StandardTestDispatcher(testScheduler)
        val dispatchers = object : AppDispatchers {
            override val io: CoroutineDispatcher = dispatcher
            override val default: CoroutineDispatcher = dispatcher
            override val main: CoroutineDispatcher = dispatcher
        }
        return FileStorage(tempFolder.root, dispatchers, FakeErrorReporter())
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
}

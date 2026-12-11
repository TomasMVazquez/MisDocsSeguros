package com.applications.toms.misdocsseguros.feature.library.data.repository

import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import javax.crypto.KeyGenerator
import com.applications.toms.misdocsseguros.core.data.storage.FileStorage
import com.applications.toms.misdocsseguros.feature.library.data.fake.FakeErrorReporter
import com.applications.toms.misdocsseguros.feature.library.data.fake.TestAppDispatchers
import java.io.File
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileStorageDocumentLocatorTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private fun locator() = FileStorageDocumentLocator(
        FileStorage(tempFolder.root, TestAppDispatchers(StandardTestDispatcher()), FakeErrorReporter(), FileCipher(KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()), tempFolder.newFolder("tmp")),
    )

    @Test
    fun `given a stored relative path, when locating it, then it is the absolute path inside the storage root`() {
        // Given
        val locator = locator()

        // When
        val path = locator.localPathOf("documents/abc.jpg")

        // Then
        assertEquals(File(tempFolder.root.absoluteFile, "documents/abc.jpg").path, path)
    }

    @Test
    fun `given a path escaping the storage root, when locating it, then there is none`() {
        // Given
        val locator = locator()

        // When
        val path = locator.localPathOf("../abc.jpg")

        // Then
        assertNull(path)
    }
}

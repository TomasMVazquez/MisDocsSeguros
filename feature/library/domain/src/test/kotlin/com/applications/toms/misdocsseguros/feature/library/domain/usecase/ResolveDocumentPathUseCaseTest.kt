package com.applications.toms.misdocsseguros.feature.library.domain.usecase

import com.applications.toms.misdocsseguros.feature.library.domain.repository.DocumentFileLocator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ResolveDocumentPathUseCaseTest {

    private val locator = object : DocumentFileLocator {
        override fun localPathOf(relativePath: String): String? =
            if (relativePath.startsWith("..")) null else "/root/$relativePath"
        override fun discardTemporary(localPath: String) = Unit
    }

    @Test
    fun `given a stored relative path, when resolving it, then the locator's absolute path comes back`() {
        // Given
        val resolve = ResolveDocumentPathUseCase(locator)

        // When
        val path = resolve("documents/abc.jpg")

        // Then
        assertEquals("/root/documents/abc.jpg", path)
    }

    @Test
    fun `given a path outside the storage root, when resolving it, then there is no path`() {
        // Given
        val resolve = ResolveDocumentPathUseCase(locator)

        // When
        val path = resolve("../secret.jpg")

        // Then
        assertNull(path)
    }
}

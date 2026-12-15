package com.applications.toms.misdocsseguros.docs

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadmePolicyTest {

    private val root = File("..").canonicalFile
    private val readme get() = File(root, "README.md").readText()

    @Test
    fun `given the modules included in settings, when the README is read, then every module is listed`() {
        // Given
        val modules = Regex("""include\(":([^"]+)"\)""")
            .findAll(File(root, "settings.gradle.kts").readText())
            .map { it.groupValues[1].replace(':', '/') }
            .filter { it != "app" }
            .toList()
        assertTrue("No modules found: wrong working directory?", modules.isNotEmpty())

        // When
        val missing = modules.filterNot { readme.contains(it) }

        // Then
        assertTrue("Modules missing from README.md: $missing", missing.isEmpty())
    }

    @Test
    fun `given the README, when it names planned modules or dropped dependencies, then it fails`() {
        // Given
        val stale = listOf("feature/lock", "feature/scanner", "feature/share", "ML Kit", "Google Play services")

        // When
        val found = stale.filter { readme.contains(it) }

        // Then
        assertTrue("README.md mentions stale items: $found", found.isEmpty())
    }
}

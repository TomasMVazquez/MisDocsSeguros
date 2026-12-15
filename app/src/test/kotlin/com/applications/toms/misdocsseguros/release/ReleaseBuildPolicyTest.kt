package com.applications.toms.misdocsseguros.release

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Test

class ReleaseBuildPolicyTest {

    @Test
    fun `given the repository files, when searching for key material, then no store or password is committed`() {
        // Given
        val tracked = listOf(
            File("../build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt"),
            File("build.gradle.kts"),
            File("../gradle.properties"),
        ).map { it.readText() }

        // When
        val hardcodedPassword = tracked.any { Regex("""(?i)storePassword\s*=\s*"[^"]+"""").containsMatchIn(it) }
        val keystoresAllowed = File("../.gitignore").readText().contains("!*.jks")

        // Then
        assertFalse(hardcodedPassword)
        assertFalse(keystoresAllowed)
    }
}

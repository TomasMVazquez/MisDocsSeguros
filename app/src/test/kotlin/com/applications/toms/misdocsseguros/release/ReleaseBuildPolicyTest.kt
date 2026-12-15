package com.applications.toms.misdocsseguros.release

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards HU-38: explicit build types, signing keys outside the repository and a single version source. */
class ReleaseBuildPolicyTest {

    private val plugin = File("../build-logic/convention/src/main/kotlin/AndroidApplicationConventionPlugin.kt").readText()
    private val appBuild = File("build.gradle.kts").readText()
    private val properties = File("../gradle.properties").readText()

    @Test
    fun `given the convention plugin, when reading build types, then debug and release are explicit`() {
        assertTrue(plugin.contains("""getByName("debug")"""))
        assertTrue(plugin.contains("isDebuggable = false"))
        assertTrue(plugin.contains("isMinifyEnabled = true"))
        assertTrue(plugin.contains("""applicationIdSuffix = ".debug""""))
        assertTrue(plugin.contains("""versionNameSuffix = "-debug""""))
    }

    @Test
    fun `given the signing config, when reading its sources, then the four upload key names come from outside the repository`() {
        listOf("UPLOAD_STORE_FILE", "UPLOAD_STORE_PASSWORD", "UPLOAD_KEY_ALIAS", "UPLOAD_KEY_PASSWORD").forEach {
            assertTrue("$it missing", plugin.contains(it))
        }
        assertTrue(plugin.contains("local.properties"))
        assertTrue(plugin.contains("skipSigning"))
    }

    @Test
    fun `given the repository files, when searching for key material, then no store or password is committed`() {
        val tracked = listOf(plugin, appBuild, properties)

        tracked.forEach { assertFalse(Regex("""(?i)storePassword\s*=\s*"[^"]+"""").containsMatchIn(it)) }
        assertFalse(File("../.gitignore").readText().contains("!*.jks"))
    }

    @Test
    fun `given the version, when reading its definition, then it lives only in gradle properties`() {
        assertTrue(properties.contains("APP_VERSION_CODE=1"))
        assertTrue(properties.contains("APP_VERSION_NAME=1.0.0"))
        assertFalse(appBuild.contains("versionCode = 1"))
        assertFalse(appBuild.contains(""""0.1.0""""))
    }
}

package com.applications.toms.misdocsseguros.privacy

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * HU-4 / ADR-0002: stability is measured with Android vitals, so no analytics, crash reporting or
 * advertising SDK may enter the build. Scans the version catalog and every Gradle script.
 */
class ThirdPartySdkPolicyTest {

    @Test
    fun `given the build files, when they are scanned, then no third-party analytics, crash or ads SDK is declared`() {
        // Given
        val root = File("..").canonicalFile
        val buildFiles = root.walkTopDown()
            .onEnter { it.name !in setOf("build", ".git", ".gradle") }
            .filter { it.isFile && (it.name.endsWith(".gradle.kts") || it.name == "libs.versions.toml") }
            .toList()
        assertTrue("No build files found: wrong working directory?", buildFiles.any { it.name == "libs.versions.toml" })

        // When
        val violations = buildFiles.flatMap { file ->
            val lines = file.readLines()
            forbiddenSdkLines(lines).map { index -> "${file.path}:${index + 1}: ${lines[index].trim()}" }
        }

        // Then
        assertTrue("Third-party SDKs are not allowed (ADR-0002, HU-4):\n${violations.joinToString("\n")}", violations.isEmpty())
    }

    @Test
    fun `given crash reporting and analytics SDKs, when they are checked, then they are flagged`() {
        // Given
        val lines = listOf(
            """firebase-crashlytics = { group = "com.google.firebase", name = "firebase-crashlytics" }""",
            """sentry = { group = "io.sentry", name = "sentry-android", version = "8.0.0" }""",
            """google-services = { id = "com.google.gms.google-services", version = "4.4.0" }""",
            """implementation("com.mixpanel.android:mixpanel-android:8.0.0")""",
        )

        // When
        val flagged = forbiddenSdkLines(lines)

        // Then
        assertEquals(listOf(0, 1, 2, 3), flagged)
    }

    @Test
    fun `given advertising SDKs, when they are checked, then they are flagged`() {
        // Given
        val lines = listOf(
            """ads = { group = "com.google.android.gms", name = "play-services-ads", version = "24.0.0" }""",
            """implementation("com.applovin:applovin-sdk:13.0.0")""",
        )

        // When
        val flagged = forbiddenSdkLines(lines)

        // Then
        assertEquals(listOf(0, 1), flagged)
    }

    @Test
    fun `given the project's own libraries, when they are checked, then none is flagged`() {
        // Given
        val lines = listOf(
            """androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }""",
            """koin-bom = { group = "io.insert-koin", name = "koin-bom", version.ref = "koinBom" }""",
            """kover = { id = "org.jetbrains.kotlinx.kover", version.ref = "kover" }""",
            """implementation(projects.core.data)""",
        )

        // When
        val flagged = forbiddenSdkLines(lines)

        // Then
        assertEquals(emptyList<Int>(), flagged)
    }

    private val forbiddenCoordinates = listOf(
        // Crash reporting and monitoring
        "com.google.firebase", "com.google.gms.google-services", "io.sentry", "com.bugsnag",
        "com.instabug", "com.microsoft.appcenter", "com.datadoghq", "com.newrelic", "io.embrace",
        // Analytics and attribution
        "play-services-analytics", "play-services-measurement", "com.appsflyer", "com.adjust",
        "io.branch", "com.mixpanel", "com.amplitude", "com.segment", "com.facebook.android",
        // Advertising
        "play-services-ads", "com.unity3d.ads", "com.applovin", "com.ironsource",
    )

    private fun forbiddenSdkLines(lines: List<String>): List<Int> =
        lines.indices.filter { index -> forbiddenCoordinates.any { it in lines[index] } }
}

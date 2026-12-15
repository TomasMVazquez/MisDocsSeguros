package com.applications.toms.misdocsseguros.privacy

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * HU-4 / ADR-0002: stability is measured with Android vitals, so no analytics, crash reporting or
 * advertising SDK may enter the build. Scans the version catalog, every Gradle script and the
 * convention plugins of build-logic.
 */
class ThirdPartySdkPolicyTest {

    @Test
    fun `given the build files, when they are scanned, then no third-party analytics, crash or ads SDK is declared`() {
        // Given
        val root = File("..").canonicalFile
        val buildFiles = root.walkTopDown()
            .onEnter { it.name !in setOf("build", ".git", ".gradle") }
            .filter { it.isFile && (it.name.endsWith(".gradle.kts") || it.name == "libs.versions.toml" || it.isConventionPlugin()) }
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

    private val forbiddenCoordinates = listOf(
        // Crash reporting and monitoring
        "com.google.firebase", "com.google.gms.google-services", "io.sentry", "com.bugsnag",
        "com.instabug", "com.microsoft.appcenter", "com.datadoghq", "com.newrelic", "io.embrace",
        "ch.acra",
        // Analytics and attribution
        "play-services-analytics", "play-services-measurement", "com.appsflyer", "com.adjust",
        "io.branch", "com.mixpanel", "com.amplitude", "com.segment", "com.facebook.android",
        "io.appmetrica", "com.yandex", "com.flurry", "com.clevertap", "com.onesignal",
        // Advertising and ad consent
        "play-services-ads", "com.google.ads.mediation", "com.google.android.ump", "com.unity3d.ads",
        "com.applovin", "com.ironsource", "com.inmobi", "com.vungle", "com.chartboost", "com.pangle",
        "com.bytedance.sdk",
    )

    private fun File.isConventionPlugin(): Boolean =
        extension == "kt" && "/build-logic/" in path.replace(File.separatorChar, '/')

    // Comments may name a forbidden SDK to warn against it; only declarations count.
    private fun forbiddenSdkLines(lines: List<String>): List<Int> =
        lines.indices.filter { index ->
            val line = lines[index].trim()
            !line.startsWith("#") && !line.startsWith("//") && forbiddenCoordinates.any { it in line }
        }
}

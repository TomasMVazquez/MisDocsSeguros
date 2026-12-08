package com.applications.toms.misdocsseguros.privacy

import java.io.File
import org.junit.Assert.assertEquals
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

    @Test
    fun `given crash reporting and analytics SDKs, when they are checked, then they are flagged`() {
        // Given
        val lines = listOf(
            """firebase-crashlytics = { group = "com.google.firebase", name = "firebase-crashlytics" }""",
            """sentry = { group = "io.sentry", name = "sentry-android", version = "8.0.0" }""",
            """google-services = { id = "com.google.gms.google-services", version = "4.4.0" }""",
            """implementation("com.mixpanel.android:mixpanel-android:8.0.0")""",
            """firebase-bom = { group = "com.google.firebase", name = "firebase-bom", version = "34.0.0" }""",
            """add("implementation", "ch.acra:acra-core:5.12.0")""",
            """implementation("io.appmetrica.analytics:analytics:7.0.0")""",
        )

        // When
        val flagged = forbiddenSdkLines(lines)

        // Then
        assertEquals(listOf(0, 1, 2, 3, 4, 5, 6), flagged)
    }

    @Test
    fun `given advertising SDKs, when they are checked, then they are flagged`() {
        // Given
        val lines = listOf(
            """ads = { group = "com.google.android.gms", name = "play-services-ads", version = "24.0.0" }""",
            """implementation("com.applovin:applovin-sdk:13.0.0")""",
            """implementation("com.google.android.gms:play-services-ads-lite:24.0.0")""",
            """implementation("com.google.ads.mediation:facebook:6.0.0")""",
            """implementation("com.google.android.ump:user-messaging-platform:3.0.0")""",
        )

        // When
        val flagged = forbiddenSdkLines(lines)

        // Then
        assertEquals(listOf(0, 1, 2, 3, 4), flagged)
    }

    @Test
    fun `given the project's own libraries, when they are checked, then none is flagged`() {
        // Given
        val lines = listOf(
            """androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }""",
            """koin-bom = { group = "io.insert-koin", name = "koin-bom", version.ref = "koinBom" }""",
            """kover = { id = "org.jetbrains.kotlinx.kover", version.ref = "kover" }""",
            """implementation(projects.core.data)""",
            "# Never add com.google.firebase or any other analytics SDK (ADR-0002)",
            "// io.sentry is forbidden too",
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

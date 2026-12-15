package com.applications.toms.misdocsseguros.manifest

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Guards the privacy decisions of ADR-0002 (no network) and ADR-0007 (no backup) in the
 * source manifest of :app, and the window theme of HU-5 (no light flash in dark mode). Gradle runs JVM unit tests with the module directory as working dir.
 */
class ManifestPolicyTest {

    private val androidNs = "http://schemas.android.com/apk/res/android"
    private val allDomains = setOf(
        "root", "file", "database", "sharedpref", "external",
        "device_root", "device_file", "device_database", "device_sharedpref",
    )

    @Test
    fun `given the manifest, when listing permissions, then INTERNET is not one of them`() {
        val permissions = parse("src/main/AndroidManifest.xml").elements("uses-permission")
            .map { it.getAttributeNS(androidNs, "name") }

        assertTrue("Unexpected permissions: $permissions", "android.permission.INTERNET" !in permissions)
    }

    @Test
    fun `given the manifest, when listing permissions, then CAMERA is the only one`() {
        // Given
        val manifest = parse("src/main/AndroidManifest.xml")

        // When
        val permissions = manifest.elements("uses-permission").map { it.getAttributeNS(androidNs, "name") }

        // Then
        assertEquals(listOf("android.permission.CAMERA"), permissions)
    }

    @Test
    fun `given phones without a camera, when installing from the store, then the camera is not required`() {
        // Given
        val manifest = parse("src/main/AndroidManifest.xml")

        // When
        val camera = manifest.elements("uses-feature")
            .single { it.getAttributeNS(androidNs, "name") == "android.hardware.camera.any" }

        // Then
        assertEquals("false", camera.getAttributeNS(androidNs, "required"))
    }

    @Test
    fun `given the camera file provider, when other apps ask for it, then it is private and shares only the camera and share folders`() {
        // Given
        val provider = parse("src/main/AndroidManifest.xml").elements("provider").single()
        val paths = parse("src/main/res/xml/camera_paths.xml")

        // When / Then
        assertEquals("androidx.core.content.FileProvider", provider.getAttributeNS(androidNs, "name"))
        assertEquals("\${applicationId}.camerafiles", provider.getAttributeNS(androidNs, "authorities"))
        assertEquals("false", provider.getAttributeNS(androidNs, "exported"))
        assertEquals("true", provider.getAttributeNS(androidNs, "grantUriPermissions"))
        val shared = paths.documentElement.childNodes.let { nodes -> (0 until nodes.length).map { nodes.item(it) }.filterIsInstance<Element>() }
        assertEquals(listOf("cache-path", "cache-path"), shared.map { it.tagName })
        assertEquals(listOf("camera/", "share/"), shared.map { it.getAttribute("path") })
    }

    @Test
    fun `given the manifest, when the launcher shows the app, then icon and round icon are the adaptive launcher icons`() {
        // Given
        val application = parse("src/main/AndroidManifest.xml").elements("application").single()

        // When / Then
        assertEquals("@mipmap/ic_launcher", application.getAttributeNS(androidNs, "icon"))
        assertEquals("@mipmap/ic_launcher_round", application.getAttributeNS(androidNs, "roundIcon"))
    }

    @Test
    fun `given the adaptive launcher icons, when reading their layers, then background foreground and monochrome are vector drawables`() {
        listOf("ic_launcher", "ic_launcher_round").forEach { name ->
            // Given
            val icon = parse("src/main/res/mipmap-anydpi/$name.xml")

            // When
            val layers = listOf("background", "foreground", "monochrome")
                .associateWith { icon.elements(it).single().getAttributeNS(androidNs, "drawable") }

            // Then
            assertEquals(
                mapOf(
                    "background" to "@drawable/ic_launcher_background",
                    "foreground" to "@drawable/ic_launcher_foreground",
                    "monochrome" to "@drawable/ic_launcher_monochrome",
                ),
                layers,
            )
            layers.values.forEach { ref ->
                val drawable = parse("../core/ui/src/main/res/drawable/${ref.substringAfter('/')}.xml").documentElement
                assertEquals(ref, "vector", drawable.tagName)
                assertEquals(ref, "108", drawable.getAttributeNS(androidNs, "viewportWidth"))
            }
        }
    }

    @Test
    fun `application disables backup and points to exclude-all rules`() {
        val application = parse("src/main/AndroidManifest.xml").elements("application").single()

        assertEquals("false", application.getAttributeNS(androidNs, "allowBackup"))
        assertEquals("@xml/data_extraction_rules", application.getAttributeNS(androidNs, "dataExtractionRules"))
        assertEquals("@xml/backup_rules", application.getAttributeNS(androidNs, "fullBackupContent"))
    }

    @Test
    fun `data extraction rules exclude every domain from cloud backup and device transfer`() {
        val rules = parse("src/main/res/xml/data_extraction_rules.xml")

        listOf("cloud-backup", "device-transfer").forEach { section ->
            val sectionElement = rules.elements(section).single()
            assertEquals(allDomains, sectionElement.excludedWholeDomains())
            assertTrue("$section must not include anything", sectionElement.childElements("include").isEmpty())
        }
    }

    @Test
    fun `full backup rules exclude every domain`() {
        val rules = parse("src/main/res/xml/backup_rules.xml").documentElement

        assertEquals(allDomains, rules.excludedWholeDomains())
        assertTrue(rules.childElements("include").isEmpty())
    }

    @Test
    fun `window theme follows the system mode with the design surface color`() {
        val application = parse("src/main/AndroidManifest.xml").elements("application").single()
        assertEquals("@style/Theme.MisDocsSeguros", application.getAttributeNS(androidNs, "theme"))

        mapOf("values" to "#FBF8F1", "values-night" to "#141512").forEach { (dir, surface) ->
            val color = parse("src/main/res/$dir/colors.xml").elements("color")
                .single { it.getAttribute("name") == "window_background" }
            assertEquals("$dir window_background", surface, color.textContent.trim())

            val style = parse("src/main/res/$dir/themes.xml").elements("style")
                .single { it.getAttribute("name") == "Theme.MisDocsSeguros" }
            val items = style.childElements("item").associate { it.getAttribute("name") to it.textContent.trim() }
            assertEquals("$dir windowBackground", "@color/window_background", items["android:windowBackground"])
        }
    }

    private fun parse(path: String): Document =
        DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder()
            .parse(File(path))

    private fun Document.elements(tag: String): List<Element> =
        getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

    private fun Element.childElements(tag: String): List<Element> =
        getElementsByTagName(tag).let { nodes -> (0 until nodes.length).map { nodes.item(it) as Element } }

    private fun Element.excludedWholeDomains(): Set<String> =
        childElements("exclude").filter { it.getAttribute("path") == "." }.map { it.getAttribute("domain") }.toSet()
}

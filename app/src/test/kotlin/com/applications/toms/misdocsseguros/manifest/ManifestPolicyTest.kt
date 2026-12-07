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
 * source manifest of :app. Gradle runs JVM unit tests with the module directory as working dir.
 */
class ManifestPolicyTest {

    private val androidNs = "http://schemas.android.com/apk/res/android"
    private val allDomains = setOf(
        "root", "file", "database", "sharedpref", "external",
        "device_root", "device_file", "device_database", "device_sharedpref",
    )

    @Test
    fun `manifest declares no INTERNET permission`() {
        val permissions = parse("src/main/AndroidManifest.xml").elements("uses-permission")
            .map { it.getAttributeNS(androidNs, "name") }

        assertTrue("Unexpected permissions: $permissions", "android.permission.INTERNET" !in permissions)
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

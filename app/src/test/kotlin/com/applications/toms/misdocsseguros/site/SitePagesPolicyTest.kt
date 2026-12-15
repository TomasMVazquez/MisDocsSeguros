package com.applications.toms.misdocsseguros.site

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * HU-39: the public pages in `site/` must tell the truth about this app (local only, no network,
 * no backup) and never reuse wording from the pet app they were modelled on. Gradle runs JVM unit
 * tests with the :app directory as working dir, so the project root is its parent.
 */
class SitePagesPolicyTest {

    private val site = File("..").canonicalFile.resolve("site")
    private val pages = listOf("privacy.html", "terms.html")
    private val contact = "mi.contacto.cliente@gmail.com"

    @Test
    fun `given the site, when listing its pages, then index privacy and terms exist`() {
        val missing = (listOf("index.html") + pages).filterNot { site.resolve(it).isFile }

        assertTrue("Missing pages: $missing", missing.isEmpty())
    }

    @Test
    fun `given each page, when reading it, then it has both languages and the contact`() {
        val problems = pages.flatMap { name ->
            val html = site.resolve(name).readText()
            listOfNotNull(
                "$name: no Spanish section".takeUnless { "lang=\"es\"" in html },
                "$name: no English section".takeUnless { "lang=\"en\"" in html },
                "$name: no contact".takeUnless { contact in html },
            )
        }

        assertTrue("Fix the pages:\n${problems.joinToString("\n")}", problems.isEmpty())
    }

    @Test
    fun `given each page, when reading it, then nothing from the pet app is left`() {
        val forbidden = listOf("mascota", "My Pet Agenda", "60 meses", "60 months", "wix")

        val problems = pages.flatMap { name ->
            val html = site.resolve(name).readText().lowercase()
            forbidden.filter { it.lowercase() in html }.map { "$name: '$it'" }
        }

        assertTrue("Wording from another app:\n${problems.joinToString("\n")}", problems.isEmpty())
    }

    @Test
    fun `given the privacy policy, when reading it, then it states the facts of this app`() {
        val html = site.resolve("privacy.html").readText()

        val missing = listOf("AES-GCM", "SQLCipher", "camera", "uninstall", "desinstal")
            .filterNot { it.lowercase() in html.lowercase() }

        assertTrue("The policy does not mention: $missing", missing.isEmpty())
    }

    @Test
    fun `given the site pages, when reading them, then none loads anything from the network`() {
        val problems = (listOf("index.html") + pages).flatMap { name ->
            Regex("""(src|href)\s*=\s*"https?://""").findAll(site.resolve(name).readText())
                .map { "$name: ${it.value}" }.toList()
        }

        assertTrue("External resources:\n${problems.joinToString("\n")}", problems.isEmpty())
    }
}

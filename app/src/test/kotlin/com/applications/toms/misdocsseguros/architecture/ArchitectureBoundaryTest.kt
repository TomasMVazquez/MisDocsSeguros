package com.applications.toms.misdocsseguros.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withAnnotationNamed
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArchitectureBoundaryTest {

    @Test
    fun `given domain packages, when imports are inspected, then no android or framework library is imported`() {
        // Given
        val domainFiles = Konsist.scopeFromProduction().files.withPackage("..domain..")

        // When / Then
        domainFiles.assertFalse { file ->
            file.hasImport { import ->
                FRAMEWORK_PREFIXES.any { prefix -> import.name.startsWith(prefix) }
            }
        }
    }

    @Test
    fun `given presentation packages, when imports are inspected, then no data layer package is imported`() {
        // Given
        val presentationFiles = Konsist.scopeFromProduction().files.withPackage("..presentation..")

        // When / Then
        presentationFiles.assertFalse { file ->
            file.hasImport { import -> import.name.contains(".data.") }
        }
    }

    @Test
    fun `given ViewModels, when constructor parameters are inspected, then no Repository is injected directly`() {
        // Given
        val viewModels = Konsist.scopeFromProduction().classes().withNameEndingWith("ViewModel")

        // When / Then
        viewModels.assertTrue { viewModel ->
            viewModel.constructors.all { constructor ->
                constructor.parameters.none { parameter -> parameter.type.name.endsWith("Repository") }
            }
        }
    }

    @Test
    fun `given feature presentation files, when their text is inspected, then no hardcoded hex Color literal exists`() {
        // Given
        val featurePresentationFiles = Konsist.scopeFromProduction().files.withPackage("..feature..presentation..")

        // When / Then
        featurePresentationFiles.assertFalse { file -> file.text.contains("Color(0x") }
    }

    @Test
    fun `given production files, when their text is inspected, then TopAppBar is only called inside AppTopBar`() {
        // Given
        val filesOutsideAppTopBar = Konsist.scopeFromProduction().files.filter { it.name != "AppTopBar" }

        // When / Then
        filesOutsideAppTopBar.assertFalse { file -> file.text.contains("TopAppBar(") }
    }

    @Test
    fun `given feature presentation composables, when their parameters are counted, then none has more than 3 data parameters or 3 or more event lambdas`() {
        // Given
        val composables = Konsist.scopeFromProduction()
            .functions()
            .withAnnotationNamed("Composable")
            .filterNot { function -> STATE_HOLDER_FACTORY.matches(function.name) }
            .filter { function -> function.resideInPackage("..feature..presentation..") }

        // When / Then
        composables.assertTrue { composable ->
            val isScreen = composable.name.endsWith("Screen")
            val parameters = composable.parameters.filterNot { parameter ->
                parameter.name == "modifier" ||
                    (isScreen && parameter.name in SCREEN_INJECTED_PARAMETERS) ||
                    parameter.text.contains("@Composable")
            }
            val eventLambdas = parameters.count { parameter -> parameter.type.isFunctionType }
            val data = parameters.size - eventLambdas
            data <= MAX_DATA_PARAMETERS && eventLambdas <= MAX_EVENT_LAMBDAS
        }
    }

    @Test
    fun `given feature, core data and app modules, when their resources are inspected, then only core ui owns drawables and texts`() {
        // Given
        val modulesOutsideCoreUi = repositoryFiles().filter { file -> !isInsideCoreUi(file) && isMainResource(file) }

        // When
        val violations = ownershipViolations(modulesOutsideCoreUi.map { it to it.readText() })

        // Then
        assertTrue("Move these resources to :core:ui:\n${violations.joinToString("\n")}", violations.isEmpty())
    }

    @Test
    fun `given resource ownership detector, when sample resources are inspected, then drawables and texts are flagged but technical resources are not`() {
        // Given
        val samples = listOf(
            File("feature/x/src/main/res/drawable/ic_a.xml") to "<vector/>",
            File("feature/x/src/main/res/drawable-night/ic_b.xml") to "<vector/>",
            File("feature/x/src/main/res/values/strings.xml") to "<resources><string name=\"a\">A</string></resources>",
            File("feature/x/src/main/res/values-es/p.xml") to "<resources><plurals name=\"a\"/></resources>",
            File("feature/x/src/main/res/values/arrays.xml") to "<resources><string-array name=\"a\"/></resources>",
            File("app/src/main/res/mipmap-hdpi/ic_launcher.xml") to "<adaptive-icon/>",
            File("app/src/main/res/xml/backup_rules.xml") to "<full-backup-content/>",
            File("app/src/main/res/values/colors.xml") to "<resources><color name=\"c\">#000</color></resources>",
            File("feature/x/src/main/res/raw/data.xml") to "<string>raw</string>",
        )

        // When
        val flagged = ownershipViolations(samples).map { it.substringBefore(" ") }

        // Then
        assertEquals(
            listOf(
                "feature/x/src/main/res/drawable/ic_a.xml",
                "feature/x/src/main/res/drawable-night/ic_b.xml",
                "feature/x/src/main/res/values/strings.xml",
                "feature/x/src/main/res/values-es/p.xml",
                "feature/x/src/main/res/values/arrays.xml",
            ),
            flagged,
        )
    }

    private fun repositoryFiles(): List<File> = File("..").canonicalFile.walkTopDown()
        .onEnter { directory -> directory.name !in IGNORED_DIRECTORIES }
        .filter { it.isFile }
        .toList()
        .also { assertTrue("No files found: wrong working directory?", it.isNotEmpty()) }

    private fun normalizedPath(file: File) = file.path.replace(File.separatorChar, '/')

    private fun isInsideCoreUi(file: File) = "core/ui/" in normalizedPath(file)

    private fun isMainResource(file: File) = "/src/main/res/" in normalizedPath(file)

    private fun ownershipViolations(resources: List<Pair<File, String>>): List<String> = resources.mapNotNull { (file, text) ->
        val path = normalizedPath(file)
        val resourceFolder = path.substringAfter("/res/").substringBefore('/')
        when {
            resourceFolder.startsWith("drawable") -> "$path (drawable)"
            resourceFolder.startsWith("values") && TEXT_TAGS.containsMatchIn(text) -> "$path (text)"
            else -> null
        }
    }

    private companion object {
        val IGNORED_DIRECTORIES = setOf("build", ".git", ".gradle", "build-logic")
        val TEXT_TAGS = Regex("<(string|plurals|string-array)\\b")
        const val MAX_DATA_PARAMETERS = 3
        const val MAX_EVENT_LAMBDAS = 2
        val SCREEN_INJECTED_PARAMETERS = setOf("screenState", "viewModel")
        val STATE_HOLDER_FACTORY = Regex("remember\\w+State")
        val FRAMEWORK_PREFIXES = listOf("android.", "androidx.", "org.koin.", "retrofit2.", "okhttp3.")
    }
}

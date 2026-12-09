package com.applications.toms.misdocsseguros.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.ext.list.withPackage
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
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

    private companion object {
        val FRAMEWORK_PREFIXES = listOf("android.", "androidx.", "org.koin.", "retrofit2.", "okhttp3.")
    }
}

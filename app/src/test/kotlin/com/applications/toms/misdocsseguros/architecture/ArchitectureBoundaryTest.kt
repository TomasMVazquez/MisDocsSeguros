package com.applications.toms.misdocsseguros.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withAnnotationNamed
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

    private companion object {
        const val MAX_DATA_PARAMETERS = 3
        const val MAX_EVENT_LAMBDAS = 2
        val SCREEN_INJECTED_PARAMETERS = setOf("screenState", "viewModel")
        val STATE_HOLDER_FACTORY = Regex("remember\\w+State")
        val FRAMEWORK_PREFIXES = listOf("android.", "androidx.", "org.koin.", "retrofit2.", "okhttp3.")
    }
}

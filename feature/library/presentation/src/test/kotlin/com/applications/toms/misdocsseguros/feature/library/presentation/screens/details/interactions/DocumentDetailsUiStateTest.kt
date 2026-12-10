package com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DocumentDetailsUiStateTest {

    private fun state(name: String?) = DocumentDetailsUiState(sourceUri = "content://x", name = name)

    @Test
    fun `given a name with text, when reading canClearName, then it is true`() {
        // Given
        val state = state("DNI")

        // When
        val canClear = state.canClearName

        // Then
        assertTrue(canClear)
    }

    @Test
    fun `given a name of only spaces, when reading canClearName, then it is true`() {
        // Given
        val state = state("   ")

        // When
        val canClear = state.canClearName

        // Then
        assertTrue(canClear)
    }

    @Test
    fun `given an empty name, when reading canClearName, then it is false`() {
        // Given
        val state = state("")

        // When
        val canClear = state.canClearName

        // Then
        assertFalse(canClear)
    }

    @Test
    fun `given no name yet, when reading canClearName, then it is false`() {
        // Given
        val state = state(null)

        // When
        val canClear = state.canClearName

        // Then
        assertFalse(canClear)
    }
}

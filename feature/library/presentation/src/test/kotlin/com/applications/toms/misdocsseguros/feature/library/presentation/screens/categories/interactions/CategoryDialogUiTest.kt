package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryDialogUiTest {

    @Test
    fun `given a name with text, when reading canClearName, then it is true`() {
        // Given
        val dialog = CategoryDialogUi(name = "Hogar")

        // When
        val canClear = dialog.canClearName

        // Then
        assertTrue(canClear)
    }

    @Test
    fun `given a name of only spaces, when reading canClearName, then it is true`() {
        // Given
        val dialog = CategoryDialogUi(editingId = 6, name = "   ")

        // When
        val canClear = dialog.canClearName

        // Then
        assertTrue(canClear)
    }

    @Test
    fun `given an empty name, when reading canClearName, then it is false`() {
        // Given
        val dialog = CategoryDialogUi()

        // When
        val canClear = dialog.canClearName

        // Then
        assertFalse(canClear)
    }
}

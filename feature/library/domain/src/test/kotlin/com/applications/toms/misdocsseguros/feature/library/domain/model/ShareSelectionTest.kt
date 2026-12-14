package com.applications.toms.misdocsseguros.feature.library.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ShareSelectionTest {
    @Test
    fun `given an unmarked id, when toggling it, then it is marked`() {
        // Given
        val selected = setOf("a")

        // When
        val result = ShareSelection.toggle(selected, "b")

        // Then
        assertEquals(setOf("a", "b"), result)
    }

    @Test
    fun `given a marked id, when toggling it, then it is unmarked`() {
        // Given
        val selected = setOf("a", "b")

        // When
        val result = ShareSelection.toggle(selected, "a")

        // Then
        assertEquals(setOf("b"), result)
    }
}

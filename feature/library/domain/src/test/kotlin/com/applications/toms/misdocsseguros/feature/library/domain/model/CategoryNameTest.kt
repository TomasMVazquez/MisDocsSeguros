package com.applications.toms.misdocsseguros.feature.library.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CategoryNameTest {

    @Test
    fun `given names that differ in case and accents, when building their keys, then the keys are equal`() {
        // Given
        val names = listOf("Salud", "SALUD", "salúd", "  Salúd  ")

        // When
        val keys = names.map(::categoryNameKey).toSet()

        // Then
        assertEquals(setOf("salud"), keys)
    }

    @Test
    fun `given two different names, when building their keys, then the keys differ`() {
        // Given / When
        val home = categoryNameKey("Hogar")
        val pets = categoryNameKey("Mascotas")

        // Then
        assertNotEquals(home, pets)
    }

    @Test
    fun `given the letter ñ, when building its key, then it is not folded into n`() {
        // Given / When
        val key = categoryNameKey("Año")

        // Then
        assertEquals("año", key)
    }
}

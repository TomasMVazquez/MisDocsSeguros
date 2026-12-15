package com.applications.toms.misdocsseguros.feature.library.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class SelectionOrderTest {

    @Test
    fun `given nothing chosen, when toggling an image, then it becomes the first`() {
        assertEquals(listOf("a"), SelectionOrder.toggle(emptyList(), "a"))
    }

    @Test
    fun `given some chosen, when toggling a new image, then it goes last`() {
        assertEquals(listOf("b", "a", "c"), SelectionOrder.toggle(listOf("b", "a"), "c"))
    }

    @Test
    fun `given a chosen image in the middle, when toggling it, then it is removed and the others keep their order`() {
        assertEquals(listOf("b", "c"), SelectionOrder.toggle(listOf("b", "a", "c"), "a"))
    }

    @Test
    fun `given an image toggled twice, when toggling again, then the order is the original`() {
        val once = SelectionOrder.toggle(listOf("a"), "b")

        assertEquals(listOf("a"), SelectionOrder.toggle(once, "b"))
    }
}

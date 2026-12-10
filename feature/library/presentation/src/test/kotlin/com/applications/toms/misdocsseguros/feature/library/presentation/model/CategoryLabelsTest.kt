package com.applications.toms.misdocsseguros.feature.library.presentation.model

import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.Category
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryIcon
import com.applications.toms.misdocsseguros.feature.library.domain.model.CategoryId
import com.applications.toms.misdocsseguros.feature.library.domain.model.PredefinedCategory
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryLabelsTest {

    @Test
    fun `given an own category, when asking for its label, then it is the name as the user wrote it`() {
        // Given
        val category = Category.Custom(CategoryId(7), "Mis Mascotas", CategoryIcon.PETS)

        // When
        val label = category.label()

        // Then
        assertEquals(UiText.DynamicString("Mis Mascotas"), label)
    }

    @Test
    fun `given a predefined category not renamed, when asking for its label, then it is its translation`() {
        // Given
        val category = Category.Predefined(CategoryId(2), PredefinedCategory.WORK)

        // When
        val label = category.label()

        // Then
        assertEquals(UiText.StringResource(R.string.category_work), label)
    }

    @Test
    fun `given a predefined category renamed, when asking for its label, then it is the name the user chose, not the translation`() {
        // Given
        val category = Category.Predefined(CategoryId(2), PredefinedCategory.WORK, renamedTo = "Empleo")

        // When
        val label = category.label()

        // Then
        assertEquals(UiText.DynamicString("Empleo"), label)
    }
}

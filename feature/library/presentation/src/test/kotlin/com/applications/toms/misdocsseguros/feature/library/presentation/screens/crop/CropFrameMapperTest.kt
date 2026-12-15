package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop

import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.mappers.toFrameUi
import org.junit.Assert.assertEquals
import org.junit.Test

class CropFrameMapperTest {

    @Test
    fun `given the full frame, when mapping it, then it announces 100 percent of both sides`() {
        // When
        val result = CropRect.FULL.toFrameUi()

        // Then
        assertEquals(CropFrameUi(0f, 0f, 1f, 1f, 100, 100), result)
    }

    @Test
    fun `given a smaller frame, when mapping it, then the sizes are rounded to whole percents`() {
        // When
        val result = CropRect(0.1f, 0.14f, 0.82f, 0.78f).toFrameUi()

        // Then
        assertEquals(CropFrameUi(0.1f, 0.14f, 0.82f, 0.78f, 72, 64), result)
    }
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark

import java.time.LocalDate
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class WatermarkDateLabelTest {

    private val date = LocalDate.of(2026, 12, 4)

    @Test
    fun `given a Spanish phone, when labelling a date, then the day comes first and the year has four digits`() {
        // When
        val label = watermarkDateLabel(date, Locale.forLanguageTag("es-AR"))

        // Then
        assertEquals("04/12/2026", label)
    }

    @Test
    fun `given an English phone in the US, when labelling a date, then the month comes first and the year has four digits`() {
        // When
        val label = watermarkDateLabel(date, Locale.US)

        // Then
        assertEquals("12/04/2026", label)
    }
}

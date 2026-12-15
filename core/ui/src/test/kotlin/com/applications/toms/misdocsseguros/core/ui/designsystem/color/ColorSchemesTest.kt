package com.applications.toms.misdocsseguros.core.ui.designsystem.color

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards WCAG AA contrast of the palette (HU-5). */
class ColorSchemesTest {

    @Test
    fun `text pairs meet WCAG AA contrast in light mode`() = LightColors.assertTextContrast()

    @Test
    fun `text pairs meet WCAG AA contrast in dark mode`() = DarkColors.assertTextContrast()

    private fun ColorScheme.assertTextContrast() {
        val surfaces = listOf(
            surface, surfaceVariant, surfaceDim, surfaceBright, surfaceContainerLowest,
            surfaceContainerLow, surfaceContainer, surfaceContainerHigh, surfaceContainerHighest,
        )
        val pairs = listOf(
            "onPrimary/primary" to (onPrimary to primary),
            "onPrimaryContainer/primaryContainer" to (onPrimaryContainer to primaryContainer),
            "onSecondary/secondary" to (onSecondary to secondary),
            "onSecondaryContainer/secondaryContainer" to (onSecondaryContainer to secondaryContainer),
            "onTertiary/tertiary" to (onTertiary to tertiary),
            "onTertiaryContainer/tertiaryContainer" to (onTertiaryContainer to tertiaryContainer),
            "onError/error" to (onError to error),
            "onErrorContainer/errorContainer" to (onErrorContainer to errorContainer),
            "onBackground/background" to (onBackground to background),
            "inverseOnSurface/inverseSurface" to (inverseOnSurface to inverseSurface),
            "primary/surface" to (primary to surface),
        ) + surfaces.flatMapIndexed { index, background ->
            listOf(
                "onSurface/surface#$index" to (onSurface to background),
                "onSurfaceVariant/surface#$index" to (onSurfaceVariant to background),
            )
        }
        pairs.forEach { (name, colors) ->
            val ratio = contrast(colors.first, colors.second)
            assertTrue("$name contrast $ratio < 4.5", ratio >= 4.5)
        }
    }

    private fun contrast(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private fun luminance(color: Color): Double {
        fun channel(c: Float): Double = if (c <= 0.04045f) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
    }
}

package com.applications.toms.misdocsseguros.core.ui.designsystem.color

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the approved palette (docs/design/design-system.md) and WCAG AA contrast (HU-5). */
class ColorSchemesTest {

    @Test
    fun `light scheme uses the approved palette`() {
        LightColors.assertRoles(
            "primary" to 0xFF3F6B50, "onPrimary" to 0xFFFFFFFF,
            "primaryContainer" to 0xFFCFE6D5, "onPrimaryContainer" to 0xFF0F2A1A,
            "secondary" to 0xFF6B5E46, "secondaryContainer" to 0xFFF1E3C8,
            "onSecondaryContainer" to 0xFF2B2210, "surface" to 0xFFFBF8F1, "background" to 0xFFFBF8F1,
            "onSurface" to 0xFF1D1C18, "surfaceVariant" to 0xFFE6E2D6, "onSurfaceVariant" to 0xFF4A473E,
            "outline" to 0xFF7A776D, "error" to 0xFFB3261E, "onError" to 0xFFFFFFFF,
        )
    }

    @Test
    fun `dark scheme uses the approved palette`() {
        DarkColors.assertRoles(
            "primary" to 0xFFA6D1B3, "onPrimary" to 0xFF0F3720,
            "primaryContainer" to 0xFF27503A, "onPrimaryContainer" to 0xFFCFE6D5,
            "secondary" to 0xFFD7C6A6, "secondaryContainer" to 0xFF4F4632,
            "onSecondaryContainer" to 0xFFF1E3C8, "surface" to 0xFF141512, "background" to 0xFF141512,
            "onSurface" to 0xFFE6E2D9, "surfaceVariant" to 0xFF45473F, "onSurfaceVariant" to 0xFFC6C4B9,
            "outline" to 0xFF908F86, "error" to 0xFFF2B8B5, "onError" to 0xFF601410,
        )
    }

    @Test
    fun `text pairs meet WCAG AA contrast in light mode`() = LightColors.assertTextContrast()

    @Test
    fun `text pairs meet WCAG AA contrast in dark mode`() = DarkColors.assertTextContrast()

    private fun ColorScheme.assertRoles(vararg expected: Pair<String, Long>) {
        val roles = roles()
        expected.forEach { (role, argb) -> assertEquals(role, Color(argb), roles.getValue(role)) }
    }

    private fun ColorScheme.roles(): Map<String, Color> = mapOf(
        "primary" to primary, "onPrimary" to onPrimary,
        "primaryContainer" to primaryContainer, "onPrimaryContainer" to onPrimaryContainer,
        "secondary" to secondary, "secondaryContainer" to secondaryContainer,
        "onSecondaryContainer" to onSecondaryContainer, "surface" to surface, "background" to background,
        "onSurface" to onSurface, "surfaceVariant" to surfaceVariant, "onSurfaceVariant" to onSurfaceVariant,
        "outline" to outline, "error" to error, "onError" to onError,
    )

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

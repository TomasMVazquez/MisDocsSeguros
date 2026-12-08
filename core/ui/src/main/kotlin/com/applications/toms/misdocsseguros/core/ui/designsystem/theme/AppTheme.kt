package com.applications.toms.misdocsseguros.core.ui.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.AppViewerColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.DarkColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.LocalAppViewerColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.LightColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.typography.AppTypography

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalAppSpacing provides AppSpacing(),
        LocalAppSizes provides AppSizes(),
        LocalAppViewerColors provides AppViewerColors(),
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

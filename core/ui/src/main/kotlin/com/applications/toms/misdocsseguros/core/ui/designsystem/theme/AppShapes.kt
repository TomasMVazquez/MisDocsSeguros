package com.applications.toms.misdocsseguros.core.ui.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// docs/design/design-system.md: small 8 dp, medium 16 dp (cards, FAB), large 24 dp (bottom sheets).
internal val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

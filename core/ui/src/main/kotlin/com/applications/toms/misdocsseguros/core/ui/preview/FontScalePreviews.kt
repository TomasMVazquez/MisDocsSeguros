package com.applications.toms.misdocsseguros.core.ui.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "0.85x Small", fontScale = 0.85f, showBackground = true)
@Preview(name = "1.0x Default", fontScale = 1.0f, showBackground = true)
@Preview(name = "1.15x Large", fontScale = 1.15f, showBackground = true)
@Preview(name = "1.5x Extra Large", fontScale = 1.5f, showBackground = true)
@Preview(name = "2.0x Maximum", fontScale = 2.0f, showBackground = true)
@Preview(
    name = "1.5x Extra Large Dark",
    fontScale = 1.5f,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
)
annotation class FontScalePreviews

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions

import androidx.compose.runtime.Immutable
import com.applications.toms.misdocsseguros.core.ui.UiText
import kotlin.time.Instant

@Immutable
data class DocumentCardUi(
    val id: String,
    val name: String,
    val categoryLabel: UiText,
    val createdAt: Instant,
    /** Absolute path resolved by :data; null shows the generic document icon. */
    val thumbnailPath: String?,
    /** Null outside selection mode. */
    val isSelected: Boolean? = null,
)

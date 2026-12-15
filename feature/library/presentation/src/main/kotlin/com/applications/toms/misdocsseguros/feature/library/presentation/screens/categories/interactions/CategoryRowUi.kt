package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import com.applications.toms.misdocsseguros.core.ui.UiText

@Immutable
data class CategoryRowUi(
    val id: Long,
    val label: UiText,
    @DrawableRes val icon: Int,
    val deleteBlockedReason: UiText? = null,
    val moveUpAvailable: Boolean = false,
    val moveDownAvailable: Boolean = false,
    val position: Int = 1,
    val count: Int = 1,
)

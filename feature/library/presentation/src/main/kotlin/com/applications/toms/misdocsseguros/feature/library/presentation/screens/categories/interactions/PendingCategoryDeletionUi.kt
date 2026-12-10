package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions

import androidx.compose.runtime.Immutable
import com.applications.toms.misdocsseguros.core.ui.UiText

/** [destinationName] is where the documents go; [recreatesDestination] when that category has to be created again first. */
@Immutable
data class PendingCategoryDeletionUi(
    val id: Long,
    val name: UiText,
    val documentCount: Int,
    val destinationName: UiText,
    val recreatesDestination: Boolean,
    val isDeleting: Boolean = false,
)

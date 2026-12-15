package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors

@Composable
internal fun ViewerFrame(
    name: String?,
    isBarVisible: Boolean,
    isPreparingShare: Boolean,
    onBack: () -> Unit,
    onShare: (() -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.viewerColors.background)) {
        content()
        if (isBarVisible) ViewerBar(name = name, isPreparingShare = isPreparingShare, onBack = onBack, onShare = onShare)
    }
}

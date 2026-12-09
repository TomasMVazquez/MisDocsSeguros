package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R

/** «Page n of N»; hidden from TalkBack because every page already announces it. */
@Composable
internal fun PageIndicator(currentPage: Int, pageCount: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(bottom = MaterialTheme.spacing.large),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Text(
            text = stringResource(R.string.viewer_page_indicator, currentPage + 1, pageCount),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.viewerColors.content,
            modifier = Modifier
                .clearAndSetSemantics {}
                .clip(MaterialTheme.shapes.extraLarge)
                .background(MaterialTheme.viewerColors.barScrim)
                .padding(horizontal = MaterialTheme.spacing.mediumSmall, vertical = MaterialTheme.spacing.extraSmall),
        )
    }
}

@PreviewLightDark
@FontScalePreviews
@Composable
private fun PageIndicatorPreview() {
    AppTheme {
        Box(modifier = Modifier.background(MaterialTheme.viewerColors.background)) {
            PageIndicator(currentPage = 11, pageCount = 24)
        }
    }
}

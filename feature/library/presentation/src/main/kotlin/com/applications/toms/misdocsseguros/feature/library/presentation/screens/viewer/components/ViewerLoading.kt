package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.applications.toms.misdocsseguros.core.ui.accessibility.accessibilityBlock
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.R

@Composable
internal fun ViewerLoading() {
    Column(
        modifier = Modifier.fillMaxSize().padding(MaterialTheme.spacing.large).accessibilityBlock(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.mediumSmall, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(color = MaterialTheme.viewerColors.content)
        Text(
            text = stringResource(R.string.viewer_loading),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.viewerColors.content,
            textAlign = TextAlign.Center,
        )
    }
}

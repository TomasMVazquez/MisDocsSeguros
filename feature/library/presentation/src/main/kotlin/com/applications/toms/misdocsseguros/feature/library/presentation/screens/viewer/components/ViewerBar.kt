package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun ViewerBar(name: String?, isPreparingShare: Boolean, onBack: () -> Unit, onShare: (() -> Unit)?) {
    val colors = MaterialTheme.viewerColors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(colors.barScrim, Color.Transparent)))
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(
                start = MaterialTheme.spacing.extraSmall,
                end = MaterialTheme.spacing.medium,
                bottom = MaterialTheme.spacing.mediumSmall,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painter = painterResource(CoreUiR.drawable.ic_arrow_back),
                contentDescription = stringResource(CoreUiR.string.action_back),
                tint = colors.content,
            )
        }
        if (name == null) {
            Spacer(Modifier.weight(1f))
        } else {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                color = colors.content,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
        }
        if (onShare != null) ShareAction(isPreparing = isPreparingShare, onShare = onShare)
    }
}

@Composable
private fun ShareAction(isPreparing: Boolean, onShare: () -> Unit) {
    val colors = MaterialTheme.viewerColors
    if (isPreparing) {
        val preparing = stringResource(CoreUiR.string.library_share_preparing)
        IconButton(onClick = {}, enabled = false) {
            CircularProgressIndicator(
                modifier = Modifier.size(MaterialTheme.spacing.large).semantics { contentDescription = preparing },
                color = colors.content,
            )
        }
    } else {
        IconButton(onClick = onShare) {
            Icon(
                painter = painterResource(CoreUiR.drawable.ic_share),
                contentDescription = stringResource(CoreUiR.string.library_share),
                tint = colors.content,
            )
        }
    }
}

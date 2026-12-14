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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

// Stays dark behind the title and icons and fades out in the extra bottom padding, so the page shows through below.
private val SCRIM_STOPS = listOf(0f to 1f, 0.7f to 0.75f, 1f to 0f)
private const val TEXT_SHADOW_BLUR = 8f
private const val ICON_HALO_ALPHA = 0.5f

@Composable
internal fun ViewerBar(name: String?, isPreparingShare: Boolean, onBack: () -> Unit, onShare: (() -> Unit)?) {
    val colors = MaterialTheme.viewerColors
    val scrimBrush = remember(colors.barScrim) {
        Brush.verticalGradient(*SCRIM_STOPS.map { (stop, factor) -> stop to colors.barScrim.copy(alpha = colors.barScrim.alpha * factor) }.toTypedArray())
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(scrimBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(
                start = MaterialTheme.spacing.extraSmall,
                end = MaterialTheme.spacing.medium,
                bottom = MaterialTheme.spacing.large,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.iconHalo()) {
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
                style = MaterialTheme.typography.titleLarge.copy(shadow = Shadow(color = colors.barScrim, blurRadius = TEXT_SHADOW_BLUR)),
                color = colors.content,
                maxLines = 1, // a11y: chore-barras-superiores, one-line title over the page; full name in Datos
                overflow = TextOverflow.Ellipsis, // a11y: chore-barras-superiores, one-line title over the page; full name in Datos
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
        IconButton(onClick = {}, enabled = false, modifier = Modifier.iconHalo()) {
            CircularProgressIndicator(
                modifier = Modifier.size(MaterialTheme.spacing.large).semantics { contentDescription = preparing },
                color = colors.content,
            )
        }
    } else {
        IconButton(onClick = onShare, modifier = Modifier.iconHalo()) {
            Icon(
                painter = painterResource(CoreUiR.drawable.ic_share),
                contentDescription = stringResource(CoreUiR.string.library_share),
                tint = colors.content,
            )
        }
    }
}

@Composable
private fun Modifier.iconHalo(): Modifier =
    background(MaterialTheme.viewerColors.barScrim.copy(alpha = ICON_HALO_ALPHA), CircleShape)

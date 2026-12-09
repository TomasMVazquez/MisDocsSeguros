package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.image.PageSize
import com.applications.toms.misdocsseguros.feature.library.presentation.image.PdfPageRenderer
import com.applications.toms.misdocsseguros.feature.library.presentation.image.pdfCallOrNull

@Composable
internal fun PdfPage(
    index: Int,
    pageCount: Int,
    pageSize: PageSize,
    name: String,
    renderer: PdfPageRenderer,
    onTap: () -> Unit,
    onRenderFailed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var widthPx by remember { mutableIntStateOf(0) }
    val currentOnTap by rememberUpdatedState(onTap)
    val currentOnRenderFailed by rememberUpdatedState(onRenderFailed)

    // Drawn only while the page is in the list's composition and dropped when it leaves (AC3).
    val bitmap by produceState<ImageBitmap?>(initialValue = null, renderer, index, widthPx) {
        if (widthPx == 0) return@produceState
        value = pdfCallOrNull(onFailed = { currentOnRenderFailed() }) { renderer.render(index, widthPx).asImageBitmap() }
    }

    val description = stringResource(R.string.viewer_page_description, index + 1, pageCount, name)
    val toggleBarLabel = stringResource(R.string.viewer_toggle_bar)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(pageSize.width.toFloat() / pageSize.height)
            .onSizeChanged { widthPx = it.width }
            .semantics {
                contentDescription = description
                // TalkBack cannot use the tap gesture, so the same toggle is offered as its click action.
                onClick(label = toggleBarLabel) { currentOnTap(); true }
            }
            .background(MaterialTheme.viewerColors.content.copy(alpha = PLACEHOLDER_ALPHA)),
    ) {
        bitmap?.let { page ->
            Image(bitmap = page, contentDescription = null, contentScale = ContentScale.FillBounds, modifier = Modifier.fillMaxSize())
        }
    }
}

private const val PLACEHOLDER_ALPHA = 0.08f

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.image.PdfPageRenderer

@Composable
internal fun PdfPages(
    name: String,
    renderer: PdfPageRenderer,
    listState: LazyListState,
    onTap: () -> Unit,
    onZoomChange: (isZoomed: Boolean) -> Unit,
    onRenderFailed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var zoomedPage by remember { mutableStateOf<Int?>(null) }
    LazyColumn(
        state = listState,
        // While a page is zoomed a one-finger drag moves that page, not the list.
        userScrollEnabled = zoomedPage == null,
        contentPadding = WindowInsets.safeDrawing.asPaddingValues(),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        modifier = modifier.fillMaxSize(),
    ) {
        itemsIndexed(renderer.pageSizes) { index, pageSize ->
            PdfPage(
                index = index,
                pageCount = renderer.pageSizes.size,
                pageSize = pageSize,
                name = name,
                renderer = renderer,
                onTap = onTap,
                onZoomChange = { isZoomed ->
                    zoomedPage = if (isZoomed) index else null
                    onZoomChange(isZoomed)
                },
                onRenderFailed = onRenderFailed,
            )
        }
    }
}

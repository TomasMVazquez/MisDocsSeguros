package com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.feature.library.presentation.image.PdfPageRenderer
import com.applications.toms.misdocsseguros.feature.library.presentation.image.pdfCallOrNull
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

@Composable
fun rememberDocumentViewerState(
    pagesListState: LazyListState = rememberLazyListState(),
    dispatchers: AppDispatchers = koinInject(),
): DocumentViewerState = remember(pagesListState, dispatchers) { DocumentViewerState(pagesListState, dispatchers) }

class DocumentViewerState(
    val pagesListState: LazyListState,
    private val dispatchers: AppDispatchers,
) {
    var pdfRenderer: PdfPageRenderer? by mutableStateOf<PdfPageRenderer?>(null)
        private set

    val currentPage: Int by derivedStateOf {
        val layout = pagesListState.layoutInfo
        currentPageIndex(
            visiblePages = layout.visibleItemsInfo.map { VisiblePage(it.index, it.offset - layout.viewportStartOffset, it.size) },
            viewportHeight = layout.viewportSize.height,
            canScrollBackward = pagesListState.canScrollBackward,
            canScrollForward = pagesListState.canScrollForward,
        )
    }

    /** Keeps the PDF at [path] open until the calling effect leaves the composition. */
    suspend fun keepPdfOpen(path: String, onOpened: (pageCount: Int) -> Unit, onFailed: () -> Unit) {
        // Opening is not cancellable, so a screen closed mid-open still gets the file closed below.
        val renderer = pdfCallOrNull(onFailed) {
            withContext(NonCancellable) { PdfPageRenderer.open(path, dispatchers.io) }
        } ?: return
        try {
            pdfRenderer = renderer
            onOpened(renderer.pageSizes.size)
            awaitCancellation()
        } finally {
            pdfRenderer = null
            renderer.close()
        }
    }
}

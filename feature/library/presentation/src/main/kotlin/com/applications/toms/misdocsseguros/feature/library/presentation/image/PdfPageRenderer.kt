package com.applications.toms.misdocsseguros.feature.library.presentation.image

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Draws the pages of one PDF on demand, so only the pages on screen take memory (HU-19, AC3). */
class PdfPageRenderer private constructor(
    private val descriptor: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
    private val dispatcher: CoroutineDispatcher,
    /** Read once on open, so the list can reserve each page's height before drawing it. */
    val pageSizes: List<PageSize>,
) {

    // PdfRenderer allows one open page at a time and must not be closed mid-render.
    private val mutex = Mutex()
    private var isClosed = false

    suspend fun render(index: Int, targetWidth: Int): Bitmap = mutex.withLock {
        // A page that left the list while it waited for the lock is not drawn at all.
        currentCoroutineContext().ensureActive()
        if (isClosed) throw CancellationException("PDF closed")
        withContext(dispatcher) {
            renderer.openPage(index).use { page ->
                val size = pdfRenderSize(page.width, page.height, targetWidth)
                val bitmap = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
                // PDF pages are transparent: paint the paper white, whatever the app theme is.
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                bitmap
            }
        }
    }

    /** Runs even when the caller is being cancelled, after any page being drawn. */
    suspend fun close() = withContext(NonCancellable) {
        mutex.withLock {
            if (isClosed) return@withLock
            isClosed = true
            withContext(dispatcher) {
                renderer.close()
                descriptor.close()
            }
        }
    }

    companion object {
        suspend fun open(path: String, dispatcher: CoroutineDispatcher): PdfPageRenderer = withContext(dispatcher) {
            val descriptor = ParcelFileDescriptor.open(File(path), ParcelFileDescriptor.MODE_READ_ONLY)
            var renderer: PdfRenderer? = null
            try {
                val opened = PdfRenderer(descriptor).also { renderer = it }
                val sizes = (0 until opened.pageCount).map { index ->
                    opened.openPage(index).use { PageSize(it.width, it.height) }
                }
                PdfPageRenderer(descriptor, opened, dispatcher, sizes)
            } catch (e: Throwable) {
                renderer?.close()
                descriptor.close()
                throw e
            }
        }
    }
}

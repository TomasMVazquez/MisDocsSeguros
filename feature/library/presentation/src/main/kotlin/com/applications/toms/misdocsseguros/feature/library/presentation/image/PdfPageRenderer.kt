package com.applications.toms.misdocsseguros.feature.library.presentation.image

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.pdfRenderSize
import java.io.Closeable
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

data class PdfPageSize(val width: Int, val height: Int)

/** Draws the pages of one PDF on demand, so only the pages on screen take memory (HU-19, AC3). */
class PdfPageRenderer private constructor(
    private val descriptor: ParcelFileDescriptor,
    private val renderer: PdfRenderer,
    private val dispatcher: CoroutineDispatcher,
    /** Read once on open, so the list can reserve each page's height before drawing it. */
    val pageSizes: List<PdfPageSize>,
) : Closeable {

    // PdfRenderer allows one open page at a time and must not be closed mid-render.
    private val lock = Any()
    private var isClosed = false

    /** A white bitmap of page [index] fitted to [targetWidth]; throws if the page cannot be drawn. */
    suspend fun render(index: Int, targetWidth: Int): Bitmap = withContext(dispatcher) {
        synchronized(lock) {
            if (isClosed) throw CancellationException("PDF closed")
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

    override fun close() {
        synchronized(lock) {
            if (isClosed) return
            isClosed = true
            renderer.close()
            descriptor.close()
        }
    }

    companion object {
        /** Throws IOException for a missing or damaged file and SecurityException for a protected one. */
        suspend fun open(path: String, dispatcher: CoroutineDispatcher): PdfPageRenderer = withContext(dispatcher) {
            val descriptor = ParcelFileDescriptor.open(File(path), ParcelFileDescriptor.MODE_READ_ONLY)
            try {
                val renderer = PdfRenderer(descriptor)
                val sizes = (0 until renderer.pageCount).map { index ->
                    renderer.openPage(index).use { PdfPageSize(it.width, it.height) }
                }
                PdfPageRenderer(descriptor, renderer, dispatcher, sizes)
            } catch (e: Throwable) {
                descriptor.close()
                throw e
            }
        }
    }
}

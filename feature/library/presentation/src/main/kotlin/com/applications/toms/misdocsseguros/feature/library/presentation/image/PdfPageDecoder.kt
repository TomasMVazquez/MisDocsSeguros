package com.applications.toms.misdocsseguros.feature.library.presentation.image

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import coil3.ImageLoader
import coil3.asImage
import coil3.decode.DecodeResult
import coil3.decode.Decoder
import coil3.fetch.SourceFetchResult
import coil3.request.Options
import coil3.size.pxOrElse
import kotlin.math.min
import kotlin.math.roundToInt

/** Renders the first page of a PDF, so cards and previews show it like any other image. */
class PdfPageDecoder(private val result: SourceFetchResult, private val options: Options) : Decoder {

    override suspend fun decode(): DecodeResult {
        // PdfRenderer needs a seekable file; Coil copies a content URI to its cache when needed.
        val file = result.source.file().toFile()
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                renderer.openPage(0).use { page ->
                    val scale = scaleFor(page.width, page.height)
                    val bitmap = Bitmap.createBitmap(
                        (page.width * scale).roundToInt().coerceAtLeast(1),
                        (page.height * scale).roundToInt().coerceAtLeast(1),
                        Bitmap.Config.ARGB_8888,
                    )
                    // PDF pages are transparent: paint the paper white, whatever the app theme is.
                    bitmap.eraseColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    DecodeResult(image = bitmap.asImage(), isSampled = scale < 1f)
                }
            }
        }
    }

    private fun scaleFor(pageWidth: Int, pageHeight: Int): Float {
        val width = options.size.width.pxOrElse { pageWidth }
        val height = options.size.height.pxOrElse { pageHeight }
        // Fit inside the requested size, capped so a huge page never allocates a huge bitmap.
        val requested = min(width.toFloat() / pageWidth, height.toFloat() / pageHeight)
        val capped = min(MAX_SIDE_PX.toFloat() / pageWidth, MAX_SIDE_PX.toFloat() / pageHeight)
        return min(requested, capped)
    }

    class Factory : Decoder.Factory {
        override fun create(result: SourceFetchResult, options: Options, imageLoader: ImageLoader): Decoder? =
            if (result.mimeType == PDF_MIME_TYPE) PdfPageDecoder(result, options) else null
    }

    private companion object {
        const val PDF_MIME_TYPE = "application/pdf"
        const val MAX_SIDE_PX = 2048
    }
}

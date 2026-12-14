package com.applications.toms.misdocsseguros.feature.library.data.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.media.ExifInterface
import android.os.ParcelFileDescriptor
import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.domain.result.DataError
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.model.DocumentType
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPageLayout
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Only instrumented tests can run these platform calls; folders and cleanup around them live in the share store. */
class AndroidWatermarkRenderer(private val errorReporter: ErrorReporter) : WatermarkRenderer {

    override fun render(type: DocumentType, source: File, watermark: Watermark, target: File): Result<Unit, DataError.Local> = try {
        when (type) {
            DocumentType.IMAGE -> renderImage(source, watermark, target)
            DocumentType.PDF -> renderPdf(source, watermark, target)
        }
        Result.Success(Unit)
    } catch (e: FileNotFoundException) {
        Result.Failure(DataError.Local.NOT_FOUND)
    } catch (e: IOException) {
        errorReporter.recordNonFatal(e, tag = "watermark_io")
        Result.Failure(if (e.message.orEmpty().contains(NO_SPACE_LEFT)) DataError.Local.DISK_FULL else DataError.Local.UNKNOWN)
    } catch (e: OutOfMemoryError) {
        errorReporter.recordNonFatal(e, tag = "watermark_oom")
        Result.Failure(DataError.Local.UNKNOWN)
    } catch (e: Exception) {
        errorReporter.recordNonFatal(e, tag = "watermark_render")
        Result.Failure(DataError.Local.UNKNOWN)
    }

    private fun renderImage(source: File, watermark: Watermark, target: File) {
        val upright = decodeUpright(source) ?: throw IOException("Not a decodable image")
        try {
            // JPEG has no transparency: a PNG or WebP with see-through areas would turn black.
            Canvas(upright).apply {
                drawColor(Color.WHITE, PorterDuff.Mode.DST_OVER)
                drawWatermark(upright.width.toFloat(), upright.height.toFloat(), watermark)
            }
            target.outputStream().use { check(upright.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it)) { "JPEG not written" } }
        } finally {
            upright.recycle()
        }
    }

    /** Mutable and upright, so the label can be drawn on it directly. */
    private fun decodeUpright(file: File): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > MAX_PHOTO_SIDE) sample *= 2
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inMutable = true
        }
        val raw = BitmapFactory.decodeFile(file.path, options) ?: return null
        val orientation = ExifInterface(file.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifOrientation.NORMAL)
        val matrix = uprightMatrix(orientation) ?: return raw
        val turned = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (turned !== raw) raw.recycle()
        return if (turned.isMutable) turned else turned.copy(Bitmap.Config.ARGB_8888, true).also { turned.recycle() }
    }

    // One page is open and one bitmap is alive at a time, however long the PDF is.
    private fun renderPdf(source: File, watermark: Watermark, target: File) {
        val output = PdfDocument()
        try {
            ParcelFileDescriptor.open(source, ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    for (index in 0 until renderer.pageCount) {
                        renderer.openPage(index).use { page -> addMarkedPage(output, page, index + 1, watermark) }
                    }
                }
            }
            target.outputStream().use { output.writeTo(it) }
        } finally {
            output.close()
        }
    }

    private fun addMarkedPage(output: PdfDocument, page: PdfRenderer.Page, pageNumber: Int, watermark: Watermark) {
        val scale = min(RENDER_DPI / POINTS_PER_INCH, MAX_PAGE_SIDE.toFloat() / max(page.width, page.height))
        val bitmap = Bitmap.createBitmap(
            max(1, (page.width * scale).roundToInt()),
            max(1, (page.height * scale).roundToInt()),
            Bitmap.Config.ARGB_8888,
        )
        try {
            bitmap.eraseColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            Canvas(bitmap).drawWatermark(bitmap.width.toFloat(), bitmap.height.toFloat(), watermark)
            val info = PdfDocument.PageInfo.Builder(page.width, page.height, pageNumber).create()
            val outPage = output.startPage(info)
            try {
                outPage.canvas.drawBitmap(bitmap, null, RectF(0f, 0f, page.width.toFloat(), page.height.toFloat()), Paint(Paint.FILTER_BITMAP_FLAG))
            } finally {
                output.finishPage(outPage)
            }
        } finally {
            bitmap.recycle()
        }
    }

    private companion object {
        const val JPEG_QUALITY = 95
        const val RENDER_DPI = 150f
        const val POINTS_PER_INCH = 72f
        const val MAX_PAGE_SIDE = PdfPageLayout.MAX_IMAGE_SIDE

        // A 12 MP photo stays at full detail (about 48 MB as ARGB_8888); anything bigger is halved until it fits.
        const val MAX_PHOTO_SIDE = 4096
        const val NO_SPACE_LEFT = "ENOSPC"
    }
}

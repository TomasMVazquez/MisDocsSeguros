package com.applications.toms.misdocsseguros.feature.library.data.image

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.media.ExifInterface
import android.net.Uri
import com.applications.toms.misdocsseguros.feature.library.domain.model.PdfPageLayout
import java.io.ByteArrayInputStream
import java.io.FileNotFoundException
import java.io.IOException
import java.io.OutputStream

/** Only instrumented tests can run these platform calls; the decisions around them live in [PdfDocumentComposer]. */
class AndroidPdfPlatform(private val contentResolver: ContentResolver) : PdfPlatform {

    override fun newBuilder(): PdfPageBuilder = AndroidPdfPageBuilder()

    override fun readExternalImage(uri: String): ByteArray? = try {
        contentResolver.openInputStream(Uri.parse(uri))?.use { it.readBytes() }
    } catch (e: FileNotFoundException) {
        null
    }

    override fun openOutput(uri: String): OutputStream? = contentResolver.openOutputStream(Uri.parse(uri), "wt")
}

private class AndroidPdfPageBuilder : PdfPageBuilder {
    private val pdf = PdfDocument()
    private var pages = 0

    override fun addPage(imageBytes: ByteArray): Boolean {
        val bitmap = decodeUpright(imageBytes) ?: return false
        try {
            drawPage(pageNumber = ++pages, bitmap = bitmap)
        } finally {
            bitmap.recycle()
        }
        return true
    }

    override fun writeTo(output: OutputStream) = pdf.writeTo(output)

    override fun close() = pdf.close()

    private fun decodeUpright(bytes: ByteArray): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply {
            inSampleSize = PdfPageLayout.sampleSizeFor(bounds.outWidth, bounds.outHeight)
        }
        val raw = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return null
        val orientation = try {
            ExifInterface(ByteArrayInputStream(bytes)).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifOrientation.NORMAL)
        } catch (e: IOException) {
            ExifOrientation.NORMAL
        }
        val matrix = uprightMatrix(orientation) ?: return raw
        val upright = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (upright !== raw) raw.recycle()
        return upright
    }

    private fun drawPage(pageNumber: Int, bitmap: Bitmap) {
        val info = PdfDocument.PageInfo.Builder(PdfPageLayout.PAGE_WIDTH, PdfPageLayout.PAGE_HEIGHT, pageNumber).create()
        val page = pdf.startPage(info)
        try {
            page.canvas.drawColor(Color.WHITE)
            val place = PdfPageLayout.fit(bitmap.width, bitmap.height)
            val area = RectF(place.left, place.top, place.left + place.width, place.top + place.height)
            page.canvas.drawBitmap(bitmap, null, area, Paint(Paint.FILTER_BITMAP_FLAG))
        } finally {
            pdf.finishPage(page)
        }
    }
}

package com.applications.toms.misdocsseguros.feature.library.data.image

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import com.applications.toms.misdocsseguros.feature.library.domain.model.PixelSize
import java.io.IOException
import kotlin.math.max

/** Only instrumented tests can run these platform calls; the decisions around them live in [MatrixPerspectiveCorrector]. */
class AndroidScanPlatform(private val contentResolver: ContentResolver) : ScanPlatform {

    override fun decodeUpright(uri: String, maxLongSide: Int): UprightPhoto? {
        val source = Uri.parse(uri)
        val orientation = contentResolver.openInputStream(source)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifOrientation.NORMAL)
        } ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        // With inJustDecodeBounds decodeStream returns null even when it succeeds; only the missing stream means failure.
        val boundsStream = contentResolver.openInputStream(source) ?: return null
        boundsStream.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply {
            inSampleSize = ScanGeometry.sampleSizeFor(max(bounds.outWidth, bounds.outHeight), maxLongSide)
        }
        val raw = contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val matrix = uprightMatrix(orientation) ?: return BitmapPhoto(raw)
        val upright = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (upright !== raw) raw.recycle()
        return BitmapPhoto(upright)
    }

    private inner class BitmapPhoto(private val bitmap: Bitmap) : UprightPhoto {
        override val width: Int = bitmap.width
        override val height: Int = bitmap.height

        override fun writeStraightened(source: FloatArray, destination: FloatArray, size: PixelSize, targetUri: String): Boolean {
            val toRectangle = Matrix()
            if (!toRectangle.setPolyToPoly(source, 0, destination, 0, source.size / 2)) return false
            val straightened = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
            try {
                Canvas(straightened).drawBitmap(bitmap, toRectangle, Paint(Paint.FILTER_BITMAP_FLAG))
                val output = contentResolver.openOutputStream(Uri.parse(targetUri), "wt") ?: throw IOException("No output stream")
                output.use { if (!straightened.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it)) throw IOException("JPEG compression failed") }
            } finally {
                straightened.recycle()
            }
            return true
        }

        override fun close() = bitmap.recycle()
    }

    private companion object {
        const val JPEG_QUALITY = 95
    }
}

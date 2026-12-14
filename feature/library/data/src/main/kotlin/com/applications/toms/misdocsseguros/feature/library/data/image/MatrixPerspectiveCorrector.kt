package com.applications.toms.misdocsseguros.feature.library.data.image

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.safeLocalCall
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadMath
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanPage
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PerspectiveCorrector
import java.io.IOException
import kotlin.math.max
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext

/** The photo is decoded at most [MAX_LONG_SIDE] px on its long side (A4 at 300 ppi), so memory stays bounded. */
class MatrixPerspectiveCorrector(
    private val contentResolver: ContentResolver,
    private val store: CameraCaptureStore,
    private val dispatchers: AppDispatchers,
    private val errorReporter: ErrorReporter,
) : PerspectiveCorrector {

    override suspend fun correct(page: ScanPage): Result<String, ScanError> = withContext(dispatchers.io) {
        val target = when (val created = store.createTarget()) {
            is Result.Success -> created.data
            is Result.Failure -> return@withContext Result.Failure(ScanError.Storage(created.error))
        }
        val written = try {
            safeLocalCall(errorReporter) { writeStraightened(page, target) }
        } catch (e: OutOfMemoryError) {
            store.discard(target)
            return@withContext Result.Failure(ScanError.OutOfMemory)
        } catch (e: CancellationException) {
            store.discard(target)
            throw e
        }
        when (written) {
            is Result.Failure -> {
                store.discard(target)
                Result.Failure(ScanError.Storage(written.error))
            }
            is Result.Success -> if (written.data) {
                Result.Success(target)
            } else {
                store.discard(target)
                Result.Failure(ScanError.Unreadable)
            }
        }
    }

    /** False when the photo can't be decoded or the corners can't be straightened. */
    private fun writeStraightened(page: ScanPage, targetUri: String): Boolean {
        val source = Uri.parse(page.imageUri)
        val upright = decodeUpright(source) ?: return false
        try {
            val size = ScanGeometry.capped(QuadMath.outputSize(page.quad, upright.width, upright.height), MAX_LONG_SIDE)
            val toRectangle = Matrix()
            val mapped = toRectangle.setPolyToPoly(
                ScanGeometry.sourcePoints(page.quad, upright.width, upright.height), 0,
                ScanGeometry.destinationPoints(size), 0,
                CORNER_COUNT,
            )
            if (!mapped) return false
            val straightened = Bitmap.createBitmap(size.width, size.height, Bitmap.Config.ARGB_8888)
            try {
                Canvas(straightened).drawBitmap(upright, toRectangle, Paint(Paint.FILTER_BITMAP_FLAG))
                val output = contentResolver.openOutputStream(Uri.parse(targetUri), "wt") ?: throw IOException("No output stream")
                output.use { if (!straightened.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it)) throw IOException("JPEG compression failed") }
            } finally {
                straightened.recycle()
            }
        } finally {
            upright.recycle()
        }
        return true
    }

    private fun decodeUpright(source: Uri): Bitmap? {
        val orientation = contentResolver.openInputStream(source)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifOrientation.NORMAL)
        } ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val options = BitmapFactory.Options().apply {
            inSampleSize = ScanGeometry.sampleSizeFor(max(bounds.outWidth, bounds.outHeight), MAX_LONG_SIDE)
        }
        val raw = contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
        val matrix = uprightMatrix(orientation) ?: return raw
        val upright = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (upright !== raw) raw.recycle()
        return upright
    }

    private companion object {
        const val MAX_LONG_SIDE = 3508
        const val JPEG_QUALITY = 95
        const val CORNER_COUNT = 4
    }
}

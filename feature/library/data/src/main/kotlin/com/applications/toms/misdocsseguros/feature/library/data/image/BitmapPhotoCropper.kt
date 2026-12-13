package com.applications.toms.misdocsseguros.feature.library.data.image

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapRegionDecoder
import android.graphics.Matrix
import android.graphics.Rect
import android.media.ExifInterface
import android.net.Uri
import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.safeLocalCall
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.CropPhotoError
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropRect
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PhotoCropper
import java.io.IOException
import kotlinx.coroutines.withContext

/** Only the pixels inside the frame are ever decoded, so a 50 MP photo never sits in memory whole. */
class BitmapPhotoCropper(
    private val contentResolver: ContentResolver,
    private val store: CameraCaptureStore,
    private val dispatchers: AppDispatchers,
    private val errorReporter: ErrorReporter,
) : PhotoCropper {

    override suspend fun crop(sourceUri: String, rect: CropRect): Result<String, CropPhotoError> = withContext(dispatchers.io) {
        val target = when (val created = store.createTarget()) {
            is Result.Success -> created.data
            is Result.Failure -> return@withContext Result.Failure(CropPhotoError.Storage(created.error))
        }
        val written = try {
            safeLocalCall(errorReporter) { writeCrop(sourceUri, rect, target) }
        } catch (e: OutOfMemoryError) {
            store.discard(target)
            return@withContext Result.Failure(CropPhotoError.OutOfMemory)
        }
        when (written) {
            is Result.Failure -> {
                store.discard(target)
                Result.Failure(CropPhotoError.Storage(written.error))
            }
            is Result.Success -> if (written.data) {
                store.discard(sourceUri)
                Result.Success(target)
            } else {
                store.discard(target)
                Result.Failure(CropPhotoError.Unreadable)
            }
        }
    }

    /** False when the photo can't be decoded. */
    private fun writeCrop(sourceUri: String, rect: CropRect, targetUri: String): Boolean {
        val source = Uri.parse(sourceUri)
        val orientation = contentResolver.openInputStream(source)?.use {
            ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifOrientation.NORMAL)
        } ?: return false
        val upright = decodeUpright(source, rect, orientation) ?: return false
        try {
            val output = contentResolver.openOutputStream(Uri.parse(targetUri), "wt") ?: throw IOException("No output stream")
            output.use { if (!upright.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it)) throw IOException("JPEG compression failed") }
        } finally {
            upright.recycle()
        }
        return true
    }

    // The single-argument newInstance(InputStream) only exists since API 31.
    @Suppress("DEPRECATION")
    private fun decodeUpright(source: Uri, rect: CropRect, orientation: Int): Bitmap? {
        val decoder = contentResolver.openInputStream(source)?.use { BitmapRegionDecoder.newInstance(it, false) } ?: return null
        val raw: Bitmap? = try {
            val region = ExifOrientation.toRawRegion(rect, orientation, decoder.width, decoder.height)
            decoder.decodeRegion(Rect(region.left, region.top, region.right, region.bottom), BitmapFactory.Options())
        } finally {
            decoder.recycle()
        }
        if (raw == null) return null
        val matrix = uprightMatrix(orientation) ?: return raw
        val upright = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        if (upright !== raw) raw.recycle()
        return upright
    }

    private fun uprightMatrix(orientation: Int): Matrix? = Matrix().apply {
        when (orientation) {
            ExifOrientation.FLIP_HORIZONTAL -> setScale(-1f, 1f)
            ExifOrientation.ROTATE_180 -> setRotate(180f)
            ExifOrientation.FLIP_VERTICAL -> {
                setRotate(180f)
                postScale(-1f, 1f)
            }
            ExifOrientation.TRANSPOSE -> {
                setRotate(90f)
                postScale(-1f, 1f)
            }
            ExifOrientation.ROTATE_90 -> setRotate(90f)
            ExifOrientation.TRANSVERSE -> {
                setRotate(-90f)
                postScale(-1f, 1f)
            }
            ExifOrientation.ROTATE_270 -> setRotate(-90f)
        }
    }.takeUnless { it.isIdentity }

    private companion object {
        const val JPEG_QUALITY = 95
    }
}

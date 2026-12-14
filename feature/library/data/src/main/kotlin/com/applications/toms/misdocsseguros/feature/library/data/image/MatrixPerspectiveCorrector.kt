package com.applications.toms.misdocsseguros.feature.library.data.image

import com.applications.toms.misdocsseguros.core.data.error.ErrorReporter
import com.applications.toms.misdocsseguros.core.data.error.safeLocalCall
import com.applications.toms.misdocsseguros.core.domain.dispatchers.AppDispatchers
import com.applications.toms.misdocsseguros.core.domain.result.Result
import com.applications.toms.misdocsseguros.feature.library.domain.error.ScanError
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadMath
import com.applications.toms.misdocsseguros.feature.library.domain.model.ScanPage
import com.applications.toms.misdocsseguros.feature.library.domain.repository.CameraCaptureStore
import com.applications.toms.misdocsseguros.feature.library.domain.repository.PerspectiveCorrector
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withContext

/** The photo is decoded at most [MAX_LONG_SIDE] px on its long side (A4 at 300 ppi), so memory stays bounded. */
class MatrixPerspectiveCorrector(
    private val platform: ScanPlatform,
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
        val photo = platform.decodeUpright(page.imageUri, MAX_LONG_SIDE) ?: return false
        try {
            val size = ScanGeometry.capped(QuadMath.outputSize(page.quad, photo.width, photo.height), MAX_LONG_SIDE)
            return photo.writeStraightened(
                ScanGeometry.sourcePoints(page.quad, photo.width, photo.height),
                ScanGeometry.destinationPoints(size),
                size,
                targetUri,
            )
        } finally {
            photo.close()
        }
    }

    private companion object {
        const val MAX_LONG_SIDE = 3508
    }
}

package com.applications.toms.misdocsseguros.feature.library.data.image

import com.applications.toms.misdocsseguros.feature.library.domain.model.PixelSize

/** The Android pieces the perspective corrector needs, apart so its decisions can run in plain JVM tests. */
interface ScanPlatform {
    /** The photo turned upright and decoded with its long side within [maxLongSide]; null when it can't be decoded. */
    fun decodeUpright(uri: String, maxLongSide: Int): UprightPhoto?
}

interface UprightPhoto {
    val width: Int
    val height: Int

    /** Draws the area [source] (corner x, y pairs in this photo's pixels) onto a [size] rectangle and writes it as JPEG; false when the corners can't be mapped. */
    fun writeStraightened(source: FloatArray, destination: FloatArray, size: PixelSize, targetUri: String): Boolean

    fun close()
}

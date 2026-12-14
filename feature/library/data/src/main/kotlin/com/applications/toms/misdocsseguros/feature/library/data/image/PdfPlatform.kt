package com.applications.toms.misdocsseguros.feature.library.data.image

import java.io.OutputStream

/** The Android pieces the composer needs, apart so its decisions can run in plain JVM tests. */
interface PdfPlatform {
    fun newBuilder(): PdfPageBuilder

    /** Null when the image is gone or can't be opened. */
    fun readExternalImage(uri: String): ByteArray?

    fun openOutput(uri: String): OutputStream?
}

interface PdfPageBuilder {
    /** False when [imageBytes] aren't a decodable image. */
    fun addPage(imageBytes: ByteArray): Boolean

    fun writeTo(output: OutputStream)

    fun close()
}

package com.applications.toms.misdocsseguros.feature.library.presentation.image

import coil3.ImageLoader
import coil3.decode.DataSource
import coil3.decode.ImageSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.SourceFetchResult
import coil3.request.Options
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import okio.Buffer
import okio.FileSystem
import okio.Path.Companion.toOkioPath

/** Decrypts a stored document; the app binds it to the file cipher, so this layer never sees the key. */
fun interface DocumentDecrypter {
    fun decrypt(input: InputStream, output: OutputStream)
}

/**
 * Decrypts a document for Coil. Images stay in memory; a PDF needs a seekable file for PdfRenderer,
 * so it goes to a temporary file that Coil deletes when the image source closes.
 */
class EncryptedFileFetcher(
    private val file: File,
    private val decrypter: DocumentDecrypter,
    private val options: Options,
) : Fetcher {

    override suspend fun fetch(): FetchResult {
        return if (isPdf()) fetchPdf() else fetchImage()
    }

    // Stored names end in `.enc` (`<id>.pdf.enc`), so the document type is the extension before it.
    private fun isPdf(): Boolean =
        file.name.removeSuffix(ENCRYPTED_SUFFIX).substringAfterLast('.').equals(PDF_EXTENSION, ignoreCase = true)

    private fun fetchImage(): FetchResult {
        val plain = ByteArrayOutputStream().also { out -> file.inputStream().use { decrypter.decrypt(it, out) } }
        return SourceFetchResult(
            source = ImageSource(source = Buffer().write(plain.toByteArray()), fileSystem = FileSystem.SYSTEM),
            mimeType = null,
            dataSource = DataSource.DISK,
        )
    }

    private fun fetchPdf(): FetchResult {
        val directory = File(options.context.cacheDir, VIEWER_DIRECTORY).apply { mkdirs() }
        val temp = File(directory, "${System.nanoTime()}.$PDF_EXTENSION")
        try {
            file.inputStream().use { input -> temp.outputStream().use { decrypter.decrypt(input, it) } }
        } catch (e: Exception) {
            temp.delete()
            throw e
        }
        return SourceFetchResult(
            source = ImageSource(
                file = temp.toOkioPath(),
                fileSystem = FileSystem.SYSTEM,
                closeable = AutoCloseable { temp.delete() },
            ),
            mimeType = PDF_MIME_TYPE,
            dataSource = DataSource.DISK,
        )
    }

    private companion object {
        const val PDF_EXTENSION = "pdf"
        const val ENCRYPTED_SUFFIX = ".enc"
        const val PDF_MIME_TYPE = "application/pdf"
        const val VIEWER_DIRECTORY = "viewer"
    }
}

/** Thumbnails and viewer images are passed as [File]s, so every one of them is decrypted on the way. */
class EncryptedFileFactory(private val decrypter: DocumentDecrypter) : Fetcher.Factory<File> {
    override fun create(data: File, options: Options, imageLoader: ImageLoader): Fetcher =
        EncryptedFileFetcher(data, decrypter, options)
}

/** The edit screen previews a stored file by its `file://` URI. Other URIs (content://) keep Coil's own fetchers. */
class EncryptedFilePreviewFactory(private val decrypter: DocumentDecrypter) : Fetcher.Factory<String> {
    override fun create(data: String, options: Options, imageLoader: ImageLoader): Fetcher? {
        if (!data.startsWith(FILE_PREFIX)) return null
        return EncryptedFileFetcher(File(data.removePrefix(FILE_PREFIX)), decrypter, options)
    }

    private companion object {
        const val FILE_PREFIX = "file://"
    }
}

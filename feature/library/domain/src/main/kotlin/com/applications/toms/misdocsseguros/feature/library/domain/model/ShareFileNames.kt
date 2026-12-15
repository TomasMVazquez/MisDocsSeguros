package com.applications.toms.misdocsseguros.feature.library.domain.model

object ShareFileNames {
    private const val ENCRYPTED_SUFFIX = ".enc"
    private const val FALLBACK_NAME = "documento"
    private const val MAX_NAME_BYTES = 120
    private val forbiddenCharacters = Regex("[\\\\/:*?\"<>|\\p{Cntrl}\\p{Cf}]")

    /** One file name per document, in the same order, unique among themselves. */
    fun of(documents: List<Document>, watermarked: Boolean = false): List<String> {
        val taken = mutableSetOf<String>()
        return documents.map { document ->
            val base = baseOf(document.name, extensionOf(document))
            val extension = outputExtensionOf(document, watermarked)
            generateSequence(1) { it + 1 }
                .map { attempt -> if (attempt == 1) "$base.$extension" else "$base ($attempt).$extension" }
                .first { taken.add(it.lowercase()) }
        }
    }

    fun mimeTypeOf(document: Document, watermarked: Boolean = false): String = when (outputExtensionOf(document, watermarked)) {
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        "pdf" -> "application/pdf"
        else -> "image/*"
    }

    private fun baseOf(name: String, extension: String): String {
        val clean = name.replace(forbiddenCharacters, "_").trim().takeUtf8Bytes(MAX_NAME_BYTES).trim()
        val withoutExtension = if (clean.endsWith(".$extension", ignoreCase = true)) clean.dropLast(extension.length + 1) else clean
        return withoutExtension.ifBlank { FALLBACK_NAME }
    }

    /** A watermarked image is always drawn into a new JPEG, whatever format it was stored in. */
    private fun outputExtensionOf(document: Document, watermarked: Boolean): String =
        if (watermarked && document.type == DocumentType.IMAGE) "jpg" else extensionOf(document)

    private fun extensionOf(document: Document): String {
        val fileName = document.filePath.substringAfterLast('/').removeSuffix(ENCRYPTED_SUFFIX)
        val stored = fileName.substringAfterLast('.', missingDelimiterValue = "").lowercase()
        return stored.ifEmpty { if (document.type == DocumentType.PDF) "pdf" else "jpg" }
    }

    /** Android file names are limited in bytes, not characters, and a character must not be cut in half. */
    private fun String.takeUtf8Bytes(maxBytes: Int): String {
        var bytes = 0
        var end = 0
        while (end < length) {
            val codePoint = codePointAt(end)
            val size = String(Character.toChars(codePoint)).toByteArray(Charsets.UTF_8).size
            if (bytes + size > maxBytes) break
            bytes += size
            end += Character.charCount(codePoint)
        }
        return substring(0, end)
    }
}

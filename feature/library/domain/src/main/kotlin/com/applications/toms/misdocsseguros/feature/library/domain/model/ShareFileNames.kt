package com.applications.toms.misdocsseguros.feature.library.domain.model

object ShareFileNames {
    private const val ENCRYPTED_SUFFIX = ".enc"
    private const val FALLBACK_NAME = "documento"
    private const val MAX_NAME_LENGTH = 100
    private val forbiddenCharacters = Regex("[\\\\/:*?\"<>|\\p{Cntrl}]")

    /** One file name per document, in the same order, unique among themselves. */
    fun of(documents: List<Document>): List<String> {
        val taken = mutableSetOf<String>()
        return documents.map { document ->
            val extension = extensionOf(document)
            val base = baseOf(document.name, extension)
            generateSequence(1) { it + 1 }
                .map { attempt -> if (attempt == 1) "$base.$extension" else "$base ($attempt).$extension" }
                .first { taken.add(it.lowercase()) }
        }
    }

    fun mimeTypeOf(document: Document): String = when (extensionOf(document)) {
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        "pdf" -> "application/pdf"
        else -> "image/*"
    }

    private fun baseOf(name: String, extension: String): String {
        val clean = name.replace(forbiddenCharacters, "_").trim().take(MAX_NAME_LENGTH).trim()
        val withoutExtension = if (clean.endsWith(".$extension", ignoreCase = true)) clean.dropLast(extension.length + 1) else clean
        return withoutExtension.ifBlank { FALLBACK_NAME }
    }

    private fun extensionOf(document: Document): String {
        val fileName = document.filePath.substringAfterLast('/').removeSuffix(ENCRYPTED_SUFFIX)
        val stored = fileName.substringAfterLast('.', missingDelimiterValue = "").lowercase()
        return stored.ifEmpty { if (document.type == DocumentType.PDF) "pdf" else "jpg" }
    }
}

package com.applications.toms.misdocsseguros.feature.library.domain.model

object WatermarkText {
    const val MAX_LENGTH = 60

    fun limit(input: String): String = input.take(MAX_LENGTH)

    /** Null while there is nothing to print, so the user cannot share an empty watermark. */
    fun of(text: String, includeDate: Boolean, dateLabel: String): String? {
        val clean = text.trim().ifEmpty { return null }
        return if (includeDate) "$clean · $dateLabel" else clean
    }
}

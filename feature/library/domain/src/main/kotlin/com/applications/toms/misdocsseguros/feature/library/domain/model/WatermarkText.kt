package com.applications.toms.misdocsseguros.feature.library.domain.model

object WatermarkText {
    const val MAX_LENGTH = 60

    fun limit(input: String): String = TODO("TDD RED")

    /** Null while there is nothing to print, so the user cannot share an empty watermark. */
    fun of(text: String, includeDate: Boolean, dateLabel: String): String? = TODO("TDD RED")
}

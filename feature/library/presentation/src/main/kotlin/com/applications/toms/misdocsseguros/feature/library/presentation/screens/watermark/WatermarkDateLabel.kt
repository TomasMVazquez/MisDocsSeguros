package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark

import java.time.LocalDate
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.util.Locale

/** The phone's short date with two-digit day and month and a four-digit year: «04/12/2026» or «12/04/2026». */
internal fun watermarkDateLabel(date: LocalDate, locale: Locale): String {
    val short = DateTimeFormatterBuilder.getLocalizedDateTimePattern(FormatStyle.SHORT, null, IsoChronology.INSTANCE, locale)
    val pattern = short.replace(Regex("d+"), "dd").replace(Regex("M+"), "MM").replace(Regex("y+"), "yyyy")
    return date.format(DateTimeFormatter.ofPattern(pattern, locale))
}

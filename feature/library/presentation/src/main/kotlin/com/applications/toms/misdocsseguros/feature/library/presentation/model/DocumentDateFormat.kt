package com.applications.toms.misdocsseguros.feature.library.presentation.model

import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.time.Instant

/** Medium date in the user's language: «8 dic 2026» in Spanish, «Dec 8, 2026» in English. */
fun formatDocumentDate(
    instant: Instant,
    locale: Locale = Locale.getDefault(),
    zone: ZoneId = ZoneId.systemDefault(),
): String = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    .withLocale(locale)
    .withZone(zone)
    .format(java.time.Instant.ofEpochMilli(instant.toEpochMilliseconds()))

package com.applications.toms.misdocsseguros.feature.library.presentation.image

import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt

data class PageSize(val width: Int, val height: Int)

/** Caps any rendered page, so a huge page never allocates a huge bitmap. */
const val MAX_PAGE_SIDE_PX = 2048

internal fun pdfRenderSize(
    pageWidth: Int,
    pageHeight: Int,
    targetWidth: Int,
    maxSide: Int = MAX_PAGE_SIDE_PX,
): PageSize {
    val scale = minOf(
        targetWidth.toFloat() / pageWidth,
        maxSide.toFloat() / pageWidth,
        maxSide.toFloat() / pageHeight,
    )
    return PageSize(
        width = (pageWidth * scale).roundToInt().coerceAtLeast(1),
        height = (pageHeight * scale).roundToInt().coerceAtLeast(1),
    )
}

/**
 * PdfRenderer reports a broken file with several unrelated exceptions, so any failure means the
 * PDF cannot be shown (AC4). A cancellation is only the page leaving the screen and must go on.
 */
internal suspend fun <T> pdfCallOrNull(onFailed: () -> Unit, block: suspend () -> T): T? =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        onFailed()
        null
    }

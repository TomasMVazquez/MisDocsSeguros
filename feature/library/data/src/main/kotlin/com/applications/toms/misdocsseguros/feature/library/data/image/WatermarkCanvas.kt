package com.applications.toms.misdocsseguros.feature.library.data.image

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkLayout

private const val MEASURE_FONT_SIZE = 100f

/** Draws the security layer, if any, and then the label on a page of [pageWidth] x [pageHeight] pixels, where [WatermarkLayout] says. */
internal fun Canvas.drawWatermark(pageWidth: Float, pageHeight: Float, watermark: Watermark) {
    watermark.securityLayer?.let { drawColor(WatermarkLayout.securityLayerArgb(it)) }
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT
        textSize = MEASURE_FONT_SIZE
    }
    val advancePerFontUnit = textPaint.measureText(watermark.text) / MEASURE_FONT_SIZE
    val box = WatermarkLayout.box(pageWidth, pageHeight, watermark, advancePerFontUnit)

    val corner = box.fontSize * WatermarkLayout.CORNER_RADIUS
    val background = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = watermark.color.backgroundArgb }
    val saved = save()
    rotate(box.rotation, box.centerX, box.centerY)
    drawRoundRect(RectF(box.left, box.top, box.left + box.width, box.top + box.height), corner, corner, background)

    textPaint.apply {
        textSize = box.fontSize
        color = WatermarkLayout.textArgb(watermark.color, watermark.textOpacity)
        textAlign = Paint.Align.CENTER
    }
    val metrics = textPaint.fontMetrics
    val baseline = box.top + box.height / 2f - (metrics.ascent + metrics.descent) / 2f
    drawText(watermark.text, box.centerX, baseline, textPaint)
    restoreToCount(saved)
}

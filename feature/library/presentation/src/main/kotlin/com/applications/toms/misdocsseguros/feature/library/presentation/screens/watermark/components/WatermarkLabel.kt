package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.IntOffset
import com.applications.toms.misdocsseguros.feature.library.domain.model.Watermark
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkBox
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkLayout
import kotlin.math.roundToInt

@Composable
internal fun WatermarkLabel(watermark: Watermark, box: WatermarkBox, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val fontSize = with(density) { box.fontSize.toSp() }
    Box(
        modifier = modifier
            .offset { IntOffset(box.left.roundToInt(), box.top.roundToInt()) }
            .width(with(density) { box.width.toDp() })
            .height(with(density) { box.height.toDp() })
            .graphicsLayer { rotationZ = box.rotation }
            .background(Color(watermark.color.backgroundArgb), RoundedCornerShape(with(density) { (box.fontSize * WatermarkLayout.CORNER_RADIUS).toDp() })),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = watermark.text,
            style = TextStyle(fontFamily = FontFamily.Default, fontSize = fontSize, color = Color(WatermarkLayout.textArgb(watermark.color, watermark.textOpacity))),
            softWrap = false,
        )
    }
}

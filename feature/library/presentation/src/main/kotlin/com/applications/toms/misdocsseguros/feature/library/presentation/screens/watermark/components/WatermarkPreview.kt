package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.TextUnit
import coil3.compose.AsyncImage
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.skeletonPainter
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkLayout
import com.applications.toms.misdocsseguros.feature.library.presentation.image.currentDocumentImageLoader
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.WatermarkUiState
import java.io.File
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

private const val A4_RATIO = 0.707f
private const val MEASURE_FONT_SIZE = 100f

@Composable
internal fun WatermarkPreview(state: WatermarkUiState, onAction: (WatermarkUiAction) -> Unit, modifier: Modifier = Modifier) {
    val document = state.documents.getOrNull(state.currentIndex)
    var ratio by remember(document?.id) { mutableFloatStateOf(A4_RATIO) }
    val file = remember(document?.previewPath) { document?.previewPath?.let(::File) }
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val moveUp = stringResource(CoreUiR.string.watermark_move_up)
    val moveDown = stringResource(CoreUiR.string.watermark_move_down)
    val moveLeft = stringResource(CoreUiR.string.watermark_move_left)
    val moveRight = stringResource(CoreUiR.string.watermark_move_right)
    val description = stringResource(CoreUiR.string.watermark_preview_description, document?.name.orEmpty())

    Box(
        modifier = modifier.fillMaxWidth().heightIn(max = MaterialTheme.sizes.watermarkPreviewMaxHeight),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier.aspectRatio(ratio).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            val pageWidth = constraints.maxWidth.toFloat()
            val pageHeight = constraints.maxHeight.toFloat()
            val watermark = state.watermark
            val box = watermark?.let {
                val advance = textMeasurer.widthAt(it.text, with(density) { MEASURE_FONT_SIZE.toSp() }) / MEASURE_FONT_SIZE
                WatermarkLayout.box(pageWidth, pageHeight, it, advance)
            }
            // Two drag events can arrive before the next recomposition; the second must start from where the first ended.
            val lastSent = remember(box) { arrayOfNulls<Float>(2) }
            val moveBy: (Float, Float) -> Unit = { dx, dy ->
                if (box != null) {
                    val fromX = lastSent[0] ?: (box.centerX / pageWidth)
                    val fromY = lastSent[1] ?: (box.centerY / pageHeight)
                    val x = WatermarkLayout.clampCenter(fromX + dx, box.rotatedWidth / pageWidth / 2f)
                    val y = WatermarkLayout.clampCenter(fromY + dy, box.rotatedHeight / pageHeight / 2f)
                    lastSent[0] = x
                    lastSent[1] = y
                    onAction(WatermarkUiAction.OnPositionChanged(x, y))
                }
            }
            val latestMoveBy by rememberUpdatedState(moveBy)
            val step = WatermarkLayout.MOVE_STEP

            AsyncImage(
                model = file,
                imageLoader = currentDocumentImageLoader(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                placeholder = skeletonPainter(),
                error = painterResource(CoreUiR.drawable.ic_document),
                fallback = painterResource(CoreUiR.drawable.ic_document),
                onSuccess = { success ->
                    val size = success.painter.intrinsicSize
                    if (size.isSpecified && size.height > 0f) ratio = size.width / size.height
                },
                modifier = Modifier.fillMaxSize(),
            )
            if (state.securityLayerEnabled) {
                Box(modifier = Modifier.fillMaxSize().background(Color(WatermarkLayout.securityLayerArgb(state.securityLayerIntensity))))
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .semantics {
                        contentDescription = description
                        customActions = listOf(
                            CustomAccessibilityAction(moveUp) { latestMoveBy(0f, -step); true },
                            CustomAccessibilityAction(moveDown) { latestMoveBy(0f, step); true },
                            CustomAccessibilityAction(moveLeft) { latestMoveBy(-step, 0f); true },
                            CustomAccessibilityAction(moveRight) { latestMoveBy(step, 0f); true },
                        )
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            latestMoveBy(drag.x / size.width, drag.y / size.height)
                        }
                    },
            )
            if (watermark != null && box != null) WatermarkLabel(watermark = watermark, box = box)
        }
    }
}

private fun TextMeasurer.widthAt(text: String, fontSize: TextUnit): Float =
    measure(text, TextStyle(fontFamily = FontFamily.Default, fontSize = fontSize), softWrap = false).size.width.toFloat()

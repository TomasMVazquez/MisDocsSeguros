package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop

import android.content.Context
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropHandle
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun rememberCropState(
    scope: CoroutineScope = rememberCoroutineScope(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    context: Context = LocalContext.current,
    density: Density = LocalDensity.current,
): CropState = remember(scope, snackbarHostState, context, density) { CropState(scope, snackbarHostState, context, density) }

class CropState(
    private val scope: CoroutineScope,
    val snackbarHostState: SnackbarHostState,
    private val context: Context,
    private val density: Density,
) {
    /** The area that takes touches: the photo plus the room around it for the handles at its borders. */
    var stageSize by mutableStateOf(IntSize.Zero)

    var photoSize by mutableStateOf(IntSize.Zero)

    fun showError(message: UiText) {
        scope.launch { snackbarHostState.showSnackbar(message.asString(context)) }
    }

    /** [touch] is in stage pixels, where the photo sits centred. */
    fun grabbedHandle(frame: CropFrameUi, touch: Offset, touchTarget: Dp): CropHandle? {
        val x = touch.x - (stageSize.width - photoSize.width) / 2f
        val y = touch.y - (stageSize.height - photoSize.height) / 2f
        val radius = with(density) { touchTarget.toPx() } / 2f
        return handleAt(frame, x, y, photoSize.width.toFloat(), photoSize.height.toFloat(), radius)
    }

    /** A drag in pixels as fractions of the photo's width and height. */
    fun fractionOf(drag: Offset): Offset =
        if (photoSize.width == 0 || photoSize.height == 0) Offset.Zero else Offset(drag.x / photoSize.width, drag.y / photoSize.height)
}

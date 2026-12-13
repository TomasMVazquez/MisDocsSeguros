package com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropEdge
import com.applications.toms.misdocsseguros.feature.library.domain.model.CropMath
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.CropState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropFrameUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.CropUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.mappers.moveInLabel
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.mappers.moveOutLabel
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

/** Takes the drags on the frame and, for TalkBack, exposes each edge as an action, since dragging handles isn't possible there. */
@Composable
internal fun CropStage(
    photoUri: String,
    frame: CropFrameUi,
    screenState: CropState,
    onAction: (CropUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentFrame = rememberUpdatedState(frame)
    val currentOnAction = rememberUpdatedState(onAction)
    val touchTarget = MaterialTheme.sizes.cropTouchTarget
    val description = stringResource(CoreUiR.string.crop_frame_description, frame.widthPercent, frame.heightPercent)
    val edgeActions = CropEdge.entries.flatMap { edge ->
        listOf(
            CustomAccessibilityAction(stringResource(edge.moveInLabel())) {
                onAction(CropUiAction.OnNudge(edge, -CropMath.NUDGE_STEP))
                true
            },
            CustomAccessibilityAction(stringResource(edge.moveOutLabel())) {
                onAction(CropUiAction.OnNudge(edge, CropMath.NUDGE_STEP))
                true
            },
        )
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(MaterialTheme.viewerColors.background)
            .onSizeChanged { screenState.stageSize = it }
            .pointerInput(screenState) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val handle = screenState.grabbedHandle(currentFrame.value, down.position, touchTarget) ?: return@awaitEachGesture
                    down.consume()
                    drag(down.id) { change ->
                        val movement = screenState.fractionOf(change.positionChange())
                        if (movement != Offset.Zero) currentOnAction.value(CropUiAction.OnHandleDrag(handle, movement.x, movement.y))
                        change.consume()
                    }
                }
            }
            .semantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
                customActions = edgeActions
            },
    ) {
        CropPhoto(
            photoUri = photoUri,
            frame = frame,
            screenState = screenState,
            onLoadFailed = { onAction(CropUiAction.OnPhotoLoadFailed) },
        )
    }
}

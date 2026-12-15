package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.components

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
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.applications.toms.misdocsseguros.core.ui.designsystem.color.viewerColors
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.ScanState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiState
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

/** Takes the drags on the corners; the corners' own nodes inside [ScanPhoto] cover TalkBack. */
@Composable
internal fun ScanStage(
    state: ScanUiState,
    screenState: ScanState,
    onAction: (ScanUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentQuad = rememberUpdatedState(state.quad)
    val currentOnAction = rememberUpdatedState(onAction)
    val touchTarget = MaterialTheme.sizes.cropTouchTarget
    val description = stringResource(CoreUiR.string.scan_frame_description, state.coverageWidthPercent, state.coverageHeightPercent)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(MaterialTheme.viewerColors.background)
            .onSizeChanged { screenState.stageSize = it }
            .pointerInput(screenState) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val corner = screenState.grabbedCorner(currentQuad.value, down.position, touchTarget) ?: return@awaitEachGesture
                    down.consume()
                    drag(down.id) { change ->
                        val movement = screenState.fractionOf(change.positionChange())
                        if (movement != Offset.Zero) currentOnAction.value(ScanUiAction.OnCornerDrag(corner, movement.x, movement.y))
                        change.consume()
                    }
                }
            }
            .semantics {
                contentDescription = description
                liveRegion = LiveRegionMode.Polite
            },
    ) {
        ScanPhoto(state = state, screenState = screenState, onAction = onAction)
    }
}

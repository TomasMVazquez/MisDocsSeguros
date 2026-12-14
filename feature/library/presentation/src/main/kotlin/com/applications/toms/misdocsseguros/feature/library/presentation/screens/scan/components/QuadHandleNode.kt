package com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.feature.library.domain.model.Corner
import com.applications.toms.misdocsseguros.feature.library.domain.model.NudgeDirection
import com.applications.toms.misdocsseguros.feature.library.domain.model.QuadCorner
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.ScanState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.ScanUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.mappers.label
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.mappers.moveLabel
import kotlin.math.roundToInt

/**
 * An invisible node over a drawn handle so TalkBack can find the corner and move it by steps,
 * since dragging isn't possible there. Touches are taken by the stage, not by this node.
 */
@Composable
internal fun QuadHandleNode(
    which: QuadCorner,
    position: Corner,
    screenState: ScanState,
    onAction: (ScanUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val touchTarget = MaterialTheme.sizes.cropTouchTarget
    val cornerLabel = stringResource(which.label())
    val actions = NudgeDirection.entries.map { direction ->
        CustomAccessibilityAction(stringResource(direction.moveLabel(), cornerLabel)) {
            onAction(ScanUiAction.OnNudge(which, direction))
            true
        }
    }
    Box(
        modifier = modifier
            .offset {
                val half = touchTarget.roundToPx() / 2
                IntOffset(
                    (position.x * screenState.photoSize.width).roundToInt() - half,
                    (position.y * screenState.photoSize.height).roundToInt() - half,
                )
            }
            .size(touchTarget)
            .semantics {
                contentDescription = cornerLabel
                customActions = actions
            },
    )
}

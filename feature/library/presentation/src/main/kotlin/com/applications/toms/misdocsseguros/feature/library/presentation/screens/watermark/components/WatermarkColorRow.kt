package com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.sizes
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.domain.model.WatermarkColor
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.mappers.nameRes
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

private const val OPAQUE_BLACK = 0xFF000000.toInt()

@Composable
internal fun WatermarkColorRow(selected: WatermarkColor, onColorSelected: (WatermarkColor) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = stringResource(CoreUiR.string.watermark_color_label), style = MaterialTheme.typography.bodyMedium)
        Row(
            modifier = Modifier.fillMaxWidth().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        ) {
            WatermarkColor.entries.forEach { color ->
                val isSelected = color == selected
                val name = stringResource(color.nameRes())
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onColorSelected(color) })
                        .semantics { contentDescription = name },
                ) {
                    Box(
                        modifier = Modifier
                            .size(MaterialTheme.sizes.colorSwatch)
                            .background(Color(OPAQUE_BLACK or color.rgb), CircleShape)
                            .border(
                                border = BorderStroke(
                                    width = if (isSelected) MaterialTheme.sizes.selectionBorder else MaterialTheme.sizes.pageBorder,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                ),
                                shape = CircleShape,
                            ),
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun WatermarkColorRowPreview() {
    AppTheme { WatermarkColorRow(selected = WatermarkColor.RED, onColorSelected = {}) }
}

package com.applications.toms.misdocsseguros.core.ui.accessibility

import androidx.compose.foundation.clickable
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex

fun Modifier.accessibilityBlock(): Modifier =
    semantics(mergeDescendants = true) {}

fun Modifier.accessibilityClick(
    label: String,
    role: Role = Role.Button,
    onClick: () -> Unit,
): Modifier = minimumInteractiveComponentSize().clickable(
    role = role,
    onClickLabel = label,
    onClick = onClick,
)

fun Modifier.accessibilityClickLabel(label: String): Modifier =
    semantics { onClick(label = label, action = null) }

fun Modifier.accessibilityGroup(): Modifier =
    semantics { isTraversalGroup = true }

fun Modifier.accessibilityGroupIndex(index: Float): Modifier =
    semantics { traversalIndex = index }

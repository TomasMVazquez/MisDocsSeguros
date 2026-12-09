package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components

import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryRowUi

@Composable
internal fun CategoryRow(category: CategoryRowUi, modifier: Modifier = Modifier) {
    ListItem(
        headlineContent = { Text(category.label.asString()) },
        leadingContent = { Icon(painter = painterResource(category.icon), contentDescription = null) },
        modifier = modifier,
    )
}

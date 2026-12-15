package com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.spacing
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.ScanPageUi
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@Composable
internal fun ScanPageItem(page: ScanPageUi, totalPages: Int, modifier: Modifier = Modifier) {
    val description = stringResource(CoreUiR.string.scan_page_description, page.number, totalPages)
    Column(
        modifier = modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall),
    ) {
        PageThumbnail(imageUri = page.imageUri)
        Text(text = stringResource(CoreUiR.string.scan_page_label, page.number), style = MaterialTheme.typography.labelMedium)
    }
}

@PreviewLightDark
@Composable
private fun ScanPageItemPreview() {
    AppTheme { ScanPageItem(page = ScanPageUi("1", "", 2), totalPages = 4) }
}

package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.designsystem.components.AppTopBar
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components.CategoriesList
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components.CategoryDialog
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components.DeleteCategoryDialog
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryRowUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.PendingCategoryDeletionUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryDialogUi
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesContent(
    state: CategoriesUiState,
    onAction: (CategoriesUiAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    dragState: CategoryDragState = rememberCategoryDragState(),
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            AppTopBar(
                navigationIcon = {
                    IconButton(onClick = { onAction(CategoriesUiAction.OnBackClick) }) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_arrow_back),
                            contentDescription = stringResource(CoreUiR.string.action_back),
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(CoreUiR.string.categories_title),
                        modifier = Modifier.semantics { heading() },
                    )
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onAction(CategoriesUiAction.OnCreateClick) },
                icon = { Icon(painter = painterResource(CoreUiR.drawable.ic_add), contentDescription = null) },
                text = { Text(stringResource(CoreUiR.string.categories_create)) },
            )
        },
    ) { innerPadding ->
        CategoriesList(
            state = state,
            dragState = dragState,
            contentPadding = innerPadding,
            onAction = onAction,
        )
    }
    state.dialog?.let { dialog -> CategoryDialog(dialog = dialog, onAction = onAction) }
    state.pendingDeletion?.let { pending -> DeleteCategoryDialog(pending = pending, onAction = onAction) }
}

private val previewState = CategoriesUiState(
    categories = listOf(
        CategoryRowUi(1, UiText.StringResource(CoreUiR.string.category_identity), CoreUiR.drawable.ic_category_identity),
        CategoryRowUi(2, UiText.StringResource(CoreUiR.string.category_work), CoreUiR.drawable.ic_category_work),
        CategoryRowUi(5, UiText.StringResource(CoreUiR.string.category_other), CoreUiR.drawable.ic_category_other),
        CategoryRowUi(6, UiText.DynamicString("Hogar"), CoreUiR.drawable.ic_category_home),
        CategoryRowUi(7, UiText.DynamicString("Mascotas"), CoreUiR.drawable.ic_category_pets),
    ),
)

@PreviewLightDark
@FontScalePreviews
@Composable
private fun CategoriesContentPreview() {
    AppTheme { CategoriesContent(state = previewState, onAction = {}) }
}

@PreviewLightDark
@Composable
private fun CategoriesContentDialogPreview() {
    AppTheme {
        CategoriesContent(
            state = previewState.copy(
                dialog = CategoryDialogUi(
                    name = "salud",
                    error = UiText.StringResource(CoreUiR.string.category_name_duplicate),
                ),
            ),
            onAction = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun CategoriesContentDeletePreview() {
    AppTheme {
        CategoriesContent(
            state = previewState.copy(
                pendingDeletion = PendingCategoryDeletionUi(
                    id = 6,
                    name = UiText.DynamicString("Hogar"),
                    documentCount = 2,
                    destinationName = UiText.StringResource(CoreUiR.string.category_other),
                    recreatesDestination = false,
                ),
            ),
            onAction = {},
        )
    }
}

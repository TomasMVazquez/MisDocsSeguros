package com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.applications.toms.misdocsseguros.core.ui.UiText
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.preview.FontScalePreviews
import com.applications.toms.misdocsseguros.feature.library.presentation.R
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components.CategoriesList
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.components.CreateCategoryDialog
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoriesUiState
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CategoryRowUi
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.CreateCategoryDialogUi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesContent(
    state: CategoriesUiState,
    onAction: (CategoriesUiAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { onAction(CategoriesUiAction.OnBackClick) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.categories_title),
                        modifier = Modifier.semantics { heading() },
                    )
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onAction(CategoriesUiAction.OnCreateClick) },
                icon = { Icon(painter = painterResource(R.drawable.ic_add), contentDescription = null) },
                text = { Text(stringResource(R.string.categories_create)) },
            )
        },
    ) { innerPadding ->
        CategoriesList(
            predefined = state.predefined,
            custom = state.custom,
            contentPadding = innerPadding,
        )
    }
    state.createDialog?.let { dialog -> CreateCategoryDialog(dialog = dialog, onAction = onAction) }
}

private val previewState = CategoriesUiState(
    predefined = listOf(
        CategoryRowUi(1, UiText.StringResource(R.string.category_identity), R.drawable.ic_category_identity),
        CategoryRowUi(2, UiText.StringResource(R.string.category_work), R.drawable.ic_category_work),
        CategoryRowUi(5, UiText.StringResource(R.string.category_other), R.drawable.ic_category_other),
    ),
    custom = listOf(CategoryRowUi(6, UiText.DynamicString("Hogar"), R.drawable.ic_category_home)),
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
                createDialog = CreateCategoryDialogUi(
                    name = "salud",
                    error = UiText.StringResource(R.string.category_name_duplicate),
                ),
            ),
            onAction = {},
        )
    }
}

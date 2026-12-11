package com.applications.toms.misdocsseguros.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.applications.toms.misdocsseguros.feature.library.presentation.navigation.CategoriesKey
import com.applications.toms.misdocsseguros.feature.library.presentation.navigation.DocumentViewerKey
import com.applications.toms.misdocsseguros.feature.library.presentation.navigation.EditDocumentKey
import com.applications.toms.misdocsseguros.feature.library.presentation.navigation.LibraryKey
import com.applications.toms.misdocsseguros.feature.library.presentation.navigation.libraryEntries

@Composable
fun AppNavigationHost(
    modifier: Modifier = Modifier,
    showScreenLockBanner: Boolean = false,
) {
    val backStack = rememberNavBackStack(LibraryKey)
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            libraryEntries(
                showScreenLockBanner = showScreenLockBanner,
                onOpenDocumentDetails = { key -> backStack.add(key) },
                onOpenDocument = { documentId ->
                    // A quick double tap on a card must not stack the same viewer twice.
                    val key = DocumentViewerKey(documentId)
                    if (backStack.lastOrNull() != key) backStack.add(key)
                },
                onOpenCategories = {
                    if (backStack.lastOrNull() != CategoriesKey) backStack.add(CategoriesKey)
                },
                onEditDocument = { documentId ->
                    val key = EditDocumentKey(documentId)
                    if (backStack.lastOrNull() != key) backStack.add(key)
                },
                onBack = { backStack.removeLastOrNull() },
            )
        },
    )
}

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
import com.applications.toms.misdocsseguros.feature.library.presentation.navigation.PagesKey
import com.applications.toms.misdocsseguros.feature.library.presentation.navigation.PdfSelectionKey
import com.applications.toms.misdocsseguros.feature.library.presentation.navigation.SettingsKey
import com.applications.toms.misdocsseguros.feature.library.presentation.navigation.WelcomeKey
import com.applications.toms.misdocsseguros.feature.library.presentation.navigation.libraryEntries
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryBanner

@Composable
fun AppNavigationHost(
    modifier: Modifier = Modifier,
    startWithWelcome: Boolean = false,
    banner: LibraryBanner = LibraryBanner.None,
) {
    val backStack = rememberNavBackStack(if (startWithWelcome) WelcomeKey else LibraryKey)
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
                banner = banner,
                onOpenDocumentDetails = { key -> backStack.add(key) },
                onOpenCrop = { key -> backStack.add(key) },
                onCropFinished = { key ->
                    // Back from the details must reach the library, not a crop of a photo that is gone.
                    backStack.removeLastOrNull()
                    backStack.add(key)
                },
                onOpenScan = { key -> backStack.add(key) },
                onOpenPages = { key ->
                    // The corners screen is done, and so is the previous «Pages», which the new one replaces with one more page.
                    backStack.removeLastOrNull()
                    if (backStack.lastOrNull() is PagesKey) backStack.removeLastOrNull()
                    backStack.add(key)
                },
                onScanFinished = { key ->
                    // Back from the details must reach the library, not a scan whose pages are gone.
                    backStack.removeLastOrNull()
                    backStack.add(key)
                },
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
                onOpenPdfSelection = {
                    if (backStack.lastOrNull() != PdfSelectionKey) backStack.add(PdfSelectionKey)
                },
                onPdfCreated = { key ->
                    // Back from the details must reach the library, not a selection whose PDF is already made.
                    backStack.removeLastOrNull()
                    backStack.add(key)
                },
                onOpenWatermark = { key ->
                    if (backStack.lastOrNull() != key) backStack.add(key)
                },
                onOpenSettings = {
                    if (backStack.lastOrNull() != SettingsKey) backStack.add(SettingsKey)
                },
                onWelcomeFinished = {
                    // The welcome is not a place to come back to: the library replaces it.
                    backStack.clear()
                    backStack.add(LibraryKey)
                },
                onBack = { backStack.removeLastOrNull() },
            )
        },
    )
}

package com.applications.toms.misdocsseguros.feature.library.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.CategoriesScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.categories.interactions.OnCategoriesNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.CropScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.crop.interactions.OnCropNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.DocumentDetailsScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.details.interactions.OnDocumentDetailsNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.edit.EditDocumentScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.edit.interactions.OnEditDocumentNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.LibraryScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.PagesScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pages.interactions.OnPagesNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.ScanScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.scan.interactions.OnScanNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.PdfSelectionScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.pdfselection.interactions.OnPdfSelectionNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.SettingsScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions.OnSettingsNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.WatermarkScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.watermark.interactions.OnWatermarkNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.WelcomeScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.OnWelcomeNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryBanner
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.OnLibraryNavigation
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.DocumentViewerScreen
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.viewer.interactions.OnDocumentViewerNavigation

fun EntryProviderScope<NavKey>.libraryEntries(
    banner: LibraryBanner,
    onOpenDocumentDetails: (DocumentDetailsKey) -> Unit,
    onOpenCrop: (CropKey) -> Unit,
    onCropFinished: (DocumentDetailsKey) -> Unit,
    onOpenScan: (ScanKey) -> Unit,
    onOpenPages: (PagesKey) -> Unit,
    onScanFinished: (DocumentDetailsKey) -> Unit,
    onOpenDocument: (documentId: String) -> Unit,
    onOpenCategories: () -> Unit,
    onEditDocument: (documentId: String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPdfSelection: () -> Unit,
    onOpenWatermark: (WatermarkKey) -> Unit,
    onPdfCreated: (DocumentDetailsKey) -> Unit,
    onWelcomeFinished: () -> Unit,
    onBack: () -> Unit,
) {
    entry<LibraryKey> {
        LibraryScreen(
            banner = banner,
            onNavigation = { navigation ->
                when (navigation) {
                    is OnLibraryNavigation.OnOpenDocumentDetails ->
                        onOpenDocumentDetails(
                            DocumentDetailsKey(navigation.sourceUri, navigation.suggestedName, navigation.categoryId),
                        )
                    is OnLibraryNavigation.OnOpenCrop ->
                        onOpenCrop(CropKey(navigation.photoUri, navigation.suggestedName, navigation.categoryId))
                    is OnLibraryNavigation.OnOpenScan ->
                        onOpenScan(ScanKey(navigation.photoUri, navigation.suggestedName, navigation.categoryId))
                    is OnLibraryNavigation.OnOpenDocument -> onOpenDocument(navigation.documentId)
                    OnLibraryNavigation.OnOpenCategories -> onOpenCategories()
                    OnLibraryNavigation.OnOpenSettings -> onOpenSettings()
                    OnLibraryNavigation.OnOpenPdfSelection -> onOpenPdfSelection()
                    is OnLibraryNavigation.OnOpenWatermark -> onOpenWatermark(WatermarkKey(navigation.documentIds))
                    is OnLibraryNavigation.OnEditDocument -> onEditDocument(navigation.documentId)
                }
            },
        )
    }
    entry<CropKey> { key ->
        CropScreen(
            photoUri = key.photoUri,
            onNavigation = { navigation ->
                when (navigation) {
                    is OnCropNavigation.OnOpenDetails ->
                        onCropFinished(DocumentDetailsKey(navigation.photoUri, key.suggestedName, key.categoryId))
                    OnCropNavigation.OnBack -> onBack()
                }
            },
        )
    }
    entry<ScanKey> { key ->
        ScanScreen(
            photoUri = key.photoUri,
            onNavigation = { navigation ->
                when (navigation) {
                    is OnScanNavigation.OnOpenPages ->
                        onOpenPages(PagesKey(key.previousPages + navigation.pageUri, key.suggestedName, key.categoryId))
                    OnScanNavigation.OnBack -> onBack()
                }
            },
        )
    }
    entry<PagesKey> { key ->
        PagesScreen(
            pageUris = key.pageUris,
            onNavigation = { navigation ->
                when (navigation) {
                    is OnPagesNavigation.OnOpenScan ->
                        onOpenScan(ScanKey(navigation.photoUri, key.suggestedName, key.categoryId, navigation.pageUris))
                    is OnPagesNavigation.OnOpenDetails ->
                        onScanFinished(DocumentDetailsKey(navigation.pdfUri, key.suggestedName, key.categoryId))
                    OnPagesNavigation.OnBack -> onBack()
                }
            },
        )
    }
    entry<PdfSelectionKey> {
        PdfSelectionScreen(
            onNavigation = { navigation ->
                when (navigation) {
                    is OnPdfSelectionNavigation.OnOpenDetails ->
                        onPdfCreated(DocumentDetailsKey(navigation.pdfUri, navigation.suggestedName))
                    OnPdfSelectionNavigation.OnBack -> onBack()
                }
            },
        )
    }
    entry<DocumentDetailsKey> { key ->
        DocumentDetailsScreen(
            sourceUri = key.sourceUri,
            suggestedName = key.suggestedName,
            suggestedCategoryId = key.categoryId,
            onNavigation = { navigation ->
                when (navigation) {
                    OnDocumentDetailsNavigation.OnBack -> onBack()
                }
            },
        )
    }
    entry<CategoriesKey> {
        CategoriesScreen(
            onNavigation = { navigation ->
                when (navigation) {
                    OnCategoriesNavigation.OnBack -> onBack()
                }
            },
        )
    }
    entry<SettingsKey> {
        SettingsScreen(
            onNavigation = { navigation ->
                when (navigation) {
                    OnSettingsNavigation.OnBack -> onBack()
                }
            },
        )
    }
    entry<WelcomeKey> {
        WelcomeScreen(
            onNavigation = { navigation ->
                when (navigation) {
                    OnWelcomeNavigation.OnFinished -> onWelcomeFinished()
                }
            },
        )
    }
    entry<EditDocumentKey> { key ->
        EditDocumentScreen(
            documentId = key.documentId,
            onNavigation = { navigation ->
                when (navigation) {
                    OnEditDocumentNavigation.OnBack -> onBack()
                }
            },
        )
    }
    entry<DocumentViewerKey> { key ->
        DocumentViewerScreen(
            documentId = key.documentId,
            onNavigation = { navigation ->
                when (navigation) {
                    OnDocumentViewerNavigation.OnBack -> onBack()
                    is OnDocumentViewerNavigation.OnOpenWatermark -> onOpenWatermark(WatermarkKey(listOf(navigation.documentId)))
                }
            },
        )
    }
    entry<WatermarkKey> { key ->
        WatermarkScreen(
            documentIds = key.documentIds,
            onNavigation = { navigation ->
                when (navigation) {
                    OnWatermarkNavigation.OnBack -> onBack()
                }
            },
        )
    }
}

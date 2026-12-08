package com.applications.toms.misdocsseguros.feature.library.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.applications.toms.misdocsseguros.feature.library.presentation.details.DocumentDetailsRoute
import com.applications.toms.misdocsseguros.feature.library.presentation.library.LibraryRoute
import com.applications.toms.misdocsseguros.feature.library.presentation.viewer.DocumentViewerRoute

fun EntryProviderScope<NavKey>.libraryEntries(
    onOpenDocumentDetails: (DocumentDetailsKey) -> Unit,
    onOpenDocument: (documentId: String) -> Unit,
    onBack: () -> Unit,
) {
    entry<LibraryKey> { LibraryRoute(onOpenDocumentDetails = onOpenDocumentDetails, onOpenDocument = onOpenDocument) }
    entry<DocumentDetailsKey> { key -> DocumentDetailsRoute(sourceUri = key.sourceUri, suggestedName = key.suggestedName, onBack = onBack) }
    entry<DocumentViewerKey> { key -> DocumentViewerRoute(documentId = key.documentId, onBack = onBack) }
}

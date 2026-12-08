package com.applications.toms.misdocsseguros.feature.library.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.applications.toms.misdocsseguros.feature.library.presentation.details.DocumentDetailsRoute
import com.applications.toms.misdocsseguros.feature.library.presentation.library.LibraryRoute

fun EntryProviderScope<NavKey>.libraryEntries(
    onOpenDocumentDetails: (DocumentDetailsKey) -> Unit,
    onBack: () -> Unit,
) {
    entry<LibraryKey> { LibraryRoute(onOpenDocumentDetails = onOpenDocumentDetails) }
    entry<DocumentDetailsKey> { key -> DocumentDetailsRoute(sourceUri = key.sourceUri, suggestedName = key.suggestedName, onBack = onBack) }
}

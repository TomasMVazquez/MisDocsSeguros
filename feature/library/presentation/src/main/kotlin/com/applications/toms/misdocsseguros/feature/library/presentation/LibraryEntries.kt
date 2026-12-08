package com.applications.toms.misdocsseguros.feature.library.presentation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/** Navigation 3 entries of the library feature, registered by the app's root `NavDisplay`. */
fun EntryProviderScope<NavKey>.libraryEntries() {
    entry<LibraryKey> { LibraryScreen() }
}

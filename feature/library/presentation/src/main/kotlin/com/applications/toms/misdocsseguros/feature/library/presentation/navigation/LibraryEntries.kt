package com.applications.toms.misdocsseguros.feature.library.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.applications.toms.misdocsseguros.feature.library.presentation.LibraryScreen

/** Navigation 3 entries of the library feature, registered by the app's root `NavDisplay`. */
fun EntryProviderScope<NavKey>.libraryEntries() {
    entry<LibraryKey> { LibraryScreen() }
}

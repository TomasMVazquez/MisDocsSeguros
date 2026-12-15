package com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions

/** Which warning the library shows under its top bar (HU-24 and HU-28). */
enum class LibraryBanner {
    None,

    /** The phone has no screen lock: nothing can protect the app. */
    NoScreenLock,

    /** The unlock is off, so the app opens without asking; the phone does have a screen lock. */
    UnlockOff,
}

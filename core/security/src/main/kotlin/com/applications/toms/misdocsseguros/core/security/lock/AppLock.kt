package com.applications.toms.misdocsseguros.core.security.lock

class AppLock {

    var isLocked: Boolean = true
        private set

    private var unlockedInForeground = false

    fun onUnlocked() {
        isLocked = false
        unlockedInForeground = true
    }

    fun onBackground() {
        unlockedInForeground = false
    }

    fun onForeground() {
        isLocked = isLocked || !unlockedInForeground
    }

    /** Without an unlock on entry (HU-28: off, or no screen lock on the phone) the library shows the banner. */
    fun bannerFor(lockEnabled: Boolean, deviceCredentialAvailable: Boolean): Boolean =
        !lockEnabled || !deviceCredentialAvailable
}

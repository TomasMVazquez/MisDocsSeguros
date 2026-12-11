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

    fun bannerFor(deviceCredentialAvailable: Boolean): Boolean = !deviceCredentialAvailable
}

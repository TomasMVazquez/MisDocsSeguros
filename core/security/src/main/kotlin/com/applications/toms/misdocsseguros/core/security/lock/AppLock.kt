package com.applications.toms.misdocsseguros.core.security.lock

class AppLock {

    var isLocked: Boolean = true
        private set

    private var unlockedInForeground = false
    private var returningFromExternal = false

    fun onUnlocked() {
        isLocked = false
        unlockedInForeground = true
    }

    /** The system picker the app opened stops the activity; that stop is not a trip to the background. */
    fun onExternalLaunch() {
        returningFromExternal = true
    }

    fun onBackground() {
        if (returningFromExternal) returningFromExternal = false else unlockedInForeground = false
    }

    fun onForeground() {
        returningFromExternal = false
        isLocked = isLocked || !unlockedInForeground
    }
}

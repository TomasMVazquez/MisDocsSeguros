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

    /** The system screen the app opened (picker, camera, dialog) may stop the activity; that stop is not a trip to the background. */
    fun onExternalLaunch() {
        returningFromExternal = true
    }

    fun onBackground() {
        if (returningFromExternal) returningFromExternal = false else unlockedInForeground = false
    }

    /** A launch that never stopped the activity must not swallow a real trip to the background later. */
    fun onResumed() {
        returningFromExternal = false
    }

    fun onForeground() {
        returningFromExternal = false
        isLocked = isLocked || !unlockedInForeground
    }
}

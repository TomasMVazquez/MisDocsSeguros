package com.applications.toms.misdocsseguros.core.security.lock

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockTest {

    @Test
    fun `given the app just opened, when checking the lock, then it is locked`() {
        // Given
        val lock = AppLock()

        // When
        val locked = lock.isLocked

        // Then
        assertTrue(locked)
    }

    @Test
    fun `given the app unlocked, when it goes to background and comes back, then it is locked again`() {
        // Given
        val lock = AppLock()
        lock.onUnlocked()

        // When
        lock.onBackground()
        lock.onForeground()

        // Then
        assertTrue(lock.isLocked)
    }

    @Test
    fun `given the app unlocked, when it stays in foreground, then it stays unlocked`() {
        // Given
        val lock = AppLock()
        lock.onUnlocked()

        // When
        lock.onForeground()

        // Then
        assertFalse(lock.isLocked)
    }

    @Test
    fun `given a phone without screen lock, when the app opens, then the warning banner shows`() {
        // Given
        val lock = AppLock()

        // When
        val showBanner = lock.bannerFor(deviceCredentialAvailable = false)

        // Then
        assertTrue(showBanner)
    }

    @Test
    fun `given a phone with screen lock, when the app opens, then no banner shows`() {
        // Given
        val lock = AppLock()

        // When
        val showBanner = lock.bannerFor(deviceCredentialAvailable = true)

        // Then
        assertFalse(showBanner)
    }
}

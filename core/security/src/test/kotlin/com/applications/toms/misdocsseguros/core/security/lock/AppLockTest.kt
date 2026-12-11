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
    fun `given the app unlocked, when a picker it opened stops and returns the app, then it stays unlocked`() {
        // Given
        val lock = AppLock()
        lock.onUnlocked()
        lock.onExternalLaunch()

        // When
        lock.onBackground()
        lock.onForeground()

        // Then
        assertFalse(lock.isLocked)
    }

    @Test
    fun `given the picker already returned, when the app goes to background later, then it is locked again`() {
        // Given
        val lock = AppLock()
        lock.onUnlocked()
        lock.onExternalLaunch()
        lock.onBackground()
        lock.onForeground()

        // When
        lock.onBackground()
        lock.onForeground()

        // Then
        assertTrue(lock.isLocked)
    }
}

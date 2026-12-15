package com.applications.toms.misdocsseguros.core.domain.lock

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private class InMemoryAppLockSettings(initial: AppLockSettings) : AppLockSettingsRepository {
    private val settings = MutableStateFlow(initial)

    override fun observe(): Flow<AppLockSettings> = settings

    override suspend fun setLockEnabled(enabled: Boolean) {
        settings.update { it.copy(lockEnabled = enabled) }
    }

    override suspend fun markWelcomeSeen() {
        settings.update { it.copy(welcomeSeen = true) }
    }

    fun current(): AppLockSettings = settings.value
}

class AppLockUseCasesTest {

    @Test
    fun `given stored settings, when they are observed, then the stored values are emitted`() = runTest {
        // Given
        val repository = InMemoryAppLockSettings(AppLockSettings(lockEnabled = true, welcomeSeen = true))
        val observe = ObserveAppLockSettingsUseCase(repository)

        // When
        val emitted = observe().first()

        // Then
        assertEquals(AppLockSettings(lockEnabled = true, welcomeSeen = true), emitted)
    }

    @Test
    fun `given the unlock is off, when it is enabled, then the stored setting is on`() = runTest {
        // Given
        val repository = InMemoryAppLockSettings(AppLockSettings(lockEnabled = false, welcomeSeen = true))
        val setEnabled = SetAppLockEnabledUseCase(repository)

        // When
        setEnabled(true)

        // Then
        assertTrue(repository.current().lockEnabled)
    }

    @Test
    fun `given the unlock is on, when it is disabled, then the stored setting is off`() = runTest {
        // Given
        val repository = InMemoryAppLockSettings(AppLockSettings(lockEnabled = true, welcomeSeen = true))
        val setEnabled = SetAppLockEnabledUseCase(repository)

        // When
        setEnabled(false)

        // Then
        assertFalse(repository.current().lockEnabled)
    }

    @Test
    fun `given the welcome not yet seen, when it is marked, then it is stored as seen`() = runTest {
        // Given
        val repository = InMemoryAppLockSettings(AppLockSettings(lockEnabled = false, welcomeSeen = false))
        val markSeen = MarkWelcomeSeenUseCase(repository)

        // When
        markSeen()

        // Then
        assertTrue(repository.current().welcomeSeen)
    }
}

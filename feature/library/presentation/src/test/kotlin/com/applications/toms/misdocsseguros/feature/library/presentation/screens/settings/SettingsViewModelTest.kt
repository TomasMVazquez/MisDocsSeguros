package com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings

import com.applications.toms.misdocsseguros.core.domain.lock.AppLockSettings
import com.applications.toms.misdocsseguros.core.domain.lock.ObserveAppLockSettingsUseCase
import com.applications.toms.misdocsseguros.core.domain.lock.SetAppLockEnabledUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeAppLockSettingsRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions.SettingsUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.settings.interactions.SettingsUiEffect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModel(repository: FakeAppLockSettingsRepository) = SettingsViewModel(
        observeAppLockSettings = ObserveAppLockSettingsUseCase(repository),
        setAppLockEnabled = SetAppLockEnabledUseCase(repository),
    )

    @Test
    fun `given the unlock is off, when the user switches it on, then the notice is shown and the unlock stays off`() {
        // Given
        val repository = FakeAppLockSettingsRepository(AppLockSettings(lockEnabled = false, welcomeSeen = true))
        val viewModel = viewModel(repository)

        // When
        viewModel.onAction(SettingsUiAction.OnUnlockToggle(checked = true))

        // Then
        assertTrue(viewModel.uiState.value.showEnableNotice)
        assertFalse(repository.current().lockEnabled)
    }

    @Test
    fun `given the notice is shown, when the user confirms, then the unlock is on and the notice closes`() {
        // Given
        val repository = FakeAppLockSettingsRepository(AppLockSettings(lockEnabled = false, welcomeSeen = true))
        val viewModel = viewModel(repository)
        viewModel.onAction(SettingsUiAction.OnUnlockToggle(checked = true))

        // When
        viewModel.onAction(SettingsUiAction.OnEnableConfirm(hasScreenLock = true))

        // Then
        assertTrue(repository.current().lockEnabled)
        assertFalse(viewModel.uiState.value.showEnableNotice)
    }

    @Test
    fun `given the notice is shown and no screen lock, when the user confirms, then the unlock stays off`() {
        // Given
        val repository = FakeAppLockSettingsRepository(AppLockSettings(lockEnabled = false, welcomeSeen = true))
        val viewModel = viewModel(repository)
        viewModel.onAction(SettingsUiAction.OnUnlockToggle(checked = true))

        // When
        viewModel.onAction(SettingsUiAction.OnEnableConfirm(hasScreenLock = false))

        // Then
        assertFalse(repository.current().lockEnabled)
    }

    @Test
    fun `given the notice is shown, when the user dismisses it, then the unlock stays off`() {
        // Given
        val repository = FakeAppLockSettingsRepository(AppLockSettings(lockEnabled = false, welcomeSeen = true))
        val viewModel = viewModel(repository)
        viewModel.onAction(SettingsUiAction.OnUnlockToggle(checked = true))

        // When
        viewModel.onAction(SettingsUiAction.OnEnableDismiss)

        // Then
        assertFalse(repository.current().lockEnabled)
        assertFalse(viewModel.uiState.value.showEnableNotice)
    }

    @Test
    fun `given the unlock is on, when the user switches it off, then the phone's unlock is requested and the unlock stays on`() = runTest {
        // Given
        val repository = FakeAppLockSettingsRepository(AppLockSettings(lockEnabled = true, welcomeSeen = true))
        val viewModel = viewModel(repository)

        // When
        viewModel.onAction(SettingsUiAction.OnUnlockToggle(checked = false))

        // Then
        assertTrue(viewModel.effects.first() is SettingsUiEffect.RequestDeviceConfirmation)
        assertTrue(repository.current().lockEnabled)
    }

    @Test
    fun `given the phone's unlock was confirmed, when the user turns it off, then the unlock is off`() {
        // Given
        val repository = FakeAppLockSettingsRepository(AppLockSettings(lockEnabled = true, welcomeSeen = true))
        val viewModel = viewModel(repository)

        // When
        viewModel.onAction(SettingsUiAction.OnDisableConfirmed)

        // Then
        assertFalse(repository.current().lockEnabled)
    }

    @Test
    fun `given the settings, when the user taps the privacy policy, then the policy is opened`() = runTest {
        // Given
        val viewModel = viewModel(FakeAppLockSettingsRepository(AppLockSettings(lockEnabled = false, welcomeSeen = true)))

        // When
        viewModel.onAction(SettingsUiAction.OnPrivacyPolicyClick)

        // Then
        assertEquals(SettingsUiEffect.OpenPrivacyPolicy, viewModel.effects.first())
    }

    @Test
    fun `given the settings, when the user taps the terms of use, then the terms are opened`() = runTest {
        // Given
        val viewModel = viewModel(FakeAppLockSettingsRepository(AppLockSettings(lockEnabled = false, welcomeSeen = true)))

        // When
        viewModel.onAction(SettingsUiAction.OnTermsOfUseClick)

        // Then
        assertEquals(SettingsUiEffect.OpenTermsOfUse, viewModel.effects.first())
    }
}

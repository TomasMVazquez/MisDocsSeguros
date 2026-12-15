package com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome

import com.applications.toms.misdocsseguros.core.domain.lock.MarkWelcomeSeenUseCase
import com.applications.toms.misdocsseguros.core.domain.lock.SetAppLockEnabledUseCase
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.FakeAppLockSettingsRepository
import com.applications.toms.misdocsseguros.feature.library.presentation.fake.MainDispatcherRule
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.WelcomeStep
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.WelcomeUiAction
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.welcome.interactions.WelcomeUiEffect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class WelcomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeAppLockSettingsRepository()

    private fun viewModel() = WelcomeViewModel(
        setAppLockEnabled = SetAppLockEnabledUseCase(repository),
        markWelcomeSeen = MarkWelcomeSeenUseCase(repository),
    )

    @Test
    fun `given the first launch, when the user taps not now, then the welcome is seen and the unlock stays off`() = runTest {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(WelcomeUiAction.OnNotNowClick)

        // Then
        assertTrue(repository.current().welcomeSeen)
        assertFalse(repository.current().lockEnabled)
        assertTrue(viewModel.effects.first() is WelcomeUiEffect.NavigateToLibrary)
    }

    @Test
    fun `given the intro step, when the user taps activate, then the notice step is shown`() {
        // Given
        val viewModel = viewModel()

        // When
        viewModel.onAction(WelcomeUiAction.OnActivateClick)

        // Then
        assertEquals(WelcomeStep.Notice, viewModel.uiState.value.step)
    }

    @Test
    fun `given the notice step, when the user taps back, then the intro step is shown again`() {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(WelcomeUiAction.OnActivateClick)

        // When
        viewModel.onAction(WelcomeUiAction.OnBackClick)

        // Then
        assertEquals(WelcomeStep.Intro, viewModel.uiState.value.step)
    }

    @Test
    fun `given the notice step and no screen lock, when the user confirms, then the unlock stays off`() {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(WelcomeUiAction.OnActivateClick)

        // When
        viewModel.onAction(WelcomeUiAction.OnConfirmActivateClick(hasScreenLock = false))

        // Then
        assertFalse(repository.current().lockEnabled)
        assertFalse(repository.current().welcomeSeen)
    }

    @Test
    fun `given the notice step, when the user confirms, then the unlock is on and the welcome is seen`() = runTest {
        // Given
        val viewModel = viewModel()
        viewModel.onAction(WelcomeUiAction.OnActivateClick)

        // When
        viewModel.onAction(WelcomeUiAction.OnConfirmActivateClick(hasScreenLock = true))

        // Then
        assertTrue(repository.current().lockEnabled)
        assertTrue(repository.current().welcomeSeen)
        assertTrue(viewModel.effects.first() is WelcomeUiEffect.NavigateToLibrary)
    }
}

package com.applications.toms.misdocsseguros

import android.app.KeyguardManager
import android.content.pm.ApplicationInfo
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.initializer
import com.applications.toms.misdocsseguros.core.domain.lock.ObserveAppLockSettingsUseCase
import com.applications.toms.misdocsseguros.core.data.migration.DatabaseCipherMigration
import com.applications.toms.misdocsseguros.core.domain.lock.AppLockSettings
import com.applications.toms.misdocsseguros.core.security.database.DatabaseKeyProvider
import com.applications.toms.misdocsseguros.core.security.migration.MigrateEncryptionUseCase
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.core.ui.device.DeviceAuthentication
import com.applications.toms.misdocsseguros.core.ui.device.ExternalActivityLaunches
import com.applications.toms.misdocsseguros.core.ui.device.LocalDeviceAuthentication
import com.applications.toms.misdocsseguros.core.ui.device.LocalExternalActivityLaunches
import com.applications.toms.misdocsseguros.lock.AppLockViewModel
import com.applications.toms.misdocsseguros.lock.LockContent
import com.applications.toms.misdocsseguros.migration.EncryptionMigrationGate
import com.applications.toms.misdocsseguros.feature.library.presentation.screens.library.interactions.LibraryBanner
import com.applications.toms.misdocsseguros.navigation.AppNavigationHost
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import com.applications.toms.misdocsseguros.core.ui.R as CoreUiR

class MainActivity : FragmentActivity() {

    private val migrateEncryption: MigrateEncryptionUseCase by inject()
    private val migrateDatabase: DatabaseCipherMigration by inject()
    private val databaseKeys: DatabaseKeyProvider by inject()
    private val observeAppLockSettings: ObserveAppLockSettingsUseCase by inject()
    private val lockViewModel: AppLockViewModel by viewModels {
        viewModelFactory { initializer { AppLockViewModel(observeAppLockSettings) } }
    }
    private var locked by mutableStateOf(true)
    private var showError by mutableStateOf(false)
    private var deviceHasCredential by mutableStateOf(false)

    /** Set while the prompt only confirms that the user may turn the unlock off (HU-28 Ajustes). */
    private var pendingConfirmation: ((Boolean) -> Unit)? = null

    private val deviceAuthentication = object : DeviceAuthentication {
        override fun hasScreenLock(): Boolean = hasDeviceCredential()

        override fun confirm(onResult: (Boolean) -> Unit) {
            pendingConfirmation = onResult
            biometricPrompt.authenticate(promptInfo)
        }
    }

    private val biometricPrompt by lazy {
        BiometricPrompt(this, ContextCompat.getMainExecutor(this), authenticationCallback())
    }

    private val promptInfo by lazy {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(CoreUiR.string.lock_title))
            .applyAuthenticators()
            .build()
    }

    private val isDebuggable get() = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!isDebuggable) {
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        }
        enableEdgeToEdge()
        setContent {
            val settings by lockViewModel.settings.collectAsState()
            AppTheme {
                CompositionLocalProvider(
                    LocalDeviceAuthentication provides deviceAuthentication,
                    LocalExternalActivityLaunches provides ExternalActivityLaunches { lockViewModel.appLock.onExternalLaunch() },
                ) {
                    // Nothing until DataStore answers, so the library never flashes before the welcome.
                    settings?.let { current -> AppContent(current) }
                }
            }
        }
    }

    @Composable
    private fun AppContent(current: AppLockSettings) {
        if (locked) {
            LockContent(showError = showError, onUnlock = ::authenticate)
        } else {
            EncryptionMigrationGate(
                migrate = migrateEncryption,
                migrateDatabase = { migrateDatabase(databaseKeys.passphrase()) },
            ) {
                AppNavigationHost(
                    startWithWelcome = !current.welcomeSeen,
                    banner = libraryBannerFor(current.lockEnabled),
                )
            }
        }
    }

    /** HU-28: the screen-lock warning wins; without it, an off unlock asks the user to turn it on. */
    private fun libraryBannerFor(lockEnabled: Boolean): LibraryBanner = when {
        !deviceHasCredential -> LibraryBanner.NoScreenLock
        lockEnabled -> LibraryBanner.None
        else -> LibraryBanner.UnlockOff
    }

    override fun onStart() {
        super.onStart()
        deviceHasCredential = hasDeviceCredential()
        lifecycleScope.launch {
            val current = lockViewModel.settings.filterNotNull().first()
            applyLockPolicy(current)
        }
    }

    private fun applyLockPolicy(current: AppLockSettings) {
        val appLock = lockViewModel.appLock
        // Without a screen lock the unlock cannot work, so the app enters as before, with the banner.
        if (!current.lockEnabled || !deviceHasCredential) {
            appLock.onUnlocked()
            locked = false
            return
        }
        appLock.onForeground()
        locked = appLock.isLocked
        if (locked) authenticate()
    }

    override fun onResume() {
        super.onResume()
        lockViewModel.appLock.onResumed()
    }

    override fun onStop() {
        super.onStop()
        // A rotation stops the activity too; it is not a trip to the background.
        if (!isChangingConfigurations) lockViewModel.appLock.onBackground()
    }

    private fun hasDeviceCredential(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BiometricManager.from(this).canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL) ==
                BiometricManager.BIOMETRIC_SUCCESS
        } else {
            // Before API 30 BiometricManager cannot report a device credential on its own.
            getSystemService(KeyguardManager::class.java)?.isDeviceSecure == true
        }

    private fun BiometricPrompt.PromptInfo.Builder.applyAuthenticators(): BiometricPrompt.PromptInfo.Builder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
        } else {
            // BIOMETRIC_STRONG | DEVICE_CREDENTIAL is rejected by build() on API 28-29.
            @Suppress("DEPRECATION")
            setDeviceCredentialAllowed(true)
        }

    private fun authenticate() {
        biometricPrompt.authenticate(promptInfo)
    }

    private fun authenticationCallback() = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            pendingConfirmation?.let { answer ->
                pendingConfirmation = null
                answer(true)
                return
            }
            lockViewModel.appLock.onUnlocked()
            showError = false
            locked = false
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            pendingConfirmation?.let { answer ->
                pendingConfirmation = null
                answer(false)
                return
            }
            showError = true
        }

        override fun onAuthenticationFailed() {
            // A wrong try keeps the prompt open; only an error or a cancel ends a confirmation.
            if (pendingConfirmation == null) showError = true
        }
    }
}

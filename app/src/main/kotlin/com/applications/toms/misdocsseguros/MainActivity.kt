package com.applications.toms.misdocsseguros

import android.app.KeyguardManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.applications.toms.misdocsseguros.core.data.migration.DatabaseCipherMigration
import com.applications.toms.misdocsseguros.core.security.database.DatabaseKeyProvider
import com.applications.toms.misdocsseguros.core.security.migration.MigrateEncryptionUseCase
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.lock.AppLockViewModel
import com.applications.toms.misdocsseguros.lock.LockContent
import com.applications.toms.misdocsseguros.migration.EncryptionMigrationGate
import com.applications.toms.misdocsseguros.navigation.AppNavigationHost
import org.koin.android.ext.android.inject

class MainActivity : FragmentActivity() {

    private val migrateEncryption: MigrateEncryptionUseCase by inject()
    private val migrateDatabase: DatabaseCipherMigration by inject()
    private val databaseKeys: DatabaseKeyProvider by inject()
    private val lockViewModel: AppLockViewModel by viewModels()
    private var locked by mutableStateOf(true)
    private var showError by mutableStateOf(false)
    private var showScreenLockBanner by mutableStateOf(false)

    private val biometricPrompt by lazy {
        BiometricPrompt(this, ContextCompat.getMainExecutor(this), authenticationCallback())
    }

    private val promptInfo by lazy {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.lock_title))
            .applyAuthenticators()
            .build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                if (locked) {
                    LockContent(showError = showError, onUnlock = ::authenticate)
                } else {
                    EncryptionMigrationGate(
                        migrate = migrateEncryption,
                        migrateDatabase = { migrateDatabase(databaseKeys.passphrase()) },
                    ) {
                        AppNavigationHost(showScreenLockBanner = showScreenLockBanner)
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val appLock = lockViewModel.appLock
        val hasDeviceCredential = hasDeviceCredential()
        showScreenLockBanner = appLock.bannerFor(hasDeviceCredential)
        if (!hasDeviceCredential) {
            appLock.onUnlocked()
            locked = false
            return
        }
        appLock.onForeground()
        locked = appLock.isLocked
        if (locked) authenticate()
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
            lockViewModel.appLock.onUnlocked()
            showError = false
            locked = false
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            showError = true
        }

        override fun onAuthenticationFailed() {
            showError = true
        }
    }
}

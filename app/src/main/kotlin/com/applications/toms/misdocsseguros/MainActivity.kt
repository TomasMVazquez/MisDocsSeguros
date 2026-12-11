package com.applications.toms.misdocsseguros

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.applications.toms.misdocsseguros.core.security.lock.AppLock
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.lock.LockContent
import com.applications.toms.misdocsseguros.navigation.AppNavigationHost

class MainActivity : FragmentActivity() {

    private val appLock = AppLock()
    private var locked by mutableStateOf(false)
    private var showError by mutableStateOf(false)

    private val biometricPrompt by lazy {
        BiometricPrompt(this, ContextCompat.getMainExecutor(this), authenticationCallback())
    }

    private val promptInfo by lazy {
        BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.lock_title))
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
            .build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                if (locked) {
                    LockContent(showError = showError, onUnlock = ::authenticate)
                } else {
                    AppNavigationHost()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (!hasDeviceCredential()) {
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
        appLock.onBackground()
    }

    private fun hasDeviceCredential(): Boolean =
        BiometricManager.from(this).canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL) ==
            BiometricManager.BIOMETRIC_SUCCESS

    private fun authenticate() {
        biometricPrompt.authenticate(promptInfo)
    }

    private fun authenticationCallback() = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            appLock.onUnlocked()
            showError = false
            locked = false
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            showError = errorCode != BiometricPrompt.ERROR_USER_CANCELED
        }

        override fun onAuthenticationFailed() {
            showError = true
        }
    }
}

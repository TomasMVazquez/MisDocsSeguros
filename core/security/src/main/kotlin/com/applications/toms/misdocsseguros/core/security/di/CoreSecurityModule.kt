package com.applications.toms.misdocsseguros.core.security.di

import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import com.applications.toms.misdocsseguros.core.security.keystore.EncryptionKeyProvider
import org.koin.dsl.module

/**
 * Koin module of :core:security (ADR-0003): the AES-256-GCM file cipher on the Keystore master key.
 * The SQLCipher key and the BiometricPrompt wrapper come in later stories.
 */
val coreSecurityModule = module {
    single { FileCipher(EncryptionKeyProvider().key()) }
}

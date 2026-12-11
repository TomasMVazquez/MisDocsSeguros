package com.applications.toms.misdocsseguros.core.security.di

import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import com.applications.toms.misdocsseguros.core.security.keystore.EncryptionKeyProvider
import javax.crypto.SecretKey
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/**
 * Koin module of :core:security (ADR-0003): the AES-256-GCM file cipher on the Keystore master key.
 * The SQLCipher key and the BiometricPrompt wrapper come in later stories.
 */
val coreSecurityModule = module {
    // The key is its own definition, so the cipher's constructor resolves from the graph.
    single<SecretKey> { EncryptionKeyProvider().key() }
    singleOf(::FileCipher)
}
